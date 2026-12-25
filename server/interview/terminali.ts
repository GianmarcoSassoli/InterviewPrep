import { basename } from 'node:path'
import { type IPty, spawn } from '@lydell/node-pty'
import type { InfoTerminale } from '../../src/tipiInterview.ts'
import { ambiente } from './ambiente.ts'

const MEMORIA = 200_000 // caratteri tenuti per chi riapre la pagina

interface Terminale {
  id: string
  nome: string
  pty: IPty
  uscita: string
  occupato: boolean
  ultimaUscita: number
}

/** Le shell aperte nella cartella di una sfida. */
export class Terminali {
  private aperti = new Map<string, Terminale>()
  private prossimo = 1
  private shell = process.env.SHELL || '/bin/zsh'

  constructor(
    private suUscita: (id: string, dati: string) => void,
    private suCambio: () => void,
  ) {}

  elenco(): InfoTerminale[] {
    return [...this.aperti.values()].map(({ id, nome, occupato }) => ({ id, nome, occupato }))
  }

  uscite() {
    return [...this.aperti.values()].map(({ id, uscita }) => ({ id, uscita }))
  }

  apri(nome: string, cartella: string): string {
    const id = String(this.prossimo++)
    const pty = spawn(this.shell, process.platform === 'darwin' ? ['-l'] : [], {
      name: 'xterm-256color',
      cols: 100,
      rows: 20,
      cwd: cartella,
      env: { ...ambiente(), COLORTERM: 'truecolor' },
    })
    const terminale: Terminale = { id, nome, pty, uscita: '', occupato: false, ultimaUscita: 0 }
    this.aperti.set(id, terminale)
    pty.onData((dati) => {
      terminale.uscita += dati
      terminale.ultimaUscita = Date.now()
      if (terminale.uscita.length > MEMORIA * 1.5) {
        const resto = terminale.uscita.slice(-MEMORIA)
        terminale.uscita = resto.slice(resto.indexOf('\n') + 1) // mai a metà di una riga
      }
      this.suUscita(id, dati)
    })
    pty.onExit(() => {
      if (this.aperti.delete(id)) this.suCambio()
    })
    this.suCambio()
    return id
  }

  perNome(nome: string) {
    return [...this.aperti.values()].find((t) => t.nome === nome)
  }

  /** Il primo nome libero: terminale 1, terminale 2... */
  nomeLibero() {
    let n = 1
    while (this.perNome(`terminale ${n}`)) n++
    return `terminale ${n}`
  }

  scrivi(id: string, dati: string) {
    this.aperti.get(id)?.pty.write(dati)
  }

  /** Scrive un comando quando la shell ha finito di avviarsi, così non compare due volte. */
  async esegui(id: string, comando: string) {
    const scadenza = Date.now() + 4000
    const terminale = this.aperti.get(id)
    while (terminale && Date.now() < scadenza) {
      if (terminale.ultimaUscita > 0 && Date.now() - terminale.ultimaUscita > 250) break
      await new Promise((ok) => setTimeout(ok, 50))
    }
    this.scrivi(id, `${comando}\r`)
  }

  misura(id: string, colonne: number, righe: number) {
    if (colonne > 1 && righe > 1) this.aperti.get(id)?.pty.resize(colonne, righe)
  }

  /** Guarda in quali terminali c'è un comando in corso: lì in primo piano non c'è la shell. */
  controlla() {
    let cambiato = false
    for (const t of this.aperti.values()) {
      const occupato = basename(t.pty.process).replace(/^-/, '') !== basename(this.shell)
      if (occupato !== t.occupato) cambiato = true
      t.occupato = occupato
    }
    if (cambiato) this.suCambio()
  }

  chiudi(id: string) {
    const terminale = this.aperti.get(id)
    if (!terminale) return
    this.aperti.delete(id)
    termina(terminale.pty)
    this.suCambio()
  }

  chiudiTutti() {
    for (const { pty } of this.aperti.values()) termina(pty)
    this.aperti.clear()
  }
}

/** Come chiudere la finestra di un terminale: la shell avvisa i programmi che ha avviato. */
function termina(pty: IPty) {
  try {
    pty.kill('SIGHUP')
  } catch {
    // era già finito
  }
}
