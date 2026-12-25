import { useState } from 'react'

const MEMORIA = 'interview-prep:riquadri'
const PASSO = 24 // px a ogni freccia
const LIMITI = { sinistra: [150, 480], destra: [260, 800], basso: [90, 700] } as const
type Misure = Record<keyof typeof LIMITI, number>
const PARTENZA: Misure = { sinistra: 230, destra: 380, basso: 250 }

function ricordate(): Misure {
  try {
    return { ...PARTENZA, ...JSON.parse(localStorage.getItem(MEMORIA) ?? '{}') }
  } catch {
    return PARTENZA
  }
}

/** Le misure dei riquadri, ricordate da questo browser. */
export function useMisure() {
  const [misure, setMisure] = useState(ricordate)
  const cambia = (quale: keyof Misure) => (valore: number) => {
    const [minimo, massimo] = LIMITI[quale]
    setMisure((prima) => {
      const nuove = { ...prima, [quale]: Math.round(Math.min(massimo, Math.max(minimo, valore))) }
      try {
        localStorage.setItem(MEMORIA, JSON.stringify(nuove))
      } catch {
        // le misure valgono solo per questa volta
      }
      return nuove
    })
  }
  return {
    ...misure,
    setSinistra: cambia('sinistra'),
    setDestra: cambia('destra'),
    setBasso: cambia('basso'),
  }
}

interface Props {
  nome: string
  verso: 'colonne' | 'righe'
  contrario?: boolean // il riquadro sta dopo la linea: trascinando avanti si restringe
  valore: number
  cambia: (valore: number) => void
  className: string
}

/** La linea tra due riquadri. Si trascina, oppure si sposta con le frecce. */
export function Divisore({ nome, verso, contrario, valore, cambia, className }: Props) {
  const colonne = verso === 'colonne'
  const segno = contrario ? -1 : 1

  function trascina(e: React.PointerEvent<HTMLDivElement>) {
    const linea = e.currentTarget
    const inizio = colonne ? e.clientX : e.clientY
    linea.setPointerCapture(e.pointerId)
    const muovi = (m: PointerEvent) =>
      cambia(valore + segno * ((colonne ? m.clientX : m.clientY) - inizio))
    const fine = () => {
      linea.removeEventListener('pointermove', muovi)
      linea.removeEventListener('pointerup', fine)
      linea.removeEventListener('pointercancel', fine)
    }
    linea.addEventListener('pointermove', muovi)
    linea.addEventListener('pointerup', fine)
    linea.addEventListener('pointercancel', fine)
  }

  function tasto(e: React.KeyboardEvent) {
    const avanti = colonne ? 'ArrowRight' : 'ArrowDown'
    const indietro = colonne ? 'ArrowLeft' : 'ArrowUp'
    if (e.key !== avanti && e.key !== indietro) return
    e.preventDefault()
    cambia(valore + segno * (e.key === avanti ? PASSO : -PASSO))
  }

  return (
    <div
      role="separator"
      tabIndex={0}
      aria-label={nome}
      aria-orientation={colonne ? 'vertical' : 'horizontal'}
      aria-valuenow={valore}
      onPointerDown={trascina}
      onKeyDown={tasto}
      className={`relative z-10 touch-none bg-linea hover:bg-accento focus-visible:bg-accento focus-visible:outline-none ${
        colonne
          ? 'cursor-col-resize after:absolute after:inset-y-0 after:-inset-x-1'
          : 'cursor-row-resize after:absolute after:inset-x-0 after:-inset-y-1'
      } ${className}`}
    />
  )
}
