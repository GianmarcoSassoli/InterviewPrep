import { type Dispatch, type SetStateAction, useEffect, useState } from 'react'
import type { Banco, StatoBanco } from './banco'
import { Conversazione } from './Conversazione'

interface Props {
  banco: Banco
  stato: StatoBanco
  testo: string
  setTesto: Dispatch<SetStateAction<string>>
}

/** La chat con chi ha scritto il ticket. */
export function Pm({ banco, stato, testo, setTesto }: Props) {
  const { pm, pmScrive } = stato.agent!
  const { rifiutoPm } = stato
  const [inviata, setInviata] = useState('')
  const [attesa, setAttesa] = useState(false) // spedita, ma il server non l'ha ancora presa
  const occupato = pmScrive || attesa
  const aperta = stato.stato === 'in-corso'

  useEffect(() => {
    if (pmScrive) setAttesa(false)
  }, [pmScrive])
  // Una domanda senza risposta torna nel campo.
  useEffect(() => {
    if (!rifiutoPm) return
    setAttesa(false)
    setTesto((t) => t || inviata)
  }, [rifiutoPm, inviata, setTesto])

  function manda() {
    const domanda = testo.trim()
    if (!domanda || occupato || !aperta || stato.fase !== 'pronto') return
    setInviata(domanda)
    setTesto('')
    setAttesa(true)
    banco.chiediPm(domanda)
  }

  return (
    <>
      <Conversazione
        messaggi={pm}
        inviata={attesa ? inviata : null}
        inArrivo={pmScrive ? '' : null}
        attesa="Il PM sta scrivendo…"
      >
        <p className="text-tenue">
          Qui parli con chi ha scritto il ticket. Sa come deve funzionare il prodotto, ma non conosce
          il codice. Risponde solo a quello che chiedi.
        </p>
      </Conversazione>
      <div className="border-t border-linea p-3">
        {rifiutoPm && (
          <p role="alert" className="mb-2 rounded-sm bg-velo px-3 py-2">
            {rifiutoPm}
          </p>
        )}
        <textarea
          rows={3}
          aria-label="Scrivi al PM"
          placeholder="Scrivi al PM"
          className="campo resize-none"
          disabled={!aperta}
          value={testo}
          onChange={(e) => setTesto(e.target.value)}
          onKeyDown={(e) => {
            if (e.key !== 'Enter' || e.shiftKey || e.nativeEvent.isComposing) return
            e.preventDefault()
            manda()
          }}
        />
        <div className="mt-2 flex justify-end">
          <button
            type="button"
            className="bottone bottone-piccolo"
            disabled={!testo.trim() || occupato || !aperta}
            onClick={manda}
          >
            Invia
          </button>
        </div>
      </div>
    </>
  )
}
