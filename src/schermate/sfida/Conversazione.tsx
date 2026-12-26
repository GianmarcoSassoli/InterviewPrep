import { useEffect, useRef } from 'react'
import type { MessaggioChat } from '../../tipiInterview'
import { Markdown } from './Markdown'

interface Props {
  messaggi: MessaggioChat[]
  /** La domanda appena spedita, che il server non ha ancora preso. */
  inviata: string | null
  /** La risposta che si sta scrivendo. Null: nessuna. */
  inArrivo: string | null
  passi?: string[]
  attesa: string // cosa mostrare finché non arriva testo
  children: React.ReactNode // al posto della conversazione, quando è vuota
}

/** I messaggi di una chat, sempre sull'ultimo. */
export function Conversazione({ messaggi, inviata, inArrivo, passi = [], attesa, children }: Props) {
  const fondo = useRef<HTMLDivElement>(null)
  useEffect(() => {
    fondo.current?.scrollIntoView({ block: 'end' })
  }, [messaggi, inArrivo, passi])
  const occupata = inviata !== null || inArrivo !== null

  return (
    <div tabIndex={0} className="min-h-0 flex-1 space-y-4 overflow-y-auto p-4" aria-live="polite">
      {messaggi.length === 0 && !occupata && children}
      {messaggi.map((m, i) => (
        <div key={i}>
          {m.ticket !== undefined && m.ticket !== messaggi[i - 1]?.ticket && (
            <p className="mb-3 text-sm text-tenue">Ticket {m.ticket}</p>
          )}
          {m.da === 'tu' ? (
            <Domanda testo={m.testo} />
          ) : (
            <Risposta testo={m.testo} passi={m.passi ?? []} />
          )}
        </div>
      ))}
      {inviata !== null && <Domanda testo={inviata} />}
      {occupata && (
        <div>
          <Risposta testo={inArrivo ?? ''} passi={passi} />
          {!inArrivo && <p className="text-tenue">{attesa}</p>}
        </div>
      )}
      <div ref={fondo} />
    </div>
  )
}

function Domanda({ testo }: { testo: string }) {
  return (
    <p className="ml-6 rounded-md bg-velo px-3 py-2 break-words whitespace-pre-wrap">{testo}</p>
  )
}

function Risposta({ testo, passi }: { testo: string; passi: string[] }) {
  return (
    <>
      {passi.length > 0 && (
        <ul className="mb-2 border-l-2 border-linea pl-3 text-sm text-tenue">
          {passi.map((p, i) => (
            <li key={i}>{p}</li>
          ))}
        </ul>
      )}
      {testo && <Markdown testo={testo} />}
    </>
  )
}
