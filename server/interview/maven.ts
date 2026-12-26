import { spawn } from 'node:child_process'
import { rm } from 'node:fs/promises'
import { join, sep } from 'node:path'
import type { Prova } from '../../src/tipiInterview.ts'
import { ambiente } from './ambiente.ts'
import { leggiRapporti } from './rapporti.ts'

const TEMPO_MASSIMO = 10 * 60_000

/** Come si lanciano i test di una sfida: viene da sfida.json. */
export interface ComandoTest {
  cartella: string
  comando: string
  sorgenti: string // alla consegna questi file tornano quelli originali
  rapporti: string
  quanti: number
}

export interface Esecuzione {
  prove: Prova[] // vuoto: i test non sono partiti
  errore: string // perché non sono partiti: di solito il codice non compila
  log: string
}

/** Lancia i test di una copia del progetto e ne legge i risultati. */
export async function lanciaTest(
  radice: string,
  test: ComandoTest,
  aggiunte: string[] = [],
  interruttore?: AbortSignal,
): Promise<Esecuzione> {
  const cartella = join(radice, test.cartella)
  await rm(join(radice, test.rapporti), { recursive: true, force: true })
  const log = await lancia([...test.comando.split(' '), ...aggiunte], cartella, interruttore)
  const prove = (await leggiRapporti(join(radice, test.rapporti)))?.prove ?? []
  return { prove, errore: prove.length === 0 ? motivo(log, radice) : '', log }
}

/** Esegue un comando fino alla fine e ne restituisce il log. */
function lancia([programma, ...argomenti]: string[], cartella: string, signal?: AbortSignal) {
  return new Promise<string>((ok, no) => {
    const processo = spawn(programma, argomenti, {
      cwd: cartella,
      env: ambiente(),
      timeout: TEMPO_MASSIMO,
      signal,
    })
    let log = ''
    const aggiungi = (dati: Buffer) => (log += dati)
    processo.stdout.on('data', aggiungi)
    processo.stderr.on('data', aggiungi)
    processo.on('error', no)
    processo.on('close', () => ok(log))
  })
}

/** Dal log di Maven, perché i test non sono partiti. */
function motivo(log: string, cartella: string) {
  const righe = log
    .replaceAll(cartella + sep, '')
    .split('\n')
    .filter((r) => /^\[ERROR\] (?!COMPILATION ERROR|Failed to execute|->|\[Help)\S/.test(r))
    .map((r) => r.slice(8))
  return righe.slice(0, 6).join('\n') || log.trim().split('\n').slice(-6).join('\n')
}

/** I file di test che non compilano, dal log di Maven. */
export function nonCompilano(log: string, sorgenti: string): string[] {
  const file = [...log.matchAll(/^\[ERROR\] (.+\.java):\[\d+,\d+\]/gm)]
    .map(([, percorso]) => percorso.replaceAll(sep, '/'))
    .map((percorso) => percorso.slice(percorso.lastIndexOf(`/${sorgenti}/`) + 1))
    .filter((percorso) => percorso.startsWith(`${sorgenti}/`))
  return [...new Set(file)]
}
