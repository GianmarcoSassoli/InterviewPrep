import { spawn } from 'node:child_process'
import { type FSWatcher, watch } from 'node:fs'
import { cp, readFile, rm, stat } from 'node:fs/promises'
import { connect } from 'node:net'
import { join, sep } from 'node:path'
import { performance } from 'node:perf_hooks'
import type { WebSocket } from 'ws'
import type { Difficolta } from '../../src/tipi.ts'
import {
  ALTRI_APERTI,
  type Confronto,
  type EsitoConsegna,
  type MessaggioChat,
  type Notizia,
  type Ordine,
  type Risultato,
  type SchedaSfida,
  type Soluzione,
  type StatoSfida,
  type StatoTest,
} from '../../src/tipiInterview.ts'
import { scrivi } from '../salvaSuFile.ts'
import { ambiente } from './ambiente.ts'
import { chiedi, componi, trovaCitati } from './assistente.ts'
import {
  copiaProgetto,
  daMostrare,
  dentro,
  elencoFile,
  leggiFile,
  leggiSeEsiste,
  salvaFile,
  versioneDi,
} from './file.ts'
import { mappaDi, scriviMappa } from './mappa.ts'
import { leggiRapporti } from './rapporti.ts'
import { Terminali } from './terminali.ts'

/** interview/sfide/<id>/sfida.json */
interface Descrizione {
  titolo: string
  livello: Difficolta
  descrizione: string
  tecnologie: string[]
  anteprima: string | null // null: la sfida non ha interfaccia
  terminali: { nome: string; cartella: string }[]
  test: {
    cartella: string
    comando: string
    sorgenti: string // questi file, alla consegna, tornano quelli originali
    rapporti: string
    quanti: number
  }
}

/** interview/lavoro/<id>/sessione.json */
interface Sessione {
  stato: Exclude<StatoSfida, 'nuova'>
  ms: number // tempo del cronometro
  chat: MessaggioChat[]
}

const NESSUN_TEST: StatoTest = { inCorso: false, quando: null, nonPartiti: false, prove: [] }
const TEST = 'test' // nome del terminale dei test
const OGNI = 500 // ms tra un controllo e l'altro di terminali e test
const SALVA_TEMPO = 5000
const TEMPO_MASSIMO_CONSEGNA = 10 * 60_000

/** Una sfida: il progetto su cui lavori, i terminali, il cronometro e la chat. */
export class Sfida {
  private sessione: Sessione | null = null
  private pagine = new Set<WebSocket>()
  private terminali = new Terminali(
    (id, dati) => this.annuncia({ t: 'uscita', id, dati }),
    () => this.annuncia({ t: 'terminali', terminali: this.terminali.elenco() }),
  )
  private test = NESSUN_TEST
  private prova: { id: string; dalle: number; partita: boolean } | null = null
  private acceso: number | null = null // da quando corre il cronometro
  private guardiano: FSWatcher | null = null
  private cambiati = new Set<string>()
  private elenco: string[] = []
  private controllo: NodeJS.Timeout | null = null
  private risposta: { testo: string; interruttore: AbortController } | null = null
  private consegnaInCorso = false
  private coda: Promise<unknown> = Promise.resolve()

  private constructor(
    private id: string,
    private cartelle: { sfida: string; soluzione: string; lavoro: string },
    private descrizione: Descrizione,
    private registra: (r: Omit<Risultato, 'id'>) => Promise<void>,
  ) {}

  static async apri(
    radice: string,
    id: string,
    registra: (r: Omit<Risultato, 'id'>) => Promise<void>,
  ) {
    const cartelle = {
      sfida: join(radice, 'sfide', id),
      soluzione: join(radice, 'soluzioni', id),
      lavoro: join(radice, 'lavoro', id),
    }
    const descrizione = JSON.parse(await readFile(join(cartelle.sfida, 'sfida.json'), 'utf8'))
    const sfida = new Sfida(id, cartelle, descrizione, registra)
    const salvata = await leggiSeEsiste(sfida.fileSessione)
    if (salvata) sfida.sessione = JSON.parse(salvata)
    return sfida
  }

  private get progetto() {
    return join(this.cartelle.lavoro, 'progetto')
  }
  private get partenza() {
    return join(this.cartelle.sfida, 'progetto')
  }
  private get fileSessione() {
    return join(this.cartelle.lavoro, 'sessione.json')
  }

  scheda(): SchedaSfida {
    const { titolo, livello, descrizione, tecnologie } = this.descrizione
    return {
      id: this.id,
      titolo,
      livello,
      descrizione,
      tecnologie,
      stato: this.sessione?.stato ?? 'nuova',
      secondi: Math.floor(this.ms() / 1000),
    }
  }

  // ---------- Inizio, fine e cronometro ----------

  /** Crea una copia pulita del progetto e azzera chat e cronometro. */
  async ricomincia() {
    this.risposta?.interruttore.abort()
    this.risposta = null
    this.terminali.chiudiTutti()
    this.smettiDiGuardare()
    this.prova = null
    this.test = NESSUN_TEST
    // I programmi appena chiusi possono scrivere ancora per un attimo.
    await rm(this.cartelle.lavoro, { recursive: true, force: true, maxRetries: 10 })
    await copiaProgetto(this.partenza, this.progetto)
    this.sessione = { stato: 'in-corso', ms: 0, chat: [] }
    this.acceso = this.pagine.size > 0 ? performance.now() : null
    await this.salva()
    if (this.pagine.size > 0) await this.prepara()
    for (const pagina of this.pagine) this.presenta(pagina)
  }

  async inizia() {
    if (!this.sessione) await this.ricomincia()
  }

  async arrenditi() {
    if (this.sessione?.stato === 'in-corso') await this.chiudi('arresa', this.ms())
  }

  private ms() {
    const corre = this.acceso === null ? 0 : performance.now() - this.acceso
    return (this.sessione?.ms ?? 0) + corre
  }

  private accendi() {
    if (this.sessione?.stato === 'in-corso' && this.acceso === null) this.acceso = performance.now()
  }

  private spegni() {
    if (this.sessione) this.sessione.ms = this.ms()
    this.acceso = null
  }

  private async chiudi(stato: 'risolta' | 'arresa', ms: number) {
    this.acceso = null
    this.sessione = { ...this.sessione!, stato, ms }
    await this.salva()
    this.annuncia({ t: 'stato', stato })
    this.annuncia({ t: 'tempo', ms, scorre: false })
  }

  /** Scrive sessione.json. Una scrittura alla volta. */
  private salva() {
    const turno = this.coda.then(async () => {
      if (!this.sessione) return
      const dati = { ...this.sessione, ms: Math.round(this.ms()) }
      await scrivi(this.fileSessione, JSON.stringify(dati, null, 2))
    })
    this.coda = turno.catch(() => {})
    return turno
  }

  // ---------- Pagine collegate ----------

  private annuncia(notizia: Notizia) {
    const testo = JSON.stringify(notizia)
    for (const pagina of this.pagine) pagina.send(testo)
  }

  private avvisa(testo: string) {
    this.annuncia({ t: 'avviso', testo })
  }

  /** Collega una pagina aperta sulla sfida. Il cronometro corre finché ce n'è almeno una. */
  async collega(pagina: WebSocket) {
    if (!this.sessione) {
      pagina.close(4404, 'Sfida non iniziata')
      return
    }
    this.pagine.add(pagina)
    pagina.on('message', (dati) => {
      try {
        this.esegui(JSON.parse(String(dati)) as Ordine)
      } catch (errore) {
        this.avvisa((errore as Error).message)
      }
    })
    pagina.on('close', () => {
      this.pagine.delete(pagina)
      if (this.pagine.size > 0) return
      this.spegni()
      this.smettiDiGuardare()
      void this.salva()
    })
    this.accendi()
    await this.prepara()
    if (this.pagine.has(pagina)) this.presenta(pagina)
  }

  /** Prima di mostrare la sfida: file, risultati dei test e terminali pronti. */
  private async prepara() {
    this.elenco = await elencoFile(this.progetto)
    await this.aggiornaTest()
    this.guarda()
    if (this.sessione?.stato === 'in-corso' && this.terminali.elenco().length === 0) {
      for (const { nome, cartella } of this.descrizione.terminali) {
        this.terminali.apri(nome, join(this.progetto, cartella))
      }
    }
  }

  private presenta(pagina: WebSocket) {
    if (!this.sessione) return
    const manda = (notizia: Notizia) => pagina.send(JSON.stringify(notizia))
    void readFile(join(this.partenza, 'README.md'), 'utf8').then((readme) => {
      manda({
        t: 'inizio',
        titolo: this.descrizione.titolo,
        anteprima: this.descrizione.anteprima,
        readme,
        stato: this.sessione!.stato,
        ms: this.ms(),
        elenco: this.elenco,
        terminali: this.terminali.elenco(),
        test: this.test,
        chat: this.sessione!.chat,
        inArrivo: this.risposta?.testo ?? null,
      })
      for (const { id, uscita } of this.terminali.uscite()) {
        manda({ t: 'uscita', id, dati: uscita, daCapo: true })
      }
    })
  }

  private esegui(ordine: Ordine) {
    switch (ordine.t) {
      case 'apri':
        this.terminali.apri(this.terminali.nomeLibero(), this.progetto)
        break
      case 'chiudi':
        this.terminali.chiudi(ordine.id)
        break
      case 'scrivi':
        this.terminali.scrivi(ordine.id, ordine.dati)
        break
      case 'misura':
        this.terminali.misura(ordine.id, ordine.colonne, ordine.righe)
        break
      case 'test':
        void this.avviaTest()
        break
      case 'chiedi':
        void this.rispondi(ordine)
        break
      case 'ferma':
        this.risposta?.interruttore.abort()
        break
    }
  }

  // ---------- File ----------

  /** Segue il progetto sul disco e i terminali, finché c'è una pagina aperta. */
  private guarda() {
    if (this.guardiano) return
    this.guardiano = watch(this.progetto, { recursive: true }, (_, nome) => {
      const percorso = nome?.split(sep).join('/')
      if (percorso && daMostrare(percorso)) this.cambiati.add(percorso)
    })
    this.guardiano.on('error', () => {}) // la cartella è stata tolta: lo dirà l'elenco
    let ultimoSalvataggio = Date.now()
    this.controllo = setInterval(() => {
      this.terminali.controlla()
      void this.seguiTest()
      if (this.cambiati.size > 0) void this.raccontaCambiati()
      if (this.acceso !== null && Date.now() - ultimoSalvataggio > SALVA_TEMPO) {
        ultimoSalvataggio = Date.now()
        void this.salva()
        this.annuncia({ t: 'tempo', ms: this.ms(), scorre: true })
      }
    }, OGNI)
  }

  private smettiDiGuardare() {
    this.guardiano?.close()
    this.guardiano = null
    if (this.controllo) clearInterval(this.controllo)
    this.controllo = null
    this.cambiati.clear()
  }

  private async raccontaCambiati() {
    const percorsi = [...this.cambiati]
    this.cambiati.clear()
    const elenco = await elencoFile(this.progetto).catch(() => this.elenco)
    if (elenco.join('\n') !== this.elenco.join('\n')) {
      this.elenco = elenco
      this.annuncia({ t: 'elenco', elenco })
    }
    const file = await Promise.all(
      percorsi.map(async (percorso) => {
        const testo = await leggiSeEsiste(dentro(this.progetto, percorso))
        return { percorso, versione: testo === null ? null : versioneDi(testo) }
      }),
    )
    this.annuncia({ t: 'cambiati', file })
  }

  leggi(percorso: string) {
    return leggiFile(this.progetto, percorso)
  }

  scrivi(percorso: string, testo: string, da: string | null) {
    return salvaFile(this.progetto, percorso, testo, da)
  }

  /** L'interfaccia dell'applicazione risponde? Dipende dal tuo terminale frontend. */
  async anteprimaAttiva(): Promise<boolean> {
    const { anteprima } = this.descrizione
    if (!anteprima) return false
    return new Promise((ok) => {
      const presa = connect({ host: 'localhost', port: Number(new URL(anteprima).port) })
      const fine = (attiva: boolean) => {
        presa.destroy()
        ok(attiva)
      }
      presa.setTimeout(1000, () => fine(false))
      presa.on('connect', () => fine(true)).on('error', () => fine(false))
    })
  }

  // ---------- Test ----------

  private async avviaTest() {
    const { cartella, comando, rapporti } = this.descrizione.test
    this.terminali.controlla()
    const aperto = this.terminali.perNome(TEST)
    if (this.prova || aperto?.occupato) {
      this.avvisa('Nel terminale "test" c\'è già un comando in corso.')
      return
    }
    // Senza i risultati vecchi, se il codice non compila si capisce subito.
    await rm(join(this.progetto, rapporti), { recursive: true, force: true })
    const id = aperto?.id ?? this.terminali.apri(TEST, join(this.progetto, cartella))
    this.prova = { id, dalle: Date.now(), partita: false }
    this.test = { ...NESSUN_TEST, inCorso: true }
    this.annuncia({ t: 'test', test: this.test })
    await this.terminali.esegui(id, comando)
  }

  /** Aggiorna i risultati quando Maven scrive nuovi rapporti, anche se lanci i test a mano. */
  private async seguiTest() {
    if (this.prova) {
      const terminale = this.terminali.elenco().find((t) => t.id === this.prova!.id)
      if (terminale?.occupato) this.prova.partita = true
      const mai = !this.prova.partita && Date.now() - this.prova.dalle > 8000
      if (!terminale || (this.prova.partita && !terminale.occupato) || mai) this.prova = null
    }
    await this.aggiornaTest()
  }

  private async aggiornaTest() {
    const letti = await leggiRapporti(join(this.progetto, this.descrizione.test.rapporti)).catch(
      () => null,
    )
    const inCorso = this.prova !== null
    const appenaFiniti = this.test.inCorso && !inCorso
    const test: StatoTest = {
      inCorso,
      quando: letti?.quando ?? null,
      nonPartiti: !letti && !inCorso && (appenaFiniti || this.test.nonPartiti),
      prove: letti?.prove ?? [],
    }
    if (JSON.stringify(test) === JSON.stringify(this.test)) return
    this.test = test
    this.annuncia({ t: 'test', test })
  }

  /**
   * Rilancia tutti i test su una copia del progetto, con i file di test originali.
   * Se passano tutti ferma il cronometro al momento della consegna e registra il risultato.
   */
  async consegna(): Promise<EsitoConsegna> {
    if (this.sessione?.stato !== 'in-corso') throw new Error('Questa sfida è già chiusa.')
    if (this.consegnaInCorso) throw new Error('Una consegna è già in corso.')
    this.consegnaInCorso = true
    const ms = this.ms()
    const sessione = this.sessione
    const { cartella, comando, sorgenti, rapporti, quanti } = this.descrizione.test
    const copia = join(this.cartelle.lavoro, 'consegna')
    try {
      await copiaProgetto(join(this.progetto, cartella), join(copia, cartella))
      await rm(join(copia, sorgenti), { recursive: true, force: true })
      await cp(join(this.partenza, sorgenti), join(copia, sorgenti), { recursive: true })
      const log = await lancia(comando, join(copia, cartella))
      const prove = (await leggiRapporti(join(copia, rapporti)))?.prove ?? []
      const riuscita = prove.length === quanti && prove.every((p) => p.passata)
      const secondi = Math.floor(ms / 1000)
      // Se nel frattempo hai ricominciato, questa consegna non conta più.
      if (riuscita && this.sessione === sessione) {
        const messaggi = sessione.chat.filter((m) => m.da === 'tu').length
        await this.registra({
          sfida: this.id,
          consegnataIl: new Date().toISOString(),
          secondi,
          messaggi,
        })
        await this.chiudi('risolta', ms)
      }
      return { riuscita, secondi, prove, errore: prove.length === 0 ? motivo(log, copia) : '' }
    } finally {
      this.consegnaInCorso = false
      await rm(copia, { recursive: true, force: true }).catch(() => {})
    }
  }

  // ---------- Assistente ----------

  /** Il testo di un file per l'AI. Il README è quello che vedi nella pagina. */
  private async codice(percorso: string) {
    const radice = percorso === 'README.md' ? this.partenza : this.progetto
    return (await leggiSeEsiste(dentro(radice, percorso))) ?? ''
  }

  private async rispondi({ testo, contesto }: Extract<Ordine, { t: 'chiedi' }>) {
    const { sessione } = this
    if (!sessione || this.risposta) return
    const prima = sessione.chat
    const risposta = { testo: '', interruttore: new AbortController() }
    const mostra = () =>
      this.annuncia({ t: 'chat', chat: sessione.chat, inArrivo: this.risposta?.testo ?? null })
    try {
      const percorsi = trovaCitati(testo, ['README.md', ...this.elenco])
      this.risposta = risposta
      sessione.chat = [...prima, { da: 'tu', testo }]
      mostra()
      const leggiTutti = (nomi: string[]) =>
        Promise.all(nomi.map(async (percorso) => ({ percorso, testo: await this.codice(percorso) })))
      const { file, altri } = contesto
      const messaggio = componi({
        mappa: scriviMappa(mappaDi(await leggiTutti(this.elenco))),
        chat: prima,
        domanda: testo,
        contesto,
        aperti: await leggiTutti([...(file ? [file.percorso] : []), ...altri.slice(-ALTRI_APERTI)]),
        citati: await leggiTutti(percorsi),
      })
      const finale = await chiedi(messaggio, risposta.interruttore, (pezzo) => {
        risposta.testo += pezzo
        if (this.sessione === sessione) this.annuncia({ t: 'pezzo', testo: pezzo })
      })
      if (finale) sessione.chat = [...sessione.chat, { da: 'ai', testo: finale }]
    } catch (errore) {
      // La domanda senza risposta non resta nella chat: puoi correggerla e rimandarla.
      sessione.chat = prima
      if (this.sessione === sessione) {
        this.annuncia({ t: 'senza-risposta', motivo: (errore as Error).message })
      }
    }
    if (this.risposta === risposta) this.risposta = null
    if (this.sessione !== sessione) return // hai ricominciato la sfida
    mostra()
    await this.salva()
  }

  // ---------- Soluzione ----------

  async soluzione(): Promise<Soluzione | null> {
    if (!this.sessione || this.sessione.stato === 'in-corso') return null
    const { bug } = JSON.parse(
      await readFile(join(this.cartelle.soluzione, 'soluzione.json'), 'utf8'),
    ) as Pick<Soluzione, 'bug'>
    const corretti = join(this.cartelle.soluzione, 'progetto')
    const tutti = new Set([...(await elencoFile(this.partenza)), ...(await elencoFile(this.progetto))])
    const confronti: Confronto[] = []
    for (const percorso of tutti) {
      const prima = (await leggiSeEsiste(join(this.partenza, percorso))) ?? ''
      const tuo = (await leggiSeEsiste(join(this.progetto, percorso))) ?? ''
      const riferimento = await leggiSeEsiste(join(corretti, percorso))
      if (riferimento !== null || tuo !== prima) {
        confronti.push({ percorso, prima, tuo, riferimento })
      }
    }
    // Prima i file con un bug.
    confronti.sort((a, b) => Number(b.riferimento !== null) - Number(a.riferimento !== null))
    return { titolo: this.descrizione.titolo, bug, confronti }
  }

  /** Il server si chiude: ferma i programmi nei terminali e salva il tempo. */
  async spegniTutto() {
    this.risposta?.interruttore.abort()
    this.terminali.chiudiTutti()
    this.smettiDiGuardare()
    this.spegni()
    await this.salva()
  }

  /** C'è davvero una cartella di lavoro? Serve se l'hai cancellata a mano. */
  async verifica() {
    if (this.sessione && !(await stat(this.progetto).catch(() => null))) this.sessione = null
  }
}

/** Esegue un comando fino alla fine e ne restituisce il log. */
function lancia(comando: string, cartella: string): Promise<string> {
  const [programma, ...argomenti] = comando.split(' ')
  return new Promise((ok, no) => {
    const processo = spawn(programma, argomenti, {
      cwd: cartella,
      env: ambiente(),
      timeout: TEMPO_MASSIMO_CONSEGNA,
    })
    let log = ''
    const aggiungi = (dati: Buffer) => (log += dati)
    processo.stdout.on('data', aggiungi)
    processo.stderr.on('data', aggiungi)
    processo.on('error', no)
    processo.on('close', () => ok(log))
  })
}

/** Dal log di Maven, perché i test non sono partiti: di solito il codice non compila. */
function motivo(log: string, cartella: string) {
  const righe = log
    .replaceAll(cartella + sep, '')
    .split('\n')
    .filter((r) => /^\[ERROR\] (?!COMPILATION ERROR|Failed to execute|->|\[Help)\S/.test(r))
    .map((r) => r.slice(8))
  return righe.slice(0, 6).join('\n') || log.trim().split('\n').slice(-6).join('\n')
}
