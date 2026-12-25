import { useSyncExternalStore } from 'react'
import type { Dati } from '../tipi'
import { datiIniziali, leggiDati } from './schema'
import { giaRecuperato, leggiVecchio, segnaRecuperato, unisci } from './vecchioDatabase'

type Operazione = (dati: Dati) => Dati

export interface Rete {
  leggi: () => Promise<Dati | null>
  /** false se nel frattempo ha salvato un altro browser */
  scrivi: (dati: Dati) => Promise<boolean>
}

export interface Istantanea {
  dati: Dati | null
  errore: string | null
  daSalvare: boolean
}

/**
 * I progressi in memoria, sempre allineati con dati/progressi.json.
 *
 * Ogni modifica si vede subito e poi va nel file. Se un altro browser ha salvato prima,
 * si riparte dai suoi dati e si riapplicano sopra le modifiche ancora in attesa.
 */
export class Archivio {
  private rete: Rete
  private base: Dati | null = null // ciò che c'è nel file
  private attesa: Operazione[] = [] // modifiche non ancora nel file
  private salvataggio: Promise<void> | null = null
  private timer: ReturnType<typeof setTimeout> | undefined
  private ascoltatori = new Set<() => void>()
  private foto: Istantanea = { dati: null, errore: null, daSalvare: false }

  constructor(rete: Rete) {
    this.rete = rete
  }

  istantanea = () => this.foto
  iscrivi = (ascoltatore: () => void) => {
    this.ascoltatori.add(ascoltatore)
    return () => this.ascoltatori.delete(ascoltatore)
  }

  private pubblica(dati: Dati | null, errore: string | null) {
    this.foto = { dati, errore, daSalvare: this.attesa.length > 0 }
    for (const a of this.ascoltatori) a()
  }

  /** Riapplica le modifiche in attesa sopra i dati del file. Scarta quelle non più possibili. */
  private ricalcola(errore: string | null = null) {
    let dati = this.base!
    this.attesa = this.attesa.filter((operazione) => {
      try {
        dati = operazione(dati)
        return true
      } catch {
        return false
      }
    })
    this.pubblica(dati, errore)
  }

  async avvia() {
    try {
      this.base = (await this.rete.leggi()) ?? datiIniziali()
      this.ricalcola()
    } catch (e) {
      this.pubblica(null, (e as Error).message)
    }
  }

  /** Lancia un errore, senza cambiare nulla, se l'operazione non è possibile. */
  modifica(operazione: Operazione, { rimanda = false } = {}) {
    const dati = operazione(this.foto.dati!)
    this.attesa.push(operazione)
    this.pubblica(dati, this.foto.errore)
    if (rimanda) this.programma(400)
    else void this.salva()
  }

  private programma(ms: number) {
    clearTimeout(this.timer)
    this.timer = setTimeout(() => void (this.attesa.length ? this.salva() : this.aggiorna()), ms)
  }

  salva(): Promise<void> {
    this.salvataggio ??= this.svuotaAttesa().finally(() => (this.salvataggio = null))
    return this.salvataggio
  }

  private async svuotaAttesa() {
    clearTimeout(this.timer)
    try {
      while (this.attesa.length > 0) {
        const quante = this.attesa.length
        const nuovi: Dati = {
          ...this.foto.dati!,
          revisione: this.base!.revisione + 1,
          salvatoIl: new Date().toISOString(),
        }
        if (await this.rete.scrivi(nuovi)) {
          this.base = nuovi
          this.attesa.splice(0, quante)
        } else {
          // Se il file è sparito mentre l'app era aperta, si riscrive da ciò che è in memoria.
          this.base = (await this.rete.leggi()) ?? { ...this.base!, revisione: 0 }
        }
        this.ricalcola()
      }
    } catch (e) {
      this.pubblica(this.foto.dati, (e as Error).message)
      this.programma(3000) // riprova da solo
    }
  }

  /** Prende ciò che ha salvato un altro browser. Si chiama quando torni su questa finestra. */
  async aggiorna() {
    if (!this.base) return this.avvia()
    if (this.attesa.length > 0) return this.salva()
    try {
      const dati = await this.rete.leggi()
      if (this.attesa.length > 0) return // è arrivata una modifica: ci pensa il salvataggio
      if (dati && dati.revisione !== this.base.revisione) this.base = dati
      if (this.base !== this.foto.dati || this.foto.errore) this.ricalcola()
    } catch (e) {
      this.pubblica(this.foto.dati, (e as Error).message)
      this.programma(3000)
    }
  }
}

// ---------- Collegamento con il server locale ----------

async function chiedi(opzioni?: RequestInit) {
  try {
    return await fetch('/api/dati', { cache: 'no-store', ...opzioni })
  } catch {
    throw new Error(
      "L'app non raggiunge il file dei progressi. Controlla che npm run dev sia attivo.",
    )
  }
}

const messaggio = async (risposta: Response) => {
  const testo = await risposta.text()
  try {
    return JSON.parse(testo).errore as string
  } catch {
    return `Il server locale ha risposto ${risposta.status}.`
  }
}

const reteLocale: Rete = {
  async leggi() {
    const risposta = await chiedi()
    if (!risposta.ok) throw new Error(await messaggio(risposta))
    const testo = await risposta.text()
    if (testo === 'null') return null
    try {
      return leggiDati(testo)
    } catch (e) {
      throw new Error(`dati/progressi.json ha un problema. ${(e as Error).message}`)
    }
  },
  async scrivi(dati) {
    const risposta = await chiedi({
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(dati, null, 1),
    })
    if (risposta.status === 409) return false
    if (!risposta.ok) throw new Error(await messaggio(risposta))
    return true
  },
}

export const archivio = new Archivio(reteLocale)

/** Da chiamare una volta all'apertura della pagina. */
export async function avviaArchivio() {
  await archivio.avvia()
  window.addEventListener('focus', () => void archivio.aggiorna())
  document.addEventListener('visibilitychange', () => void archivio.aggiorna())
  window.addEventListener('beforeunload', (e) => {
    const { daSalvare, errore } = archivio.istantanea()
    if (daSalvare) void archivio.salva()
    if (daSalvare && errore) e.preventDefault() // il browser chiede conferma prima di chiudere
  })
  await recupera()
}

async function recupera() {
  if (giaRecuperato() || !archivio.istantanea().dati) return
  const vecchi = await leggiVecchio().catch(() => null)
  if (vecchi) {
    archivio.modifica((dati) => unisci(dati, vecchi))
    await archivio.salva()
    if (archivio.istantanea().daSalvare) return // non salvato: si riprova alla prossima apertura
  }
  segnaRecuperato()
}

export const useArchivio = () => useSyncExternalStore(archivio.iscrivi, archivio.istantanea)

/** I progressi. Dentro le pagine ci sono sempre: finché mancano, App non le mostra. */
export const useDati = () => useArchivio().dati!
