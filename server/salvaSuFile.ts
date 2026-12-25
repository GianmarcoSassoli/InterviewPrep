import { mkdir, open, readFile, rename } from 'node:fs/promises'
import type { IncomingMessage, ServerResponse } from 'node:http'
import { dirname } from 'node:path'
import type { Plugin } from 'vite'

export const INDIRIZZO = '/api/dati'

/** Contenuto del file, oppure null se non esiste ancora. */
async function leggi(percorso: string): Promise<string | null> {
  try {
    return await readFile(percorso, 'utf8')
  } catch (errore) {
    if ((errore as NodeJS.ErrnoException).code === 'ENOENT') return null
    throw errore
  }
}

/** Scrive su un file provvisorio e poi lo rinomina: il file vero non resta mai a metà. */
export async function scrivi(percorso: string, contenuto: string) {
  await mkdir(dirname(percorso), { recursive: true })
  const provvisorio = `${percorso}.tmp`
  const file = await open(provvisorio, 'w')
  try {
    await file.writeFile(contenuto)
    await file.sync()
  } finally {
    await file.close()
  }
  await rename(provvisorio, percorso)
}

export async function corpo(richiesta: IncomingMessage) {
  const pezzi: Buffer[] = []
  for await (const pezzo of richiesta) pezzi.push(pezzo as Buffer)
  return Buffer.concat(pezzi).toString('utf8')
}

/** Accetta solo richieste che arrivano dall'app stessa, non da altri siti aperti nel browser. */
export function stessaOrigine(richiesta: IncomingMessage) {
  const { origin, host } = richiesta.headers
  return !origin || origin === `http://${host}`
}

/**
 * GET restituisce il file dei progressi, o null se non c'è.
 * PUT lo sostituisce, ma solo se chi scrive è partito dall'ultima revisione: se nel frattempo
 * ha salvato un altro browser risponde 409 e il file non cambia.
 */
export function gestisci(percorso: string) {
  let coda: Promise<unknown> = Promise.resolve() // una scrittura alla volta

  return async (richiesta: IncomingMessage, risposta: ServerResponse) => {
    const rispondi = (codice: number, testo: string) => {
      risposta.writeHead(codice, {
        'Content-Type': 'application/json; charset=utf-8',
        'Cache-Control': 'no-store',
      })
      risposta.end(testo)
    }
    const errore = (codice: number, messaggio: string) =>
      rispondi(codice, JSON.stringify({ errore: messaggio }))

    try {
      if (!stessaOrigine(richiesta)) return errore(403, 'Richiesta non ammessa.')
      if (richiesta.method === 'GET') return rispondi(200, (await leggi(percorso)) ?? 'null')
      if (richiesta.method !== 'PUT') return errore(405, 'Metodo non ammesso.')

      const testo = await corpo(richiesta)
      const nuova: unknown = JSON.parse(testo)?.revisione
      if (typeof nuova !== 'number') return errore(400, 'Manca la revisione.')

      const turno = coda.then(async () => {
        const attuale = await leggi(percorso)
        const revisione = attuale === null ? 0 : JSON.parse(attuale).revisione
        if (nuova !== revisione + 1) return false
        await scrivi(percorso, testo)
        return true
      })
      coda = turno.catch(() => {})
      if (await turno) rispondi(200, 'true')
      else errore(409, 'Il file è stato aggiornato da un altro browser.')
    } catch (e) {
      errore(500, `Il file dei progressi non si può leggere o scrivere: ${(e as Error).message}`)
    }
  }
}

/** Collega il file dei progressi al server locale che già avvii con `npm run dev`. */
export function salvaSuFile(percorso: string): Plugin {
  const gestore = gestisci(percorso)
  return {
    name: 'salva-su-file',
    configureServer: (server) => {
      server.middlewares.use(INDIRIZZO, (rq, rs) => void gestore(rq, rs))
    },
    configurePreviewServer: (server) => {
      server.middlewares.use(INDIRIZZO, (rq, rs) => void gestore(rq, rs))
    },
  }
}
