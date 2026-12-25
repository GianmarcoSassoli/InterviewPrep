import { applicaEsito } from '../logica/applicaEsito'
import type { Dati, Errore, Esito, Giorno, Ipotesi, Modulo, Tentativo } from '../tipi'

// Ogni operazione prende i dati e ne restituisce di nuovi, senza toccare quelli di partenza.
// Così si può riapplicare se nel frattempo ha salvato un altro browser.

export const MODULO_VUOTO: Modulo = { esito: null, minuti: '', errore: null, nota: '' }

export function confermaIpotesi(dati: Dati, problemaId: string, ipotesi: Ipotesi): Dati {
  if (dati.bozze.some((b) => b.problemaId === problemaId)) {
    throw new Error('Le ipotesi confermate non si cambiano')
  }
  return { ...dati, bozze: [...dati.bozze, { problemaId, ipotesi, modulo: MODULO_VUOTO }] }
}

export function aggiornaModulo(dati: Dati, problemaId: string, modulo: Modulo): Dati {
  return {
    ...dati,
    bozze: dati.bozze.map((b) => (b.problemaId === problemaId ? { ...b, modulo } : b)),
  }
}

export interface CampiTentativo {
  id: string
  esito: Esito
  minuti: number
  errore: Errore | null
  nota: string
}

/** Salva il tentativo, aggiorna lo stato e chiude la bozza. */
export function salvaTentativo(
  dati: Dati,
  problemaId: string,
  campi: CampiTentativo,
  oggi: Giorno,
): Dati {
  const bozza = dati.bozze.find((b) => b.problemaId === problemaId)
  if (!bozza) throw new Error('Prima di salvare un tentativo servono le ipotesi')
  const statoPrima = dati.stati.find((s) => s.problemaId === problemaId) ?? null
  const { tipo, stato } = applicaEsito(problemaId, statoPrima, campi.esito, oggi)
  const tentativo: Tentativo = {
    ...campi,
    problemaId,
    data: oggi,
    creatoIl: Math.max(Date.now(), (dati.tentativi.at(-1)?.creatoIl ?? 0) + 1),
    tipo,
    ipotesi: bozza.ipotesi,
    statoPrima,
  }
  return {
    ...dati,
    stati: [...dati.stati.filter((s) => s !== statoPrima), stato],
    tentativi: [...dati.tentativi, tentativo],
    bozze: dati.bozze.filter((b) => b !== bozza),
  }
}

/** Annulla solo l'ultimo tentativo in assoluto e riporta tutto com'era, modulo compreso. */
export function annullaTentativo(dati: Dati, id: string): Dati {
  const ultimo = dati.tentativi.at(-1)
  if (!ultimo || ultimo.id !== id) throw new Error("Si può annullare solo l'ultimo tentativo")
  const { problemaId, ipotesi, esito, minuti, errore, nota, statoPrima } = ultimo
  return {
    ...dati,
    stati: [
      ...dati.stati.filter((s) => s.problemaId !== problemaId),
      ...(statoPrima ? [statoPrima] : []),
    ],
    tentativi: dati.tentativi.slice(0, -1),
    bozze: [
      ...dati.bozze.filter((b) => b.problemaId !== problemaId),
      { problemaId, ipotesi, modulo: { esito, minuti: String(minuti), errore, nota } },
    ],
  }
}
