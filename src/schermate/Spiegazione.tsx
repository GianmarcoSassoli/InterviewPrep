import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { TestoConCodice } from '../componenti/Codice'
import { leggiSoluzione } from '../db/interview'
import { differenze, punti, type Riga } from '../logica/differenze'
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

  const corretti = soluzione.confronti.filter((c) => c.riferimento !== null)
  const altri = soluzione.confronti.filter((c) => c.riferimento === null)

  return (
    <>
      <title>{`Spiegazione di ${soluzione.titolo}, InterviewPrep`}</title>
      <h1>{soluzione.titolo}: i {soluzione.bug.length} bug</h1>
      <ol className="mt-8 max-w-prose list-decimal space-y-6 pl-6 marker:font-semibold marker:text-tenue">
        {soluzione.bug.map((b) => (
          <li key={b.titolo}>
            <h2 className="text-lg">
              <TestoConCodice testo={b.titolo} />
            </h2>
            <p className="font-mono text-[0.875rem] text-tenue">{b.file.split('/').at(-1)}</p>
            <p className="mt-1">
              <TestoConCodice testo={b.spiegazione} />
            </p>
          </li>
        ))}
      </ol>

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
      <Torna />
    </>
  )
}

function Torna() {
  return (
    <p className="mt-10">
      <Link to="/interview" className="collegamento">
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

const SEGNO = { uguale: ' ', tolta: '-', aggiunta: '+' }

function Modifiche({ prima, dopo }: { prima: string; dopo: string }) {
  const gruppi = punti(differenze(prima, dopo))
  if (gruppi.length === 0) {
    return <p className="rounded-sm bg-piano px-4 py-3">Nessuna modifica in questo file.</p>
  }
  return (
    <div className="rounded-sm bg-piano py-2 font-mono text-[0.8125rem] leading-relaxed">
      {gruppi.map((righe, g) => {
        const margine = rientro(righe)
        return (
          <pre
            key={g}
            className={`break-words whitespace-pre-wrap ${g > 0 ? 'mt-2 border-t border-linea pt-2' : ''}`}
          >
            {righe.map((r, i) => (
              // Le righe lunghe vanno a capo rientrate, così il cambiamento si vede sempre.
              <div
                key={i}
                className={`pr-4 pl-12 -indent-8 ${
                  r.tipo === 'aggiunta' ? 'bg-velo font-semibold' : ''
                }`}
              >
                {SEGNO[r.tipo]}{' '}
                {r.tipo === 'tolta' ? (
                  <del className="text-tenue decoration-bordo">{r.testo.slice(margine)}</del>
                ) : (
                  r.testo.slice(margine)
                )}
              </div>
            ))}
          </pre>
        )
      })}
    </div>
  )
}

/** Gli spazi iniziali comuni a tutte le righe: toglierli lascia più posto al codice. */
function rientro(righe: Riga[]) {
  const piene = righe.filter((r) => r.testo.trim())
  return Math.min(...piene.map((r) => r.testo.length - r.testo.trimStart().length))
}
