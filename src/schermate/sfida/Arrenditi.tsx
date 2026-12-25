import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router'
import { chiama } from '../../db/interview'
import type { Banco } from './banco'

/** Chiede conferma, poi ferma il cronometro e porta alla spiegazione. */
export function Arrenditi({ banco, chiudi }: { banco: Banco; chiudi: () => void }) {
  const finestra = useRef<HTMLDialogElement>(null)
  const naviga = useNavigate()
  const [occupata, setOccupata] = useState(false)
  const [errore, setErrore] = useState('')
  useEffect(() => finestra.current?.showModal(), [])

  async function conferma() {
    setOccupata(true)
    try {
      await banco.documenti.salvaTutto()
      await chiama('POST', `sfide/${banco.id}/arrenditi`)
      void naviga(`/interview/${banco.id}/soluzione`)
    } catch (e) {
      setErrore((e as Error).message)
      setOccupata(false)
    }
  }

  return (
    <dialog ref={finestra} onClose={chiudi} aria-labelledby="titolo-arrenditi" className="finestra">
      <h2 id="titolo-arrenditi">Vuoi arrenderti?</h2>
      <p className="mt-2">
        Il cronometro si ferma, il tempo non viene salvato e vedi la spiegazione dei bug. Il tuo codice
        resta, ma per riprovare dovrai ricominciare.
      </p>
      {errore && (
        <p role="alert" className="mt-3 font-semibold">
          {errore}
        </p>
      )}
      <div className="mt-6 flex gap-3">
        <button type="button" className="bottone bottone-pieno" onClick={() => finestra.current?.close()}>
          Continua a lavorare
        </button>
        <button type="button" className="bottone" disabled={occupata} onClick={() => void conferma()}>
          Mi arrendo
        </button>
      </div>
    </dialog>
  )
}
