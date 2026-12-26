import { useState } from 'react'
import { Modifiche } from '../../componenti/Modifiche'
import type { Proposta } from '../../tipiInterview'
import type { Banco } from './banco'

const ATTORNO = 6 // righe di contesto: qui devi capire, non solo confrontare

/** Una modifica dell'agente, prima e dopo: la accetti o la rifiuti. */
export function Decisione({ banco, proposta }: { banco: Banco; proposta: Proposta }) {
  const [motivo, setMotivo] = useState('')
  const [decisa, setDecisa] = useState(false)
  const nome = proposta.percorso.split('/').at(-1)

  function decidi(accetta: boolean) {
    setDecisa(true)
    void banco.decidi(proposta.id, accetta, motivo)
  }

  return (
    <div className="flex min-h-0 flex-1 flex-col">
      <div className="border-b border-linea px-4 py-2">
        <h2 className="text-[0.9375rem]">
          {proposta.prima === null ? `L'agente vuole creare ${nome}` : `L'agente vuole cambiare ${nome}`}
        </h2>
        <p className="font-mono text-xs text-tenue">{proposta.percorso}</p>
      </div>
      <div tabIndex={0} className="min-h-0 flex-1 overflow-y-auto p-4">
        <Modifiche prima={proposta.prima ?? ''} dopo={proposta.dopo} attorno={ATTORNO} />
      </div>
      <div className="flex flex-wrap items-center gap-2 border-t border-linea px-4 py-3">
        <button
          type="button"
          className="bottone bottone-pieno bottone-piccolo"
          disabled={decisa}
          onClick={() => decidi(true)}
        >
          Accetta
        </button>
        <button
          type="button"
          className="bottone bottone-piccolo"
          disabled={decisa}
          onClick={() => decidi(false)}
        >
          Rifiuta
        </button>
        <input
          className="campo min-h-[2.125rem] min-w-48 flex-1 py-1"
          aria-label="Perché la rifiuti (facoltativo)"
          placeholder="Perché la rifiuti (facoltativo)"
          disabled={decisa}
          value={motivo}
          onChange={(e) => setMotivo(e.target.value)}
        />
      </div>
    </div>
  )
}
