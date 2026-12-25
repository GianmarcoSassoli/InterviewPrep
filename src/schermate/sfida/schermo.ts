import { FitAddon } from '@xterm/addon-fit'
import { Terminal } from '@xterm/xterm'
import '@xterm/xterm/css/xterm.css'

const CARATTERE = 'Atkinson Hyperlegible Mono Variable'
const RIGHE_PER_AI = 200

const scuro = matchMedia('(prefers-color-scheme: dark)')

/** I colori dell'app. Gli altri li sistema xterm, garantendo il contrasto con lo sfondo. */
function tema() {
  const stile = getComputedStyle(document.documentElement)
  const colore = (nome: string) => stile.getPropertyValue(nome).trim()
  return {
    background: colore('--fondo'),
    foreground: colore('--inchiostro'),
    cursor: colore('--inchiostro'),
    cursorAccent: colore('--fondo'),
    selectionBackground: colore('--selezione'),
    green: colore('--accento'),
    cyan: colore('--accento'),
    brightBlack: colore('--tenue'),
  }
}

/** Lo schermo di un terminale. Vive fuori da React: cambiando scheda non perde nulla. */
export class Schermo {
  private nodo = document.createElement('div')
  private terminale = new Terminal({
    fontFamily: `"${CARATTERE}", ui-monospace, monospace`,
    fontSize: 13,
    lineHeight: 1.25,
    scrollback: 5000,
    minimumContrastRatio: 4.5,
    theme: tema(),
  })
  private adatta = new FitAddon()
  private ripristino = false
  private aperto = false
  private vuoleFuoco = false
  private cambioTema = () => {
    this.terminale.options.theme = tema()
  }

  constructor(
    suScritto: (dati: string) => void,
    private suMisura: (colonne: number, righe: number) => void,
  ) {
    this.nodo.className = 'h-full'
    this.terminale.loadAddon(this.adatta)
    // Riscrivendo l'uscita passata, xterm risponderebbe di nuovo a vecchie domande della shell.
    this.terminale.onData((dati) => {
      if (!this.ripristino) suScritto(dati)
    })
    this.terminale.onResize(({ cols, rows }) => suMisura(cols, rows))
    scuro.addEventListener('change', this.cambioTema)
  }

  /** Mette lo schermo nella pagina e lo adatta quando il riquadro cambia misura. */
  mostra(contenitore: HTMLElement) {
    contenitore.append(this.nodo)
    const misura = () => {
      if (this.nodo.clientHeight > 0) this.adatta.fit()
    }
    const osserva = new ResizeObserver(misura)
    let tolto = false
    // Il carattere va caricato prima, altrimenti xterm misura quello sbagliato.
    void document.fonts.load(`13px "${CARATTERE}"`).finally(() => {
      if (tolto) return
      if (!this.aperto) this.terminale.open(this.nodo)
      this.aperto = true
      misura()
      this.suMisura(this.terminale.cols, this.terminale.rows)
      osserva.observe(contenitore)
      if (this.vuoleFuoco) this.fuoco()
    })
    return () => {
      tolto = true
      osserva.disconnect()
      this.nodo.remove()
    }
  }

  scrivi(dati: string, daCapo = false) {
    if (!daCapo) return this.terminale.write(dati)
    this.ripristino = true
    this.terminale.reset()
    this.terminale.write(dati, () => {
      this.ripristino = false
    })
  }

  /** Porta la tastiera su questo terminale, appena è nella pagina. */
  fuoco() {
    this.vuoleFuoco = !this.nodo.isConnected
    if (!this.vuoleFuoco) this.terminale.focus()
  }

  /** Le ultime righe così come si leggono, senza colori. */
  testo(): string {
    const { active } = this.terminale.buffer
    const righe: string[] = []
    for (let i = 0; i < active.length; i++) {
      const riga = active.getLine(i)
      if (!riga) continue
      if (riga.isWrapped && righe.length > 0) righe[righe.length - 1] += riga.translateToString(true)
      else righe.push(riga.translateToString(true))
    }
    return righe.join('\n').trimEnd().split('\n').slice(-RIGHE_PER_AI).join('\n')
  }

  chiudi() {
    scuro.removeEventListener('change', this.cambioTema)
    this.terminale.dispose()
    this.nodo.remove()
  }
}
