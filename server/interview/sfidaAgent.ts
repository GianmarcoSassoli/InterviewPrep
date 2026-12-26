import { randomUUID } from 'node:crypto'
import { cp, readFile, rm } from 'node:fs/promises'
import { join } from 'node:path'
import { differenze } from '../../src/logica/differenze.ts'
import type {
  Bug,
  EsitoTicket,
  MessaggioChat,
  Misura,
  Modo,
  Numeri,
  Ordine,
  Proposta,
  Recap,
  SchedaSfida,
  StatoTest,
  Ticket,
  VistaAgent,
  VistaFinale,
} from '../../src/tipiInterview.ts'
import { cercaIn, type Mani, raccontaTest, regoleAgente, sostituisci, strumentiPer } from './agente.ts'
import { chiedi, HAIKU } from './claude.ts'
import { type Caso, controllaTicket, misuraTest } from './controlli.ts'
import {
  copiaProgetto,
  daMostrare,
  dentro,
  elencoFile,
  leggiSeEsiste,
  salvaFile,
  versioneDi,
} from './file.ts'
import {
  CRITERI,
  type Evento,
  type FilePrimaDopo,
  type Prova,
  type Risposta,
  scriviDomande,
  scriviRecap,
} from './interviewer.ts'
import { lanciaTest } from './maven.ts'
import { componiPm, REGOLE_PM } from './pm.ts'
import { type Sessione, Sfida } from './sfida.ts'

/** Aggiunge il recap a un risultato già salvato. */
export type Completa = (id: string, recap: Recap) => Promise<unknown>

interface SessioneAgent extends Sessione {
  ticket: { stato: Ticket['stato']; spiegazione: string }[] // solo quelli arrivati
  pm: MessaggioChat[]
  proposte: Proposta[]
  eventi: Evento[]
  // Dopo l'ultimo ticket
  risultato: string | null // l'id in dati/interview.json
  domande: Risposta[] | null
  risposto: boolean
  misura: Misura | null
  recap: Recap | null
}

/** soluzioni/<sfida>/ticket/<numero>/ticket.json */
interface SchedaTicket {
  domande: string[] // le domande importanti da fare al PM
  casi: { cartella: string; caso: string }[] // una versione sbagliata per ogni caso
}

const MODI: Record<Modo, string> = { ask: 'Ask', plan: 'Plan', agent: 'Agent' }
const RECENTE = 3000 // ms: un cambiamento sul disco subito dopo una modifica accettata è quella

/** Una sfida con i ticket in fila, il PM, un agente che modifica il codice e l'Interviewer finale. */
export class SfidaAgent extends Sfida {
  private decisioni = new Map<string, (esito: string) => void>()
  private passi: string[] = []
  private pmScrive: AbortController | null = null
  private consegnando: AbortController | null = null // la consegna di un ticket
  private misurazione: { promessa: Promise<Misura>; interruttore: AbortController } | null = null
  private finale: { interruttore: AbortController; problema: string; occupato: boolean } | null = null
  private scritti = new Map<string, number>() // file scritti dall'agente, e quando

  constructor(
    private completa: Completa,
    ...resto: ConstructorParameters<typeof Sfida>
  ) {
    super(...resto)
  }

  private get mia() {
    return this.sessione as SessioneAgent | null
  }
  private get testi() {
    return this.descrizione.ticket!
  }
  private cartellaTicket(numero: number) {
    return join(this.cartelle.soluzione, 'ticket', String(numero))
  }
  private arrivo(numero: number) {
    return join(this.cartelle.lavoro, 'arrivo', String(numero))
  }

  async carica() {
    await super.carica()
    // Una modifica in attesa non sopravvive al riavvio: l'agente non c'è più.
    for (const p of this.mia?.proposte ?? []) if (p.stato === 'attesa') p.stato = 'annullata'
  }

  scheda(): SchedaSfida {
    const chiusi = this.mia?.ticket.filter((t) => t.stato === 'chiuso').length ?? 0
    return {
      ...super.scheda(),
      modalita: 'agent',
      ticket: { chiusi, totali: this.testi.length },
    }
  }

  protected nuovaSessione(): SessioneAgent {
    return {
      ...super.nuovaSessione(),
      ticket: [{ stato: 'aperto', spiegazione: '' }],
      pm: [],
      proposte: [],
      eventi: [],
      risultato: null,
      domande: null,
      risposto: false,
      misura: null,
      recap: null,
    }
  }

  protected async suNuovaProva() {
    await copiaProgetto(this.partenza, this.arrivo(1))
    this.segna('Ticket 1 arrived')
  }

  protected fermaAi() {
    super.fermaAi()
    this.annullaProposte()
    this.pmScrive?.abort()
    this.pmScrive = null
    this.passi = []
    this.finale?.interruttore.abort()
    this.finale = null
    this.consegnando?.abort()
    this.consegnando = null
    this.misurazione?.interruttore.abort()
    this.misurazione = null
  }

  async arrenditi() {
    throw new Error('In questa sfida puoi saltare i ticket.')
  }

  protected vista(): VistaAgent {
    const s = this.mia!
    return {
      ticket: s.ticket.map(({ stato }, i) => ({ numero: i + 1, testo: this.testi[i], stato })),
      totali: this.testi.length,
      pm: s.pm,
      pmScrive: this.pmScrive !== null,
      passi: this.passi,
      proposta: s.proposte.find((p) => p.stato === 'attesa') ?? null,
    }
  }

  private mostra() {
    if (this.mia) this.annuncia({ t: 'agent', agent: this.vista() })
  }

  /** Il ticket a cui stai lavorando. */
  private get corrente() {
    return this.mia!.ticket.length
  }

  private segna(testo: string) {
    this.mia?.eventi.push({ secondi: Math.floor(this.ms() / 1000), testo })
  }

  protected suFileCambiati(percorsi: string[]) {
    if (this.mia?.stato !== 'in-corso') return
    for (const p of percorsi) {
      if (Date.now() - (this.scritti.get(p) ?? 0) < RECENTE) continue
      // Basta la prima volta per ogni ticket: conta l'ordine, non ogni salvataggio.
      const testo = `Changed ${p} by hand (ticket ${this.corrente})`
      if (!this.mia.eventi.some((e) => e.testo === testo)) this.segna(testo)
    }
  }

  protected suTestFiniti({ prove, quando }: StatoTest) {
    if (this.mia?.stato !== 'in-corso' || !quando || Date.now() - quando > 10_000) return
    const falliti = prove.filter((p) => !p.passata).map((p) => p.nome)
    this.segna(
      falliti.length === 0
        ? `Ran the tests: all ${prove.length} pass`
        : `Ran the tests: ${falliti.length} of ${prove.length} fail (${falliti.slice(0, 5).join(', ')})`,
    )
  }

  protected esegui(ordine: Ordine) {
    if (ordine.t === 'chiedi-pm') void this.rispondiPm(ordine.testo)
    else if (ordine.t === 'decidi') this.decidi(ordine)
    else {
      if (ordine.t === 'ferma') this.annullaProposte()
      super.esegui(ordine)
    }
  }

  // ---------- L'agente ----------

  protected async rispondi(ordine: Extract<Ordine, { t: 'chiedi' }>) {
    const s = this.mia
    if (!s || s.stato !== 'in-corso' || this.risposta) return
    const modo = ordine.modo ?? 'ask'
    const prima = s.chat
    const risposta = { testo: '', interruttore: new AbortController() }
    const ticket = this.corrente
    const mostra = () => {
      if (this.mia !== s) return
      this.annuncia({ t: 'chat', chat: s.chat, inArrivo: this.risposta?.testo ?? null })
    }
    this.risposta = risposta
    this.passi = []
    s.chat = [...prima, { da: 'tu', testo: ordine.testo, ticket, modo }]
    mostra()
    let finale = ''
    let problema = ''
    try {
      const messaggio = await this.preparaMessaggio(ordine, prima)
      this.segna(`Wrote to the agent in ${MODI[modo]} mode`)
      finale = await chiedi({
        modello: HAIKU,
        regole: regoleAgente(modo),
        messaggio,
        interruttore: risposta.interruttore,
        impegno: 'medium',
        strumenti: await strumentiPer(modo, this.mani(risposta.interruttore.signal)),
        suPezzo: (pezzo) => {
          risposta.testo += pezzo
          if (this.mia === s) this.annuncia({ t: 'pezzo', testo: pezzo })
        },
      })
    } catch (errore) {
      problema = (errore as Error).message
    }
    if (this.mia !== s) return // hai ricominciato la sfida
    const { passi } = this
    this.annullaProposte()
    const testo = risposta.testo.trim() || finale
    if (testo || passi.length > 0) {
      s.chat = [...s.chat, { da: 'ai', testo, ticket, passi }]
    } else {
      s.chat = prima // la domanda torna nel campo: puoi correggerla e rimandarla
    }
    if (this.risposta === risposta) this.risposta = null
    this.passi = []
    mostra()
    this.mostra()
    if (problema) this.annuncia({ t: 'senza-risposta', motivo: problema })
    await this.salva()
  }

  private passo(testo: string) {
    // Rileggere lo stesso file non aggiunge nulla.
    if (this.passi.at(-1) !== testo) this.passi = [...this.passi, testo]
    this.mostra()
  }

  private mani(signal: AbortSignal): Mani {
    const nome = (percorso: string) => percorso.split('/').at(-1)!
    const esiste = (percorso: string) => {
      if (percorso !== 'README.md' && !this.elenco.includes(percorso)) {
        throw new Error(`There is no file "${percorso}". Use a path from project_map.`)
      }
    }
    const modificabile = (percorso: string) => {
      if (!percorso.startsWith('src/') || !daMostrare(percorso)) {
        throw new Error('You can only change files under src/.')
      }
      dentro(this.progetto, percorso)
    }
    return {
      elenco: () => ['README.md', ...this.elenco],
      leggi: async (percorso) => {
        esiste(percorso)
        this.passo(`Ha letto ${nome(percorso)}`)
        const testo = await this.codice(percorso)
        return testo
          .split('\n')
          .map((riga, i) => `${i + 1}  ${riga}`)
          .join('\n')
      },
      cerca: async (testo) => {
        this.passo(`Ha cercato “${testo.slice(0, 40)}”`)
        const file = await Promise.all(
          this.elenco.map(async (percorso) => ({ percorso, testo: await this.codice(percorso) })),
        )
        return cercaIn(file, testo)
      },
      cambia: async (percorso, vecchio, nuovo) => {
        esiste(percorso)
        modificabile(percorso)
        const prima = await this.codice(percorso)
        const dopo = sostituisci(prima, vecchio, nuovo)
        return this.proponi({ percorso, prima, dopo }, signal, (adesso) =>
          sostituisci(adesso ?? '', vecchio, nuovo),
        )
      },
      crea: async (percorso, testo) => {
        modificabile(percorso)
        if ((await leggiSeEsiste(dentro(this.progetto, percorso))) !== null) {
          throw new Error('This file already exists: use edit_file.')
        }
        return this.proponi({ percorso, prima: null, dopo: testo }, signal, (adesso) => {
          if (adesso !== null) throw new Error()
          return testo
        })
      },
      test: async () => {
        const { prove, errore } = await this.provaTest(signal)
        const falliti = prove.filter((p) => !p.passata).length
        this.passo(
          prove.length === 0
            ? 'Ha lanciato i test: il codice non compila'
            : falliti === 0
              ? `Ha lanciato i test: passano tutti (${prove.length})`
              : `Ha lanciato i test: ${falliti} ${falliti === 1 ? 'fallito' : 'falliti'} su ${prove.length}`,
        )
        return raccontaTest(prove, errore)
      },
    }
  }

  /** I test li lancia su una copia, poi i risultati compaiono nel riquadro Test. */
  private async provaTest(signal: AbortSignal) {
    const { test } = this.descrizione
    const copia = join(this.cartelle.lavoro, 'agente')
    try {
      await copiaProgetto(this.progetto, copia)
      const esito = await lanciaTest(copia, test, [], signal)
      const miei = join(this.progetto, test.rapporti)
      if (!this.test.inCorso && esito.prove.length > 0) {
        await rm(miei, { recursive: true, force: true })
        await cp(join(copia, test.rapporti), miei, { recursive: true })
      }
      return esito
    } finally {
      await rm(copia, { recursive: true, force: true }).catch(() => {})
    }
  }

  /** Mostra una modifica e aspetta che tu decida. `applica` la rifà sul file com'è in quel momento. */
  private async proponi(
    { percorso, prima, dopo }: { percorso: string; prima: string | null; dopo: string },
    signal: AbortSignal,
    applica: (adesso: string | null) => string,
  ): Promise<string> {
    const s = this.mia!
    if (signal.aborted) return 'Cancelled.'
    const proposta: Proposta = {
      id: randomUUID(),
      ticket: this.corrente,
      percorso,
      prima,
      dopo,
      stato: 'attesa',
      motivo: '',
    }
    s.proposte.push(proposta)
    const decisione = new Promise<string>((ok) => this.decisioni.set(proposta.id, ok))
    this.mostra()
    const scelta = await decisione
    this.decisioni.delete(proposta.id)
    const file = percorso.split('/').at(-1)!
    if (this.mia !== s || scelta === 'annullata') {
      proposta.stato = 'annullata'
      return 'Cancelled: the candidate stopped you.'
    }
    if (scelta === 'rifiutata') {
      proposta.stato = 'rifiutata'
      this.segna(`Rejected a change by the agent to ${file}`)
      this.passo(`Modifica a ${file}: rifiutata`)
      const perche = proposta.motivo ? ` Reason: ${proposta.motivo}` : ' No reason given.'
      return `The candidate rejected this change.${perche}`
    }
    try {
      const adesso = await leggiSeEsiste(dentro(this.progetto, percorso))
      const testo = applica(adesso)
      this.scritti.set(percorso, Date.now())
      const versione = adesso === null ? null : versioneDi(adesso)
      if ((await salvaFile(this.progetto, percorso, testo, versione)) === null) throw new Error()
      proposta.prima = adesso
      proposta.dopo = testo
    } catch {
      proposta.stato = 'annullata'
      this.passo(`Modifica a ${file}: non applicata, il file era cambiato`)
      return 'Not applied: the file changed in the meantime. Read it again before proposing the change.'
    }
    proposta.stato = 'accettata'
    this.elenco = await elencoFile(this.progetto)
    this.annuncia({ t: 'elenco', elenco: this.elenco })
    this.segna(`Accepted a change by the agent to ${file}`)
    this.passo(`Modifica a ${file}: accettata`)
    return 'Accepted and saved.'
  }

  private decidi({ id, accetta, motivo }: Extract<Ordine, { t: 'decidi' }>) {
    const proposta = this.mia?.proposte.find((p) => p.id === id)
    if (!proposta || proposta.stato !== 'attesa') return
    proposta.motivo = motivo.trim()
    this.decisioni.get(id)?.(accetta ? 'accettata' : 'rifiutata')
  }

  private annullaProposte() {
    for (const decidi of this.decisioni.values()) decidi('annullata')
    this.decisioni.clear()
  }

  // ---------- Il PM ----------

  private async rispondiPm(testo: string) {
    const s = this.mia
    const domanda = testo.trim()
    if (!s || s.stato !== 'in-corso' || this.pmScrive || !domanda) return
    const interruttore = new AbortController()
    this.pmScrive = interruttore
    const ticket = this.corrente
    const prima = s.pm
    s.pm = [...prima, { da: 'tu', testo: domanda, ticket }]
    this.mostra()
    try {
      const messaggio = componiPm({
        ticket: this.testi[ticket - 1],
        scheda: await readFile(join(this.cartellaTicket(ticket), 'pm.md'), 'utf8'),
        chat: prima.filter((m) => m.ticket === ticket), // non sa nulla degli altri ticket
        domanda,
      })
      this.segna('Wrote to the product manager')
      const risposta = await chiedi({ modello: HAIKU, regole: REGOLE_PM, messaggio, interruttore })
      if (this.mia !== s) return
      s.pm = [...s.pm, { da: 'ai', testo: risposta, ticket }]
    } catch (errore) {
      if (this.mia !== s) return
      s.pm = prima
      this.annuncia({ t: 'senza-risposta', motivo: (errore as Error).message, pm: true })
    }
    if (this.pmScrive === interruttore) this.pmScrive = null
    this.mostra()
    await this.salva()
  }

  // ---------- Consegnare e saltare ----------

  private libera() {
    const s = this.mia
    if (s?.stato !== 'in-corso') throw new Error('Questa sfida è già finita.')
    if (this.consegnando) throw new Error('Una consegna è già in corso.')
    if (this.risposta) throw new Error('L’agente sta ancora lavorando: aspetta che finisca o fermalo.')
    return s
  }

  /** L'ultima spiegazione scritta per il ticket aperto: se la consegna non riesce non si perde. */
  spiegazione() {
    return this.mia?.ticket.at(-1)?.spiegazione ?? ''
  }

  async consegnaTicket(spiegazione: string): Promise<EsitoTicket> {
    const s = this.libera()
    const controllo = new AbortController()
    this.consegnando = controllo
    const numero = this.corrente
    const ms = this.ms()
    s.ticket[numero - 1].spiegazione = spiegazione.trim()
    try {
      const esito = await controllaTicket({
        progetto: this.progetto,
        arrivo: this.arrivo(numero),
        partenza: this.partenza,
        nascosti: join(this.cartellaTicket(numero), 'test'),
        chiusi: s.ticket.flatMap((t, i) =>
          t.stato === 'chiuso'
            ? [{ numero: i + 1, nascosti: join(this.cartellaTicket(i + 1), 'test') }]
            : [],
        ),
        appoggio: join(this.cartelle.lavoro, 'consegna'),
        test: this.descrizione.test,
        signal: controllo.signal,
      })
      if (this.mia !== s) throw new Error('Hai ricominciato la sfida.')
      const mancano = esito.controlli.filter((c) => !c.esito.passato).map((c) => c.nome)
      this.segna(
        esito.chiuso
          ? `Submitted ticket ${numero}: closed`
          : `Submitted ticket ${numero}: not yet (${mancano.join(', ')})`,
      )
      const finita = esito.chiuso && (await this.avanti('chiuso', ms))
      await this.salva()
      return { ...esito, finita }
    } finally {
      if (this.consegnando === controllo) this.consegnando = null
    }
  }

  async salta(): Promise<{ finita: boolean }> {
    this.libera()
    this.segna(`Skipped ticket ${this.corrente}`)
    const finita = await this.avanti('saltato', this.ms())
    await this.salva()
    return { finita }
  }

  /** Chiude il ticket aperto e fa arrivare il prossimo. Dice se era l'ultimo. */
  private async avanti(stato: 'chiuso' | 'saltato', ms: number) {
    const s = this.mia!
    const numero = this.corrente
    s.ticket[numero - 1].stato = stato
    if (numero < this.testi.length) {
      await copiaProgetto(this.progetto, this.arrivo(numero + 1))
      s.ticket.push({ stato: 'aperto', spiegazione: '' })
      this.segna(`Ticket ${numero + 1} arrived`)
      this.mostra()
      return false
    }
    this.mostra()
    await this.chiudi('finita', ms)
    s.risultato = await this.registra({
      sfida: this.id,
      consegnataIl: new Date().toISOString(),
      secondi: Math.floor(ms / 1000),
      messaggi: s.chat.filter((m) => m.da === 'tu').length,
      ticket: this.scheda().ticket!,
      recap: null,
    })
    void this.lavoraAlFinale()
    return true
  }

  // ---------- Dopo l'ultimo ticket ----------

  vistaFinale(): VistaFinale | null {
    const s = this.mia
    if (s?.stato !== 'finita') return null
    if (!this.finale && !s.recap) void this.lavoraAlFinale() // l'app è stata riavviata
    return {
      titolo: this.descrizione.titolo,
      fase: s.recap ? 'pronto' : s.risposto ? 'recap' : 'domande',
      domande: s.domande,
      inCorso: this.finale?.occupato ?? false,
      problema: this.finale?.problema ?? '',
      recap: s.recap,
    }
  }

  /** Le tue risposte, nell'ordine delle domande. Senza domande si va dritti al recap. */
  async rispondiFinale(risposte: string[]) {
    const s = this.mia
    if (s?.stato !== 'finita' || s.risposto) return
    s.domande = (s.domande ?? []).map((d, i) => ({ ...d, risposta: (risposte[i] ?? '').trim() }))
    s.risposto = true
    await this.salva()
    await this.riprovaFinale()
  }

  async riprovaFinale() {
    if (this.mia?.stato !== 'finita' || this.mia.recap) return
    this.finale?.interruttore.abort()
    void this.lavoraAlFinale()
  }

  /** Misura i test, scrive le domande e, dopo le risposte, il recap. Riprende da dove era rimasto. */
  private async lavoraAlFinale() {
    const s = this.mia!
    const turno = { interruttore: new AbortController(), problema: '', occupato: true }
    this.finale = turno
    try {
      const materiale = await this.materiale()
      // Senza codice né messaggi non c'è niente da valutare.
      const vuota = materiale.modifiche.length === 0 && s.chat.length + s.pm.length === 0
      if (vuota) {
        s.domande ??= []
        s.risposto = true
      }
      // La misura richiede qualche minuto: parte subito, mentre rispondi.
      const misura = this.misura(s)
      misura.catch(() => {}) // l'errore si legge più sotto
      if (!s.domande) {
        const domande = await scriviDomande(materiale, turno.interruttore)
        if (this.finale !== turno || s.risposto) return
        s.domande = domande.map((domanda) => ({ domanda, risposta: '' }))
        await this.salva()
      }
      if (!s.risposto) return
      s.misura = await misura
      await this.salva()
      const numeri = this.numeri(materiale.modifiche, s.misura)
      const recap = vuota
        ? recapVuoto(numeri, s.misura)
        : await scriviRecap(materiale, s.domande!, numeri, s.misura, turno.interruttore)
      if (this.finale !== turno) return
      try {
        if (s.risultato) await this.completa(s.risultato, recap)
      } finally {
        s.recap = recap // anche se dati/interview.json non si può scrivere, qui lo leggi
        await this.salva()
      }
    } catch (errore) {
      turno.problema = (errore as Error).message
    } finally {
      turno.occupato = false
    }
  }

  /** Una sola misura per prova: prosegue mentre rispondi e serve anche se il recap va richiesto. */
  private misura(s: SessioneAgent): Promise<Misura> {
    if (s.misura) return Promise.resolve(s.misura)
    if (!this.misurazione) {
      const interruttore = new AbortController()
      const promessa = this.lanciaMisura(s, interruttore.signal)
      this.misurazione = { promessa, interruttore }
      promessa.catch(() => (this.misurazione = null)) // riprovando riparte
    }
    return this.misurazione.promessa
  }

  private async lanciaMisura(s: SessioneAgent, signal: AbortSignal) {
    const casi: Caso[] = []
    for (const [i, { stato }] of s.ticket.entries()) {
      if (stato !== 'chiuso') continue
      for (const { cartella, caso } of (await this.schedaTicket(i + 1)).casi) {
        const dove = join(this.cartellaTicket(i + 1), 'sbagliate', cartella)
        casi.push({ ticket: i + 1, caso, cartella: dove })
      }
    }
    return misuraTest({
      progetto: this.progetto,
      partenza: this.partenza,
      corretti: join(this.cartelle.soluzione, 'progetto'),
      casi,
      appoggio: join(this.cartelle.lavoro, 'misura'),
      test: this.descrizione.test,
      signal,
    })
  }

  private async schedaTicket(numero: number): Promise<SchedaTicket> {
    return JSON.parse(await readFile(join(this.cartellaTicket(numero), 'ticket.json'), 'utf8'))
  }

  private async materiale(): Promise<Prova> {
    const s = this.mia!
    const { bug, confronti } = (await this.soluzione())!
    const diversi = (dopo: (c: (typeof confronti)[number]) => string | null): FilePrimaDopo[] =>
      confronti.flatMap((c) => {
        const nuovo = dopo(c)
        return nuovo === null || nuovo === c.prima
          ? []
          : [{ percorso: c.percorso, prima: c.prima, dopo: nuovo }]
      })
    return {
      titolo: this.descrizione.titolo,
      ticket: await Promise.all(
        s.ticket.map(async ({ stato, spiegazione }, i) => ({
          numero: i + 1,
          testo: this.testi[i],
          stato,
          spiegazione,
          domande: (await this.schedaTicket(i + 1)).domande,
          bug: bug.filter((b: Bug) => b.ticket === i + 1),
        })),
      ),
      agente: s.chat,
      pm: s.pm,
      proposte: s.proposte,
      modifiche: diversi((c) => c.tuo),
      riferimento: diversi((c) => c.riferimento),
      eventi: s.eventi,
    }
  }

  private numeri(modifiche: FilePrimaDopo[], misura: Misura): Numeri {
    const s = this.mia!
    const accettate = s.proposte.filter((p) => p.stato === 'accettata')
    return {
      secondi: Math.floor(s.ms / 1000),
      ticket: this.scheda().ticket!,
      casi: { coperti: misura.casi.filter((c) => c.coperto).length, totali: misura.casi.length },
      modifiche: {
        accettate: accettate.length,
        rifiutate: s.proposte.filter((p) => p.stato === 'rifiutata').length,
      },
      righe: chiHaScritto(modifiche, accettate),
      messaggi: {
        agente: s.chat.filter((m) => m.da === 'tu').length,
        pm: s.pm.filter((m) => m.da === 'tu').length,
      },
    }
  }
}

const aggiunte = (prima: string, dopo: string) =>
  differenze(prima, dopo)
    .filter((r) => r.tipo === 'aggiunta' && r.testo.trim())
    .map((r) => r.testo.trim())

/** Le righe aggiunte e rimaste alla fine: quelle proposte dall'agente e accettate, e le tue. */
export function chiHaScritto(
  modifiche: FilePrimaDopo[],
  accettate: Pick<Proposta, 'percorso' | 'prima' | 'dopo'>[],
) {
  const sue = new Map<string, number>()
  for (const { percorso, prima, dopo } of accettate) {
    for (const riga of aggiunte(prima ?? '', dopo)) {
      const chiave = `${percorso}\n${riga}`
      sue.set(chiave, (sue.get(chiave) ?? 0) + 1)
    }
  }
  const righe = { tue: 0, agente: 0 }
  for (const { percorso, prima, dopo } of modifiche) {
    for (const riga of aggiunte(prima, dopo)) {
      const chiave = `${percorso}\n${riga}`
      const restano = sue.get(chiave) ?? 0
      if (restano > 0) {
        sue.set(chiave, restano - 1)
        righe.agente++
      } else righe.tue++
    }
  }
  return righe
}

const recapVuoto = (numeri: Numeri, misura: Misura): Recap => ({
  numeri,
  casi: misura.casi,
  criteri: CRITERI.map((criterio) => ({
    criterio,
    giudizio: 'nv',
    perche: 'Non hai cambiato il codice né scritto messaggi.',
    prova: '',
  })),
  migliorare: [],
  richiesta: null,
})
