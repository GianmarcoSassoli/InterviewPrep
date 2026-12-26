import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { TestoConCodice } from '../componenti/Codice'
import { Modifiche } from '../componenti/Modifiche'
import { leggiSoluzione } from '../db/interview'
import type { Confronto, Soluzione } from '../tipiInterview'

/** Dopo la consegna: i bug spiegati e le tue modifiche accanto a quelle di riferimento. */
export function Spiegazione() {
  const { id = '' } = useParams()
  const [soluzione, setSoluzione] = useState<Soluzione | null>(null)
  const [errore, setErrore] = useState('')
  useEffect(() => {
    leggiSoluzione(id).then(setSoluzione, (e: Error) => setErrore(e.message))
  }, [id])

  if (errore) {
    return (
      <>
        <title>Spiegazione, InterviewPrep</title>
        <h1>La spiegazione non è disponibile</h1>
        <p className="mt-3">{errore}</p>
        <Torna />
      </>
    )
  }
  if (!soluzione) return null

  return (
    <>
      <title>{`Spiegazione di ${soluzione.titolo}, InterviewPrep`}</title>
      <h1>{soluzione.titolo}: i {soluzione.bug.length} bug</h1>
      <Correzioni soluzione={soluzione} />
      <Torna />
    </>
  )
}

/** I bug spiegati, poi il tuo codice accanto a quello di riferimento. */
export function Correzioni({ soluzione }: { soluzione: Soluzione }) {
  const corretti = soluzione.confronti.filter((c) => c.riferimento !== null)
  const altri = soluzione.confronti.filter((c) => c.riferimento === null)
  // Una sfida chatbot ha un ticket solo, già nel README: i suoi bug stanno in un unico elenco.
  const gruppi =
    soluzione.ticket.length > 0
      ? soluzione.ticket.map((testo, i) => ({
          titolo: `Ticket ${i + 1}`,
          testo,
          bug: soluzione.bug.filter((b) => b.ticket === i + 1),
        }))
      : [{ titolo: '', testo: '', bug: soluzione.bug }]

  return (
    <>
      {gruppi.map((g) => {
        const Titolo = g.titolo ? 'h4' : 'h2'
        return (
        <section key={g.titolo} className="mt-8 max-w-prose">
          {g.titolo && (
            <>
              <h3 className="text-lg">{g.titolo}</h3>
              <p className="mt-1 mb-4 text-tenue">{g.testo}</p>
            </>
          )}
          <ol className="list-decimal space-y-6 pl-6 marker:font-semibold marker:text-tenue">
            {g.bug.map((b) => (
              <li key={b.titolo}>
                <Titolo className="text-lg font-bold">
                  <TestoConCodice testo={b.titolo} />
                </Titolo>
                <p className="font-mono text-[0.875rem] text-tenue">{b.file.split('/').at(-1)}</p>
                <p className="mt-1">
                  <TestoConCodice testo={b.spiegazione} />
                </p>
              </li>
            ))}
          </ol>
        </section>
        )
      })}

      <h2 className="mt-12">Le correzioni a confronto</h2>
      <p className="mt-1 max-w-prose text-tenue">
        Una correzione diversa da quella di riferimento va bene lo stesso, se i test passano.
      </p>
      {/* Due colonne di codice: su schermi larghi questa parte esce dalla colonna della pagina. */}
      <div className="mt-6 space-y-10 xl:-mx-24 2xl:-mx-48">
        {corretti.map((c) => (
          <File key={c.percorso} confronto={c} />
        ))}
      </div>

      {altri.length > 0 && (
        <>
          <h2 className="mt-12">Altre tue modifiche</h2>
          <div className="mt-4 space-y-8">
            {altri.map((c) => (
              <section key={c.percorso}>
                <h3 className="mb-2 font-mono text-[0.9375rem]">{c.percorso}</h3>
                <Modifiche prima={c.prima} dopo={c.tuo} />
              </section>
            ))}
          </div>
        </>
      )}
    </>
  )
}

/** `agent`: torna all'elenco delle sfide con l'agente. */
export function Torna({ agent = false }: { agent?: boolean }) {
  return (
    <p className="mt-10">
      <Link to={agent ? '/interview?modalita=agent' : '/interview'} className="collegamento">
        Torna a Interview
      </Link>
    </p>
  )
}

function File({ confronto: c }: { confronto: Confronto }) {
  return (
    <section>
      <h3 className="mb-2 font-mono text-[0.9375rem]">{c.percorso.split('/').at(-1)}</h3>
      <div className="grid gap-4 lg:grid-cols-2">
        <div className="min-w-0">
          <p className="mb-1 text-tenue">Tu</p>
          <Modifiche prima={c.prima} dopo={c.tuo} />
        </div>
        <div className="min-w-0">
          <p className="mb-1 text-tenue">Riferimento</p>
          <Modifiche prima={c.prima} dopo={c.riferimento!} />
        </div>
      </div>
    </section>
  )
}
