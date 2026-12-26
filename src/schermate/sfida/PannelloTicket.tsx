import type { Ticket, VistaAgent } from '../../tipiInterview'

const STATO: Record<Ticket['stato'], string> = {
  aperto: 'aperto',
  chiuso: 'chiuso',
  saltato: 'saltato',
}

/** Il ticket aperto e, sotto, quelli già passati. */
export function PannelloTicket({ agent }: { agent: VistaAgent }) {
  const aperto = agent.ticket.find((t) => t.stato === 'aperto')
  const passati = agent.ticket.filter((t) => t.stato !== 'aperto').toReversed()
  return (
    <div tabIndex={0} className="min-h-0 flex-1 overflow-y-auto px-4 pt-4 pb-10">
      {aperto ? (
        <>
          <h2>
            Ticket {aperto.numero} di {agent.totali}
          </h2>
          <Testo>{aperto.testo}</Testo>
          <p className="mt-6 text-tenue">
            Se qualcosa non è chiaro chiedi al PM, che ha scritto il ticket. Poi scrivi un test che
            fallisce, correggi il codice e premi Consegna ticket.
          </p>
        </>
      ) : (
        <h2>Non ci sono altri ticket</h2>
      )}
      {passati.map((t) => (
        <section key={t.numero} className="mt-8 border-t border-linea pt-4 text-tenue">
          <h3>
            Ticket {t.numero}, {STATO[t.stato]}
          </h3>
          <Testo>{t.testo}</Testo>
        </section>
      ))}
    </div>
  )
}

function Testo({ children }: { children: string }) {
  return <p className="mt-2 whitespace-pre-wrap">{children}</p>
}
