import { tempo } from '../logica/risultati'
import type { Giudizio, Recap as Dati } from '../tipiInterview'

const GIUDIZI: Record<Giudizio, string> = {
  bene: 'Bene',
  migliorare: 'Da migliorare',
  manca: 'Manca',
  nv: 'Non valutabile',
}

/** Com'è andata una prova agent: numeri, criteri, cosa migliorare e una richiesta riscritta. */
export function Recap({ dati }: { dati: Dati }) {
  const { numeri: n, casi, criteri, migliorare, richiesta } = dati
  const scoperti = casi.filter((c) => !c.coperto)
  const numeri: [string, string][] = [
    ['Ticket chiusi', `${n.ticket.chiusi} su ${n.ticket.totali}`],
    ['Tempo', tempo(n.secondi)],
    ['Casi coperti dai tuoi test', `${n.casi.coperti} su ${n.casi.totali}`],
    ['Modifiche dell’agente', `${n.modifiche.accettate} accettate, ${n.modifiche.rifiutate} rifiutate`],
    ['Righe scritte', `${n.righe.tue} da te, ${n.righe.agente} dall’agente`],
    ['Messaggi', `${n.messaggi.pm} al PM, ${n.messaggi.agente} all’agente`],
  ]
  return (
    <>
      <dl className="mt-6 grid gap-x-8 gap-y-4 rounded-md border border-bordo px-5 py-4 sm:grid-cols-2 lg:grid-cols-3">
        {numeri.map(([nome, valore]) => (
          <div key={nome}>
            <dt className="text-[0.9375rem] text-tenue">{nome}</dt>
            <dd className="font-semibold tabular-nums">{valore}</dd>
          </div>
        ))}
      </dl>
      {scoperti.length > 0 && (
        <div className="mt-6 max-w-prose">
          <h3>Casi che i tuoi test non coprono</h3>
          <ul className="mt-1 list-disc pl-5 marker:text-bordo">
            {scoperti.map((c) => (
              <li key={`${c.ticket}-${c.caso}`}>
                Ticket {c.ticket}: {c.caso}
              </li>
            ))}
          </ul>
        </div>
      )}

      <h2 className="mt-10">I sei criteri</h2>
      <ul className="mt-3 divide-y divide-linea border-y border-linea">
        {criteri.map((c) => (
          <li key={c.criterio} className="grid gap-x-6 gap-y-1 py-4 sm:grid-cols-[13rem_1fr]">
            <div>
              <h3>{c.criterio}</h3>
              <p className={c.giudizio === 'bene' ? 'text-accento' : 'text-tenue'}>
                {GIUDIZI[c.giudizio]}
              </p>
            </div>
            <div className="max-w-prose">
              <p>{c.perche}</p>
              {c.prova && (
                <p className="mt-1 border-l-2 border-linea pl-3 break-words text-tenue">{c.prova}</p>
              )}
            </div>
          </li>
        ))}
      </ul>

      {migliorare.length > 0 && (
        <>
          <h2 className="mt-10">Cosa fare la prossima volta</h2>
          <ol className="mt-3 max-w-prose list-decimal space-y-2 pl-6 marker:text-tenue">
            {migliorare.map((m) => (
              <li key={m}>{m}</li>
            ))}
          </ol>
        </>
      )}

      {richiesta && (
        <>
          <h2 className="mt-10">Una tua richiesta, riscritta</h2>
          <div className="mt-3 grid max-w-prose gap-4">
            <div>
              <p className="text-tenue">Hai scritto</p>
              <p className="mt-1 rounded-sm bg-piano px-4 py-3 whitespace-pre-wrap">
                {richiesta.originale}
              </p>
            </div>
            <div>
              <p className="text-tenue">Meglio così</p>
              <p className="mt-1 rounded-sm bg-velo px-4 py-3 whitespace-pre-wrap">
                {richiesta.riscritta}
              </p>
            </div>
          </div>
        </>
      )}
    </>
  )
}
