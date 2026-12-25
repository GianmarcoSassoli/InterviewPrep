import type { Esito, Giorno, Livello, Stato, Tipo } from '../tipi'
import { aggiungiGiorni } from './date'

/** Giorni fino alla prossima revisione, per livello. All'ultimo livello torna sempre ogni 45. */
export const INTERVALLI = [1, 3, 7, 21, 45] as const
export const LIVELLO_MASSIMO = 4
/** Da questo livello in su un problema conta come solido. */
export const LIVELLO_SOLIDO = 3

export function tipoTentativo(stato: Stato | null, oggi: Giorno): Tipo {
  if (!stato) return 'nuovo'
  return stato.scadenza <= oggi ? 'revisione' : 'anticipo'
}

/**
 * Nuovo stato di un problema dopo un tentativo.
 * Si sale solo risolvendo da solo; in ogni altro caso la ripetizione ricomincia da capo.
 * Pattern e complessità indovinati non contano.
 */
export function applicaEsito(
  problemaId: string,
  stato: Stato | null,
  esito: Esito,
  oggi: Giorno,
): { tipo: Tipo; stato: Stato } {
  const tipo = tipoTentativo(stato, oggi)

  // Rifatto da solo prima della scadenza: livello e data restano quelli.
  if (stato && tipo === 'anticipo' && esito === 'solo') {
    return { tipo, stato: { ...stato, ultimoTentativo: oggi } }
  }

  let livello: Livello = 0
  if (esito === 'solo') {
    livello = stato ? (Math.min(stato.livello + 1, LIVELLO_MASSIMO) as Livello) : 1
  }
  return {
    tipo,
    stato: {
      problemaId,
      livello,
      scadenza: aggiungiGiorni(oggi, INTERVALLI[livello]),
      ultimoTentativo: oggi,
    },
  }
}
