import type { Errore, Pattern, Problema, Stato, Tentativo } from '../tipi'
import { LIVELLO_SOLIDO } from './applicaEsito'
import { confrontaIpotesi } from './confrontaIpotesi'

/** Sotto questo numero di tentativi una percentuale non dice nulla. */
export const TENTATIVI_MINIMI = 3

export interface Statistiche {
  fatti: number
  solidi: number
  tentativi: number
  patternIndovinati: number
  complessitaIndovinate: number
  errori: { errore: Errore; quante: number }[]
  perPattern: { pattern: Pattern; problemi: number; fatti: number; tentativi: number; daSolo: number }[]
}

export function calcolaStatistiche(
  problemi: Problema[],
  pattern: Pattern[],
  stati: Stato[],
  tentativi: Tentativo[],
): Statistiche {
  const problemaPerId = new Map(problemi.map((p) => [p.id, p]))
  const iniziati = new Set(stati.map((s) => s.problemaId))
  const righe = new Map(
    pattern.map((p) => [p.id, { pattern: p, problemi: 0, fatti: 0, tentativi: 0, daSolo: 0 }]),
  )
  for (const p of problemi) {
    const riga = righe.get(p.patternId)!
    riga.problemi++
    if (iniziati.has(p.id)) riga.fatti++
  }

  const errori = new Map<Errore, number>()
  let patternIndovinati = 0
  let complessitaIndovinate = 0
  for (const t of tentativi) {
    const problema = problemaPerId.get(t.problemaId)
    if (!problema) continue
    const confronto = confrontaIpotesi(problema, t.ipotesi)
    if (confronto.pattern) patternIndovinati++
    if (confronto.complessita) complessitaIndovinate++
    if (t.errore) errori.set(t.errore, (errori.get(t.errore) ?? 0) + 1)
    const riga = righe.get(problema.patternId)!
    riga.tentativi++
    if (t.esito === 'solo') riga.daSolo++
  }

  return {
    fatti: stati.length,
    solidi: stati.filter((s) => s.livello >= LIVELLO_SOLIDO).length,
    tentativi: tentativi.length,
    patternIndovinati,
    complessitaIndovinate,
    errori: [...errori]
      .map(([errore, quante]) => ({ errore, quante }))
      .sort((a, b) => b.quante - a.quante),
    perPattern: [...righe.values()].sort((a, b) => a.pattern.ordine - b.pattern.ordine),
  }
}
