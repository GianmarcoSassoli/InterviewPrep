import type { Bozza, Dati, Stato, Tentativo } from '../tipi'

// La prima versione dell'app salvava dentro il browser. Qui si recupera ciò che era rimasto lì.

const NOME = 'interview-prep'
const RECUPERATO = 'interview-prep:recuperato'

export interface VecchiDati {
  stati: Stato[]
  tentativi: Tentativo[]
  bozze: Bozza[]
}

/** Legge i dati salvati in questo browser dalla prima versione, senza cancellarli. */
export function leggiVecchio(): Promise<VecchiDati | null> {
  return new Promise((risolvi, rifiuta) => {
    const apertura = indexedDB.open(NOME)
    let nuovo = false
    apertura.onupgradeneeded = () => {
      nuovo = true // non esisteva: non va creato
      apertura.transaction?.abort()
    }
    apertura.onerror = () => (nuovo ? risolvi(null) : rifiuta(apertura.error))
    apertura.onsuccess = () => {
      const db = apertura.result
      const tabelle = ['stati', 'tentativi', 'bozze'] as const
      if (!tabelle.every((t) => db.objectStoreNames.contains(t))) {
        db.close()
        return risolvi(null)
      }
      const tx = db.transaction([...tabelle], 'readonly')
      const righe = tabelle.map((t) => tx.objectStore(t).getAll())
      tx.oncomplete = () => {
        const [stati, tentativi, bozze] = righe.map((r) => r.result)
        db.close()
        risolvi({ stati, tentativi, bozze } as VecchiDati)
      }
      tx.onerror = () => rifiuta(tx.error)
    }
  })
}

/**
 * Aggiunge ai dati del file quelli del vecchio database.
 * Se un problema ha tentativi da entrambe le parti, vale lo stato di chi ha il più recente.
 */
export function unisci(dati: Dati, vecchi: VecchiDati): Dati {
  if (vecchi.tentativi.length === 0 && vecchi.bozze.length === 0) return dati

  const noti = new Set(dati.tentativi.map((t) => t.id))
  const mancanti = vecchi.tentativi.filter((t) => !noti.has(t.id))
  const ultimo = (tentativi: Tentativo[]) => {
    const perProblema = new Map<string, number>()
    for (const t of tentativi) {
      perProblema.set(t.problemaId, Math.max(t.creatoIl, perProblema.get(t.problemaId) ?? 0))
    }
    return perProblema
  }
  const nelFile = ultimo(dati.tentativi)
  const recuperati = ultimo(mancanti)

  const stati = new Map(dati.stati.map((s) => [s.problemaId, s]))
  for (const stato of vecchi.stati) {
    const suo = recuperati.get(stato.problemaId)
    if (suo !== undefined && suo > (nelFile.get(stato.problemaId) ?? 0)) {
      stati.set(stato.problemaId, stato)
    }
  }
  const conBozza = new Set(dati.bozze.map((b) => b.problemaId))
  return {
    ...dati,
    stati: [...stati.values()],
    tentativi: [...dati.tentativi, ...mancanti].sort((a, b) => a.creatoIl - b.creatoIl),
    bozze: [...dati.bozze, ...vecchi.bozze.filter((b) => !conBozza.has(b.problemaId))],
  }
}

// Il recupero si fa una volta sola per browser, altrimenti tornerebbero i tentativi annullati dopo.
export function giaRecuperato() {
  try {
    return localStorage.getItem(RECUPERATO) !== null
  } catch {
    return false
  }
}
export function segnaRecuperato() {
  try {
    localStorage.setItem(RECUPERATO, new Date().toISOString())
  } catch {
    // senza localStorage il recupero si ripete: aggiunge solo ciò che manca
  }
}
