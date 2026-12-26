import type {
  Contesto,
  InfoTerminale,
  MessaggioChat,
  Modo,
  Notizia,
  Ordine,
  StatoSfida,
  StatoTest,
  VistaAgent,
} from '../../tipiInterview'
import { Documenti } from './documenti'
import { Schermo } from './schermo'

export interface StatoBanco {
  /** assente: la sfida non è iniziata. interrotto: il server non risponde, si riprova da soli. */
  fase: 'collegamento' | 'pronto' | 'interrotto' | 'assente'
  titolo: string
  anteprima: string | null
  readme: string
  stato: StatoSfida
  elenco: string[]
  terminali: InfoTerminale[]
  terminale: string | null // quello in primo piano
  test: StatoTest
  chat: MessaggioChat[]
  inArrivo: string | null
  rifiuto: string // perché l'ultima domanda all'AI non è partita
  rifiutoPm: string // lo stesso, per il PM
  agent: VistaAgent | null // null: sfida chatbot
  avviso: string
  tempo: { ms: number; scorre: boolean; ricevuto: number }
}

const VUOTO: StatoBanco = {
  fase: 'collegamento',
  titolo: '',
  anteprima: null,
  readme: '',
  stato: 'in-corso',
  elenco: [],
  terminali: [],
  terminale: null,
  test: { inCorso: false, quando: null, nonPartiti: false, prove: [] },
  chat: [],
  inArrivo: null,
  rifiuto: '',
  rifiutoPm: '',
  agent: null,
  avviso: '',
  tempo: { ms: 0, scorre: false, ricevuto: 0 },
}

/** Il banco di lavoro di una sfida: il collegamento con il server e ciò che la pagina mostra. */
export class Banco {
  readonly documenti: Documenti
  private stato = VUOTO
  private ascoltatori = new Set<() => void>()
  private presa: WebSocket | null = null
  private schermi = new Map<string, Schermo>()
  private riprova: ReturnType<typeof setTimeout> | undefined
  private chiuso = false
  private apertoDaQui = false // il prossimo terminale nuovo prende la tastiera

  constructor(readonly id: string) {
    this.documenti = new Documenti(id)
  }

  ascolta = (f: () => void) => {
    this.ascoltatori.add(f)
    return () => void this.ascoltatori.delete(f)
  }
  istantanea = () => this.stato

  private cambia(nuovo: Partial<StatoBanco>) {
    this.stato = { ...this.stato, ...nuovo }
    for (const f of this.ascoltatori) f()
  }

  collega() {
    this.chiuso = false
    const presa = new WebSocket(
      `ws://${location.host}/api/interview/collegamento?sfida=${encodeURIComponent(this.id)}`,
    )
    this.presa = presa
    presa.onmessage = (e) => {
      if (this.presa === presa) this.ricevi(JSON.parse(e.data) as Notizia)
    }
    presa.onclose = (e) => {
      if (this.presa !== presa || this.chiuso) return
      if (e.code === 4404) return this.cambia({ fase: 'assente' })
      const { ms, scorre, ricevuto } = this.stato.tempo
      const adesso = performance.now()
      this.cambia({
        fase: 'interrotto',
        tempo: { ms: ms + (scorre ? adesso - ricevuto : 0), scorre: false, ricevuto: adesso },
      })
      this.riprova = setTimeout(() => this.collega(), 1000)
    }
  }

  scollega() {
    this.chiuso = true
    clearTimeout(this.riprova)
    this.presa?.close()
    this.presa = null
    for (const schermo of this.schermi.values()) schermo.chiudi()
    this.schermi.clear()
    this.stato = VUOTO
  }

  manda(ordine: Ordine) {
    if (this.presa?.readyState === WebSocket.OPEN) this.presa.send(JSON.stringify(ordine))
  }

  private ricevi(n: Notizia) {
    if (n.t === 'inizio') {
      const { t: _, ms, terminali, ...resto } = n
      this.cambia({
        ...resto,
        fase: 'pronto',
        avviso: '',
        tempo: { ms, scorre: n.stato === 'in-corso', ricevuto: performance.now() },
      })
      this.sistemaTerminali(terminali)
      this.documenti.ripresa(n.elenco)
      return
    }
    if (this.stato.fase !== 'pronto') return // arrivata prima dell'inizio: è già compresa lì
    switch (n.t) {
      case 'tempo':
        return this.cambia({ tempo: { ms: n.ms, scorre: n.scorre, ricevuto: performance.now() } })
      case 'stato':
        return this.cambia({ stato: n.stato })
      case 'elenco':
        return this.cambia({ elenco: n.elenco })
      case 'cambiati':
        return void this.documenti.cambiatiSulDisco(n.file)
      case 'terminali':
        return this.sistemaTerminali(n.terminali)
      case 'uscita':
        return this.schermi.get(n.id)?.scrivi(n.dati, n.daCapo)
      case 'test':
        return this.cambia({ test: n.test })
      case 'chat':
        return this.cambia({ chat: n.chat, inArrivo: n.inArrivo })
      case 'pezzo':
        return this.cambia({ inArrivo: (this.stato.inArrivo ?? '') + n.testo })
      case 'senza-risposta':
        return this.cambia(n.pm ? { rifiutoPm: n.motivo } : { rifiuto: n.motivo })
      case 'agent':
        return this.cambia({ agent: n.agent })
      case 'avviso':
        return this.cambia({ avviso: n.testo })
    }
  }

  /** Crea gli schermi dei terminali nuovi, toglie quelli chiusi e sceglie chi sta davanti. */
  private sistemaTerminali(terminali: InfoTerminale[]) {
    const prima = this.stato.terminali.map((t) => t.id)
    for (const { id } of terminali) {
      if (this.schermi.has(id)) continue
      const schermo = new Schermo(
        (dati) => this.manda({ t: 'scrivi', id, dati }),
        (colonne, righe) => this.manda({ t: 'misura', id, colonne, righe }),
      )
      this.schermi.set(id, schermo)
    }
    for (const [id, schermo] of this.schermi) {
      if (terminali.some((t) => t.id === id)) continue
      schermo.chiudi()
      this.schermi.delete(id)
    }
    const presenti = terminali.map((t) => t.id)
    const nuovo = prima.length > 0 ? presenti.find((id) => !prima.includes(id)) : undefined
    const davanti = this.stato.terminale
    const terminale =
      nuovo ?? (davanti && presenti.includes(davanti) ? davanti : (presenti.at(0) ?? null))
    this.cambia({ terminali, terminale })
    if (nuovo && this.apertoDaQui) {
      this.apertoDaQui = false
      this.schermi.get(nuovo)?.fuoco()
    }
  }

  apriTerminale() {
    this.apertoDaQui = true
    this.manda({ t: 'apri' })
  }

  schermo(id: string) {
    return this.schermi.get(id)
  }

  mostraTerminale(id: string) {
    this.cambia({ terminale: id })
    this.schermi.get(id)?.fuoco()
  }

  chiudiAvviso() {
    this.cambia({ avviso: '' })
  }

  async avviaTest() {
    await this.documenti.salvaTutto()
    this.cambia({ avviso: '' })
    const suo = this.stato.terminali.find((t) => t.nome === 'test')
    if (suo) this.mostraTerminale(suo.id)
    this.manda({ t: 'test' })
  }

  /** Apre il file di un test alla riga del metodo. */
  apriProva(classe: string, nome: string) {
    const file = this.stato.elenco.find((p) => p.endsWith(`/${classe}.java`))
    if (file) void this.documenti.apri(file, `void ${nome}(`)
  }

  /** Cosa vedrebbe l'AI in questo momento. */
  contesto(): Contesto {
    const { terminali, terminale } = this.stato
    const info = terminali.find((t) => t.id === terminale)
    const { aperti, attivo } = this.documenti.istantanea()
    return {
      file: this.documenti.davanti(),
      altri: aperti.map((a) => a.percorso).filter((p) => p !== attivo),
      terminale: info
        ? { nome: info.nome, testo: this.schermi.get(info.id)?.testo() ?? '' }
        : null,
    }
  }

  async chiedi(testo: string, modo?: Modo) {
    this.cambia({ rifiuto: '' })
    await this.documenti.salvaTutto()
    this.manda({ t: 'chiedi', testo, contesto: this.contesto(), modo })
  }

  chiediPm(testo: string) {
    this.cambia({ rifiutoPm: '' })
    this.manda({ t: 'chiedi-pm', testo })
  }

  /** Accetta o rifiuta la modifica proposta dall'agente. */
  async decidi(id: string, accetta: boolean, motivo = '') {
    await this.documenti.salvaTutto() // la modifica si applica al file com'è adesso
    this.manda({ t: 'decidi', id, accetta, motivo })
  }
}
