import { randomUUID } from 'node:crypto'
import { readdir, readFile } from 'node:fs/promises'
import type { IncomingMessage, Server, ServerResponse } from 'node:http'
import type { Duplex } from 'node:stream'
import { join } from 'node:path'
import type { Plugin } from 'vite'
import { WebSocketServer } from 'ws'
import { leggiRisultati } from '../../src/logica/risultati.ts'
import type { Recap, Risultato, SchedaSfida } from '../../src/tipiInterview.ts'
import { corpo, scrivi, stessaOrigine } from '../salvaSuFile.ts'
import { type Descrizione, Sfida } from './sfida.ts'
import { SfidaAgent } from './sfidaAgent.ts'

export const INDIRIZZO = '/api/interview'

/** Un errore da mostrare così com'è, con il suo codice HTTP. */
class Rifiuto extends Error {
  constructor(
    public codice: number,
    messaggio: string,
  ) {
    super(messaggio)
  }
}

/**
 * I terminali eseguono comandi sul tuo computer: si collega solo la pagina dell'app.
 * Il nome dell'host va controllato perché un sito esterno può puntare il suo dominio a 127.0.0.1.
 */
export function paginaDellApp({ headers }: Pick<IncomingMessage, 'headers'>) {
  const nome = headers.host?.replace(/:\d+$/, '')
  return (
    (nome === 'localhost' || nome === '127.0.0.1' || nome === '[::1]') &&
    headers.origin === `http://${headers.host}`
  )
}

/** Sfide, terminali e risultati. `radice` è la cartella interview, `fileRisultati` il loro JSON. */
export function creaInterview(radice: string, fileRisultati: string) {
  const sfide = new Map<string, Promise<Sfida>>()
  const ws = new WebSocketServer({ noServer: true })
  let coda: Promise<unknown> = Promise.resolve()

  async function risultati(): Promise<Risultato[]> {
    try {
      return leggiRisultati(JSON.parse(await readFile(fileRisultati, 'utf8')))
    } catch (errore) {
      if ((errore as NodeJS.ErrnoException).code === 'ENOENT') return []
      throw new Error(`dati/interview.json non si può leggere: ${(errore as Error).message}`)
    }
  }

  /** Una modifica alla volta, così due consegne vicine non si cancellano. */
  function modifica(cambia: (prima: Risultato[]) => Risultato[]) {
    const turno = coda.then(async () =>
      scrivi(fileRisultati, JSON.stringify(cambia(await risultati()), null, 2)),
    )
    coda = turno.catch(() => {})
    return turno
  }

  async function registra(r: Omit<Risultato, 'id'>) {
    const id = randomUUID()
    await modifica((prima) => [...prima, { id, ...r }])
    return id
  }
  const completa = (id: string, recap: Recap) =>
    modifica((prima) => prima.map((r) => (r.id === id ? { ...r, recap } : r)))

  async function apri(id: string): Promise<Sfida> {
    const cartelle = {
      sfida: join(radice, 'sfide', id),
      soluzione: join(radice, 'soluzioni', id),
      lavoro: join(radice, 'lavoro', id),
    }
    const descrizione: Descrizione = JSON.parse(
      await readFile(join(cartelle.sfida, 'sfida.json'), 'utf8'),
    )
    const sfida = descrizione.ticket
      ? new SfidaAgent(completa, id, cartelle, descrizione, registra)
      : new Sfida(id, cartelle, descrizione, registra)
    await sfida.carica()
    return sfida
  }

  async function trova(id: string): Promise<Sfida> {
    if (!/^[\w-]+$/.test(id)) throw new Rifiuto(404, 'Questa sfida non esiste.')
    let sfida = sfide.get(id)
    if (!sfida) {
      sfida = apri(id)
      sfide.set(id, sfida)
      sfida.catch(() => sfide.delete(id))
    }
    try {
      const pronta = await sfida
      await pronta.verifica()
      return pronta
    } catch (errore) {
      if ((errore as NodeJS.ErrnoException).code !== 'ENOENT') throw errore
      throw new Rifiuto(404, 'Questa sfida non esiste.')
    }
  }

  /** Dalla più facile alla più difficile. */
  async function schede() {
    const cartelle = await readdir(join(radice, 'sfide'), { withFileTypes: true })
    const id = cartelle.filter((c) => c.isDirectory()).map((c) => c.name)
    const trovate = (await Promise.all(id.map(trova))).map((s) => s.scheda())
    const grado = ({ livello }: SchedaSfida) => 'EMH'.indexOf(livello)
    return trovate.sort((a, b) => grado(a) - grado(b) || a.titolo.localeCompare(b.titolo))
  }

  async function rispondi(richiesta: IncomingMessage): Promise<unknown> {
    const url = new URL(richiesta.url ?? '/', 'http://localhost')
    const [, primo, id = '', azione] = url.pathname.split('/')
    const cosa = `${richiesta.method} ${primo}${azione ? ` ${azione}` : ''}`

    if (cosa === 'GET sfide' && !id) return schede()
    if (cosa === 'GET risultati') return risultati()

    const sfida = await trova(id)
    const percorso = url.searchParams.get('percorso') ?? ''
    switch (cosa) {
      case 'POST sfide inizia':
        return sfida.inizia()
      case 'POST sfide ricomincia':
        return sfida.ricomincia()
      case 'POST sfide arrenditi':
        return sfida.arrenditi()
      case 'POST sfide consegna':
        return sfida.consegna()
      case 'GET sfide soluzione': {
        const soluzione = await sfida.soluzione()
        if (!soluzione) throw new Rifiuto(403, 'La soluzione si vede dopo la consegna.')
        return soluzione
      }
      case 'GET sfide anteprima':
        return sfida.anteprimaAttiva()
      case 'GET sfide file':
        return sfida.leggi(percorso)
      case 'PUT sfide file': {
        const { testo, da } = JSON.parse(await corpo(richiesta))
        const versione = await sfida.scrivi(percorso, testo, da)
        if (versione === null) throw new Rifiuto(409, 'Il file è cambiato fuori da questa pagina.')
        return { versione }
      }
    }
    if (sfida instanceof SfidaAgent) {
      switch (cosa) {
        case 'GET sfide spiegazione':
          return sfida.spiegazione()
        case 'POST sfide ticket': {
          const { spiegazione } = JSON.parse(await corpo(richiesta))
          return sfida.consegnaTicket(String(spiegazione ?? ''))
        }
        case 'POST sfide salta':
          return sfida.salta()
        case 'GET sfide finale': {
          const finale = sfida.vistaFinale()
          if (!finale) throw new Rifiuto(403, 'Il recap si vede dopo l’ultimo ticket.')
          return finale
        }
        case 'POST sfide risposte': {
          const { risposte } = JSON.parse(await corpo(richiesta))
          return sfida.rispondiFinale(Array.isArray(risposte) ? risposte.map(String) : [])
        }
        case 'POST sfide riprova':
          return sfida.riprovaFinale()
      }
    }
    throw new Rifiuto(404, 'Indirizzo sconosciuto.')
  }

  async function gestisci(richiesta: IncomingMessage, risposta: ServerResponse) {
    const manda = (codice: number, dati: unknown) => {
      risposta.writeHead(codice, {
        'Content-Type': 'application/json; charset=utf-8',
        'Cache-Control': 'no-store',
      })
      risposta.end(JSON.stringify(dati ?? null))
    }
    // Leggere non cambia nulla; per tutto il resto la richiesta deve venire dall'app.
    const ammessa =
      richiesta.method === 'GET' ? stessaOrigine(richiesta) : paginaDellApp(richiesta)
    if (!ammessa) return manda(403, { errore: 'Richiesta non ammessa.' })
    try {
      manda(200, await rispondi(richiesta))
    } catch (e) {
      const codice = e instanceof Rifiuto ? e.codice : 500
      manda(codice, { errore: (e as Error).message })
    }
  }

  /** Il collegamento continuo con la pagina di una sfida: terminali, test, cronometro e chat. */
  function collega(richiesta: IncomingMessage, presa: Duplex, testa: Buffer) {
    const url = new URL(richiesta.url ?? '/', 'http://localhost')
    if (url.pathname !== `${INDIRIZZO}/collegamento`) return // è di Vite
    if (!paginaDellApp(richiesta)) {
      presa.end('HTTP/1.1 403 Forbidden\r\n\r\n')
      return
    }
    ws.handleUpgrade(richiesta, presa, testa, (pagina) => {
      pagina.on('error', () => pagina.terminate())
      trova(url.searchParams.get('sfida') ?? '')
        .then((sfida) => sfida.collega(pagina))
        .catch((errore: Error) => pagina.close(4404, errore.message.slice(0, 100)))
    })
  }

  async function chiudi() {
    for (const pagina of ws.clients) pagina.terminate()
    const aperte = await Promise.allSettled(sfide.values())
    await Promise.all(aperte.map((s) => (s.status === 'fulfilled' ? s.value.spegniTutto() : null)))
  }

  return { gestisci, collega, chiudi }
}

/** Collega la sezione Interview al server locale che già avvii con `npm run dev`. */
export function interview(radice: string, fileRisultati: string): Plugin {
  return {
    name: 'interview',
    apply: 'serve',
    configureServer(server) {
      const { gestisci, collega, chiudi } = creaInterview(radice, fileRisultati)
      server.middlewares.use(INDIRIZZO, (rq, rs) => void gestisci(rq, rs))
      const http = server.httpServer as Server | null
      http?.on('upgrade', collega)
      http?.on('close', () => void chiudi())
    },
  }
}
