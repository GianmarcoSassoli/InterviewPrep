import type { Recap, Risultato } from '../tipiInterview.ts'

const dueCifre = (n: number) => String(n).padStart(2, '0')

/** "12:47", oppure "1:05:09" dopo la prima ora. */
export function tempo(secondi: number): string {
  const ore = Math.floor(secondi / 3600)
  const minuti = Math.floor((secondi % 3600) / 60)
  const resto = dueCifre(Math.floor(secondi % 60))
  return ore > 0 ? `${ore}:${dueCifre(minuti)}:${resto}` : `${dueCifre(minuti)}:${resto}`
}

const intero = (x: unknown) => Number.isInteger(x) && (x as number) >= 0

const recapValido = (r: unknown) => {
  if (r === undefined || r === null) return true
  const { numeri, casi, criteri, migliorare } = r as Partial<Recap>
  return (
    typeof numeri === 'object' && [casi, criteri, migliorare].every((x) => Array.isArray(x))
  )
}

/** Controlla i risultati letti da un file. Lancia un errore se qualcosa non torna. */
export function leggiRisultati(dati: unknown): Risultato[] {
  if (!Array.isArray(dati)) throw new Error('I risultati delle interview non sono un elenco.')
  const sbagliato = dati.findIndex(
    (r) =>
      typeof r?.id !== 'string' ||
      typeof r.sfida !== 'string' ||
      Number.isNaN(Date.parse(r.consegnataIl)) ||
      !intero(r.secondi) ||
      !intero(r.messaggi) ||
      (r.ticket !== undefined && !(intero(r.ticket?.chiusi) && intero(r.ticket.totali))) ||
      !recapValido(r.recap),
  )
  if (sbagliato >= 0) throw new Error(`Riga ${sbagliato + 1} non valida nei risultati delle interview.`)
  return dati
}
