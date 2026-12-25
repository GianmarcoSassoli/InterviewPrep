import type { Ipotesi, Problema } from '../tipi'

export interface Confronto {
  pattern: boolean
  tempo: boolean
  spazio: boolean
  /** Giusta solo se tempo e spazio appartengono alla stessa soluzione accettata. */
  complessita: boolean
  /** La complessità da mostrare come corretta. */
  corretta: { tempo: string; spazio: string }
}

export function confrontaIpotesi(problema: Problema, ipotesi: Ipotesi): Confronto {
  const indovinata = problema.soluzioni.find(
    (s) => s.tempo.includes(ipotesi.tempo) && s.spazio.includes(ipotesi.spazio),
  )
  const riferimento = indovinata ?? problema.soluzioni[0]
  return {
    pattern:
      ipotesi.pattern === problema.patternId || problema.patternAccettati.includes(ipotesi.pattern),
    tempo: riferimento.tempo.includes(ipotesi.tempo),
    spazio: riferimento.spazio.includes(ipotesi.spazio),
    complessita: indovinata !== undefined,
    corretta: { tempo: riferimento.tempo[0], spazio: riferimento.spazio[0] },
  }
}
