import { Annotation, EditorState, type Extension, Transaction } from '@codemirror/state'
import { EditorView } from '@codemirror/view'
import { chiama, ErroreServer } from '../../db/interview'
import type { FileCambiato } from '../../tipiInterview'
import { estensioni } from './codice'

const PAUSA = 700 // ms senza scrivere prima di salvare

/** Un file aperto. `versione` è quella del disco da cui parte la tua. */
interface Documento {
  percorso: string
  stato: EditorState
  versione: string
  salvato: string
  conflitto: boolean // cambiato qui e anche fuori
  scroll: number
}

export interface VistaDocumenti {
  aperti: { percorso: string; daSalvare: boolean; conflitto: boolean }[]
  attivo: string | null
  riga: number
  errore: string
}

interface File {
  testo: string
  versione: string
}

/** Segna le modifiche che arrivano dal disco, da non salvare di nuovo. */
const dalDisco = Annotation.define<boolean>()

/** I file aperti nell'editor: li carica, li salva da soli e segue i cambiamenti sul disco. */
export class Documenti {
  private documenti = new Map<string, Documento>()
  private attivo: string | null = null
  private vista: EditorView | null = null
  private attesa: ReturnType<typeof setTimeout> | undefined
  private salvataggio: Promise<void> = Promise.resolve()
  private errore = ''
  private memoria: string
  private ascoltatori = new Set<() => void>()
  private foto: VistaDocumenti = { aperti: [], attivo: null, riga: 1, errore: '' }

  constructor(private sfida: string) {
    this.memoria = `interview-prep:aperti:${sfida}`
  }

  // ---------- Per React ----------

  ascolta = (f: () => void) => {
    this.ascoltatori.add(f)
    return () => void this.ascoltatori.delete(f)
  }
  istantanea = () => this.foto

  private aggiorna() {
    const riga = this.davanti()?.riga ?? 1
    this.foto = {
      aperti: [...this.documenti.values()].map((d) => ({
        percorso: d.percorso,
        daSalvare: this.daSalvare(d),
        conflitto: d.conflitto,
      })),
      attivo: this.attivo,
      riga,
      errore: this.errore,
    }
    for (const f of this.ascoltatori) f()
  }

  private daSalvare = (d: Documento) => d.stato.doc.toString() !== d.salvato

  // ---------- Aprire e chiudere ----------

  private indirizzo = (percorso: string) =>
    `sfide/${this.sfida}/file?percorso=${encodeURIComponent(percorso)}`

  /** Apre un file e lo porta davanti. `cerca` porta il cursore alla prima riga che contiene quel testo. */
  async apri(percorso: string, cerca?: string) {
    if (!this.documenti.has(percorso)) {
      try {
        const { testo, versione } = await chiama<File>('GET', this.indirizzo(percorso))
        if (!this.documenti.has(percorso)) {
          this.documenti.set(percorso, {
            percorso,
            stato: EditorState.create({ doc: testo, extensions: this.estensioni(percorso) }),
            versione,
            salvato: testo,
            conflitto: false,
            scroll: 0,
          })
        }
        this.errore = ''
      } catch (errore) {
        this.errore = `${percorso.split('/').at(-1)} non si può aprire: ${(errore as Error).message}`
        this.aggiorna()
        return
      }
    }
    this.mostra(percorso)
    if (cerca) this.vaiA(cerca)
  }

  private estensioni(percorso: string): Extension {
    return [
      estensioni(percorso, () => void this.salvaTutto()),
      EditorView.updateListener.of((u) => {
        const d = this.attivo ? this.documenti.get(this.attivo) : undefined
        if (!d) return
        d.stato = u.state
        const mio = u.transactions.some((t) => t.docChanged && !t.annotation(dalDisco))
        if (mio) this.salvaTraPoco()
        if (u.docChanged || u.selectionSet) this.aggiorna()
      }),
    ]
  }

  private mostra(percorso: string) {
    if (this.vista && this.attivo) {
      const prima = this.documenti.get(this.attivo)
      if (prima) prima.scroll = this.vista.scrollDOM.scrollTop
    }
    this.attivo = percorso
    this.disegna()
    this.ricorda()
    this.aggiorna()
  }

  private disegna() {
    const d = this.attivo ? this.documenti.get(this.attivo) : undefined
    if (!this.vista || !d) return
    this.vista.setState(d.stato)
    const { scroll } = d
    requestAnimationFrame(() => {
      if (this.vista && this.attivo === d.percorso) this.vista.scrollDOM.scrollTop = scroll
    })
  }

  private vaiA(testo: string) {
    if (!this.vista) return
    const posizione = this.vista.state.doc.toString().indexOf(testo)
    if (posizione < 0) return
    const vista = this.vista
    requestAnimationFrame(() => {
      vista.dispatch({
        selection: { anchor: posizione },
        effects: EditorView.scrollIntoView(posizione, { y: 'center' }),
      })
      vista.focus()
    })
  }

  async chiudi(percorso: string) {
    const d = this.documenti.get(percorso)
    if (!d) return
    if (this.daSalvare(d)) await this.salvaTutto()
    if (this.daSalvare(d)) return // non si è potuto salvare: resta aperto
    this.togli(percorso)
  }

  private togli(percorso: string) {
    const nomi = [...this.documenti.keys()]
    const vicino = nomi[nomi.indexOf(percorso) + 1] ?? nomi[nomi.indexOf(percorso) - 1] ?? null
    this.documenti.delete(percorso)
    if (this.attivo === percorso) {
      this.attivo = null
      if (vicino) return this.mostra(vicino)
    }
    this.ricorda()
    this.aggiorna()
  }

  /** Collega l'editor alla pagina. */
  monta(contenitore: HTMLElement) {
    this.vista = new EditorView({ parent: contenitore })
    this.disegna()
    return () => {
      const d = this.attivo ? this.documenti.get(this.attivo) : undefined
      if (d && this.vista) d.scroll = this.vista.scrollDOM.scrollTop
      this.vista?.destroy()
      this.vista = null
    }
  }

  /** Il file aperto davanti, per l'AI: riga del cursore e testo selezionato. */
  davanti() {
    const d = this.attivo ? this.documenti.get(this.attivo) : undefined
    if (!d) return null
    const { doc, selection } = d.stato
    return {
      percorso: d.percorso,
      riga: doc.lineAt(selection.main.head).number,
      selezione: d.stato.sliceDoc(selection.main.from, selection.main.to),
    }
  }

  // ---------- Salvare ----------

  private salvaTraPoco() {
    clearTimeout(this.attesa)
    this.attesa = setTimeout(() => void this.salvaTutto(), PAUSA)
  }

  /** Salva tutto ciò che è cambiato, un salvataggio alla volta. */
  salvaTutto(): Promise<void> {
    clearTimeout(this.attesa)
    this.salvataggio = this.salvataggio.then(async () => {
      for (const d of this.documenti.values()) {
        if (!d.conflitto && this.daSalvare(d)) await this.salva(d)
      }
    })
    return this.salvataggio
  }

  private async salva(d: Documento) {
    const testo = d.stato.doc.toString()
    try {
      const { versione } = await chiama<{ versione: string }>(
        'PUT',
        this.indirizzo(d.percorso),
        { testo, da: d.versione },
      )
      d.versione = versione
      d.salvato = testo
      this.errore = ''
    } catch (errore) {
      if ((errore as ErroreServer).codice === 409) {
        d.conflitto = true
      } else {
        this.errore = `${d.percorso.split('/').at(-1)} non è ancora salvato. ${(errore as Error).message}`
        this.attesa = setTimeout(() => void this.salvaTutto(), 3000)
      }
    }
    this.aggiorna()
  }

  /** La pagina si chiude: manda ciò che manca senza aspettare la risposta. */
  salvaUscendo = () => {
    for (const d of this.documenti.values()) {
      if (d.conflitto || !this.daSalvare(d)) continue
      const testo = d.stato.doc.toString()
      void chiama('PUT', this.indirizzo(d.percorso), { testo, da: d.versione }, { keepalive: true }).catch(
        () => {},
      )
    }
  }

  // ---------- Cambiamenti sul disco ----------

  /** Un file è cambiato fuori da qui, per esempio in Eclipse o dal terminale. */
  async cambiatiSulDisco(file: FileCambiato[]) {
    await this.salvataggio
    for (const { percorso, versione } of file) {
      const d = this.documenti.get(percorso)
      if (!d || d.versione === versione) continue
      if (this.daSalvare(d)) {
        d.conflitto = true
        this.aggiorna()
      } else if (versione === null) {
        this.togli(percorso)
      } else {
        await this.ricarica(d)
      }
    }
  }

  private async ricarica(d: Documento) {
    const letto = await chiama<File>('GET', this.indirizzo(d.percorso)).catch(() => null)
    if (!letto) return
    d.versione = letto.versione
    d.salvato = letto.testo
    d.conflitto = false
    this.sostituisci(d, letto.testo)
    this.aggiorna()
  }

  /** Cambia solo la parte diversa: cursore e posizione restano dove sono. */
  private sostituisci(d: Documento, nuovo: string) {
    const vecchio = d.stato.doc.toString()
    if (vecchio === nuovo) return
    let da = 0
    while (da < vecchio.length && da < nuovo.length && vecchio[da] === nuovo[da]) da++
    let coda = 0
    const massimo = Math.min(vecchio.length, nuovo.length) - da
    while (coda < massimo && vecchio.at(-1 - coda) === nuovo.at(-1 - coda)) coda++
    const cambio = {
      changes: { from: da, to: vecchio.length - coda, insert: nuovo.slice(da, nuovo.length - coda) },
      annotations: [dalDisco.of(true), Transaction.addToHistory.of(false)],
    }
    if (this.vista && this.attivo === d.percorso) this.vista.dispatch(cambio)
    else d.stato = d.stato.update(cambio).state
  }

  /** Dopo un conflitto: tieni ciò che hai scritto qui, oppure prendi ciò che c'è sul disco. */
  async risolvi(percorso: string, tieni: 'mia' | 'disco') {
    const d = this.documenti.get(percorso)
    if (!d) return
    const letto = await chiama<File>('GET', this.indirizzo(percorso)).catch(() => null)
    if (tieni === 'disco') {
      if (!letto) return this.togli(percorso)
      return this.ricarica(d)
    }
    d.conflitto = false
    if (letto) {
      d.versione = letto.versione
      d.salvato = letto.testo
      await this.salvaTutto()
    } else {
      // Il file è stato cancellato: lo si ricrea.
      await chiama('PUT', this.indirizzo(percorso), { testo: '', da: null }).catch(() => {})
      const vuoto = await chiama<File>('GET', this.indirizzo(percorso)).catch(() => null)
      if (vuoto) {
        d.versione = vuoto.versione
        d.salvato = vuoto.testo
        await this.salvaTutto()
      }
    }
    this.aggiorna()
  }

  // ---------- Riaprire la pagina ----------

  private ricorda() {
    try {
      const aperti = [...this.documenti.keys()]
      localStorage.setItem(this.memoria, JSON.stringify({ aperti, attivo: this.attivo }))
    } catch {
      // senza memoria del browser si riparte dai file chiusi
    }
  }

  /** Al collegamento: riapre i file dell'ultima volta, o ricontrolla quelli già aperti. */
  async ripresa(elenco: string[]) {
    if (this.documenti.size > 0) {
      const aperti = [...this.documenti.keys()]
      const file = await Promise.all(
        aperti.map(async (percorso) => {
          if (!elenco.includes(percorso)) return { percorso, versione: null }
          const letto = await chiama<File>('GET', this.indirizzo(percorso)).catch(() => null)
          return { percorso, versione: letto?.versione ?? null }
        }),
      )
      await this.cambiatiSulDisco(file)
      return this.salvaTutto()
    }
    let ricordo: { aperti: string[]; attivo: string | null } = { aperti: [], attivo: null }
    try {
      ricordo = JSON.parse(localStorage.getItem(this.memoria) ?? 'null') ?? ricordo
    } catch {
      // ricordo illeggibile: si parte senza file aperti
    }
    const attivo = ricordo.attivo
    for (const percorso of ricordo.aperti) {
      if (elenco.includes(percorso)) await this.apri(percorso)
    }
    if (attivo && this.documenti.has(attivo)) this.mostra(attivo)
  }
}
