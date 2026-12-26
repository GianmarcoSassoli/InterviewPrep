import { mkdir, writeFile } from 'node:fs/promises'
import { createServer, type Server } from 'node:http'
import type { AddressInfo } from 'node:net'
import { dirname, join } from 'node:path'
import { WebSocket } from 'ws'
import { creaInterview } from '../server/interview/index'
import type { Notizia, Ordine } from '../src/tipiInterview'

export async function crea(file: Record<string, string>, radice: string) {
  for (const [percorso, testo] of Object.entries(file)) {
    await mkdir(dirname(join(radice, percorso)), { recursive: true })
    await writeFile(join(radice, percorso), testo)
  }
}

/** Il server delle interview su una cartella di prova, con le pagine che ci si collegano. */
export class ServerProva {
  private server!: Server
  private interview!: ReturnType<typeof creaInterview>
  base = ''

  constructor(private cartella: string) {}

  get risultati() {
    return join(this.cartella, 'dati/interview.json')
  }

  async accendi() {
    this.interview = creaInterview(this.cartella, this.risultati)
    this.server = createServer((rq, rs) => {
      rq.url = rq.url!.replace('/api/interview', '') // come fa Vite
      void this.interview.gestisci(rq, rs)
    })
    this.server.on('upgrade', this.interview.collega)
    await new Promise<void>((ok) => this.server.listen(0, '127.0.0.1', ok))
    this.base = `127.0.0.1:${(this.server.address() as AddressInfo).port}`
  }

  async spegni() {
    await this.interview.chiudi()
    this.server.closeAllConnections()
    this.server.close()
  }

  async chiama<T>(metodo: string, percorso: string, dati?: unknown) {
    const r = await fetch(`http://${this.base}/api/interview/${percorso}`, {
      method: metodo,
      headers: { Origin: `http://${this.base}` },
      body: dati === undefined ? undefined : JSON.stringify(dati),
    })
    return { codice: r.status, corpo: (await r.json()) as T }
  }

  /** Una pagina collegata: raccoglie le notizie e aspetta quella che interessa. */
  async pagina(sfida: string) {
    const presa = new WebSocket(`ws://${this.base}/api/interview/collegamento?sfida=${sfida}`, {
      origin: `http://${this.base}`,
    })
    const notizie: Notizia[] = []
    presa.on('message', (d) => notizie.push(JSON.parse(String(d))))
    const aspetta = async <T extends Notizia['t']>(
      t: T,
      va: (n: Extract<Notizia, { t: T }>) => boolean = () => true,
    ) => {
      for (let i = 0; i < 200; i++) {
        const trovata = notizie.findLast((n) => n.t === t && va(n as never))
        if (trovata) return trovata as Extract<Notizia, { t: T }>
        await new Promise((ok) => setTimeout(ok, 50))
      }
      throw new Error(`Notizia mai arrivata: ${t}`)
    }
    return {
      aspetta,
      notizie,
      manda: (o: Ordine) => presa.send(JSON.stringify(o)),
      chiudi: () => new Promise((ok) => (presa.on('close', ok), presa.close())),
    }
  }
}
