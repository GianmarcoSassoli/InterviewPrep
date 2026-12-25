import type { Giorno, Problema, Stato } from '../tipi'
import { giorniTra } from './date'

export type Voce =
  | { problema: Problema; motivo: 'ritardo'; giorni: number }
  | { problema: Problema; motivo: 'oggi' }
  | { problema: Problema; motivo: 'nuovo' }

/**
 * Cosa fare oggi, in ordine di priorità:
 * 1. revisioni arretrate, dalla più vecchia; 2. revisioni di oggi; 3. un problema nuovo.
 *
 * Il nuovo c'è se oggi non ne hai ancora fatto uno, oppure se le revisioni sono finite.
 * La lista non si salva mai: un nuovo saltato si ripresenta da solo e non può accumularsi.
 */
export function listaDiOggi(
  problemi: Problema[],
  stati: Stato[],
  nuovoGiaFatto: boolean,
  oggi: Giorno,
): Voce[] {
  const perId = new Map(stati.map((s) => [s.problemaId, s]))

  const revisioni = problemi
    .flatMap((problema) => {
      const stato = perId.get(problema.id)
      return stato && stato.scadenza <= oggi ? [{ problema, scadenza: stato.scadenza }] : []
    })
    .sort((a, b) =>
      a.scadenza === b.scadenza
        ? a.problema.ordine - b.problema.ordine
        : a.scadenza < b.scadenza
          ? -1
          : 1,
    )
    .map(({ problema, scadenza }): Voce => {
      const giorni = giorniTra(scadenza, oggi)
      return giorni > 0 ? { problema, motivo: 'ritardo', giorni } : { problema, motivo: 'oggi' }
    })

  if (nuovoGiaFatto && revisioni.length > 0) return revisioni

  const nuovo = problemi
    .filter((p) => !perId.has(p.id))
    .reduce<Problema | null>((primo, p) => (!primo || p.ordine < primo.ordine ? p : primo), null)

  return nuovo ? [...revisioni, { problema: nuovo, motivo: 'nuovo' }] : revisioni
}
