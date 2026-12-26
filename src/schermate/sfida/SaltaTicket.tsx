import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router'
import { chiama } from '../../db/interview'
import type { Banco } from './banco'

interface Props {
  banco: Banco
  numero: number
  ultimo: boolean
  chiudi: () => void
  avanti: () => void
}

/** Chiede conferma prima di lasciare un ticket aperto. */
export function SaltaTicket({ banco, numero, ultimo, chiudi, avanti }: Props) {
  const finestra = useRef<HTMLDialogElement>(null)
  const naviga = useNavigate()
  const [occupata, setOccupata] = useState(false)
  const [errore, setErrore] = useState('')
  useEffect(() => finestra.current?.showModal(), [])

  async function salta() {
    setOccupata(true)
    try {
      await banco.documenti.salvaTutto()
      const { finita } = await chiama<{ finita: boolean }>('POST', `sfide/${banco.id}/salta`)
      if (finita) return void naviga(`/interview/${banco.id}/fine`)
      finestra.current?.close()
      avanti()
    } catch (e) {
      setErrore((e as Error).message)
      setOccupata(false)
    }
  }

  return (
    <dialog ref={finestra} onClose={chiudi} aria-labelledby="titolo-salta" className="finestra">
      <h2 id="titolo-salta">Vuoi saltare il ticket {numero}?</h2>
      <p className="mt-2">
        {ultimo
          ? 'È l’ultimo: la prova finisce e passi alle domande dell’Interviewer.'
          : 'Resta aperto e non puoi tornarci. Il prossimo parte dal codice che hai adesso.'}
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
        <button type="button" className="bottone" disabled={occupata} onClick={() => void salta()}>
          {ultimo ? 'Salta e finisci' : 'Salta'}
        </button>
      </div>
    </dialog>
  )
}
