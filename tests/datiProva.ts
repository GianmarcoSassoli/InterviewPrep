import { PROBLEMI } from '../src/data/catalogo'
import { datiIniziali } from '../src/db/schema'
import { INTERVALLI } from '../src/logica/applicaEsito'
import { aggiungiGiorni } from '../src/logica/date'
import type { Dati, Livello, Stato } from '../src/tipi'

// Dati inventati: i primi 18 problemi già fatti, 11 dei quali a livello 3.
const DIVERSI: Record<string, [Livello, string]> = {
  '3sum': [2, '2026-12-24'],
  'best-time-to-buy-and-sell-stock': [2, '2026-12-24'],
  'longest-repeating-character-replacement': [1, '2026-12-25'],
}

export const STATI_PROVA: Stato[] = PROBLEMI.slice(0, 18).map((p, i) => {
  const [livello, scadenza] = DIVERSI[p.id] ?? (i < 11 ? [3, '2027-01-05'] : [2, '2026-12-28'])
  return {
    problemaId: p.id,
    livello,
    scadenza,
    ultimoTentativo: aggiungiGiorni(scadenza, -INTERVALLI[livello]),
  }
})

export const datiProva = (): Dati => ({ ...datiIniziali(), stati: STATI_PROVA })
