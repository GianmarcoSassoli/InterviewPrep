import { readdir, readFile, stat } from 'node:fs/promises'
import { join } from 'node:path'
import type { Prova } from '../../src/tipiInterview.ts'

const ENTITA: Record<string, string> = { lt: '<', gt: '>', quot: '"', apos: "'", amp: '&' }
const decodifica = (testo: string) =>
  testo.replace(/&(?:#x([0-9a-f]+)|#(\d+)|(\w+));/gi, (tutto, hex, dec, nome) => {
    if (hex) return String.fromCodePoint(Number.parseInt(hex, 16))
    if (dec) return String.fromCodePoint(Number(dec))
    return ENTITA[nome] ?? tutto
  })

function attributo(tag: string, nome: string) {
  const trovato = tag.match(new RegExp(`\\s${nome}="([^"]*)"`))
  return trovato ? decodifica(trovato[1]) : ''
}

/** Legge un rapporto XML di Surefire. */
export function leggiRapporto(xml: string): Prova[] {
  const prove: Prova[] = []
  for (const [, tag, chiuso, corpo] of xml.matchAll(
    /<testcase\b((?:[^>"]|"[^"]*")*?)(?:(\/)>|>([\s\S]*?)<\/testcase>)/g,
  )) {
    const problema = chiuso ? null : corpo.match(/<(?:failure|error)\b((?:[^>"]|"[^"]*")*?)\/?>/)
    const messaggio = problema
      ? attributo(problema[1], 'message') || attributo(problema[1], 'type') || 'Test fallito'
      : ''
    prove.push({
      classe: attributo(tag, 'classname').split('.').at(-1)!,
      nome: attributo(tag, 'name').replace(/\(.*\)$/, ''),
      passata: !problema,
      messaggio: messaggio
        .split('\n')
        .map((r) => r.trim())
        .filter(Boolean)
        .join('\n'),
    })
  }
  return prove
}

/** Tutti i rapporti di una cartella, con l'ora del più recente. Null se non ce ne sono. */
export async function leggiRapporti(cartella: string) {
  const nomi = (await readdir(cartella).catch(() => [])).filter((n) => /^TEST-.*\.xml$/.test(n))
  if (nomi.length === 0) return null
  const file = nomi.sort().map((n) => join(cartella, n))
  const ore = await Promise.all(file.map(async (f) => (await stat(f)).mtimeMs))
  const prove = (await Promise.all(file.map((f) => readFile(f, 'utf8')))).flatMap(leggiRapporto)
  return { quando: Math.max(...ore), prove }
}
