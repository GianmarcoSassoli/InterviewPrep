import { useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router'
import { DIFFICOLTA } from '../data/etichette'
import { chiama, leggiRisultati, leggiSfide } from '../db/interview'
import { dataBreve, giornoDi } from '../logica/date'
import { tempo } from '../logica/risultati'
import type { Difficolta } from '../tipi'
import type { Risultato, SchedaSfida } from '../tipiInterview'

const LIVELLI: ['' | Difficolta, string][] = [
  ['', 'Tutte'],
  ...(Object.entries(DIFFICOLTA) as [Difficolta, string][]),
]

export function Interview() {
  const [sfide, setSfide] = useState<SchedaSfida[] | null>(null)
  const [risultati, setRisultati] = useState<Risultato[]>([])
  const [errore, setErrore] = useState('')

  // Il filtro sta nell'indirizzo: tornando indietro da una sfida lo ritrovi.
  const [parametri, setParametri] = useSearchParams()
  const livello = parametri.get('livello') ?? ''
  const visibili = sfide?.filter((s) => !livello || s.livello === livello)

  useEffect(() => {
    Promise.all([leggiSfide(), leggiRisultati()]).then(
      ([s, r]) => {
        setSfide(s)
        setRisultati(r)
      },
      (e: Error) => setErrore(e.message),
    )
  }, [])

  const titolo = (id: string) => sfide?.find((s) => s.id === id)?.titolo ?? id

  return (
    <>
      <title>Interview, InterviewPrep</title>
      <h1>Interview</h1>
      <p className="mt-3 max-w-prose">
        Un'applicazione che non conosci, un ticket e un assistente AI che ti aiuta a ragionare ma non
        risolve al posto tuo.
      </p>

      {errore && (
        <p role="alert" className="mt-6 font-semibold">
          {errore}
        </p>
      )}

      {sfide && visibili && (
        <>
          <fieldset className="mt-8 flex flex-wrap gap-3">
            <legend className="sr-only">Livello</legend>
            {LIVELLI.map(([valore, nome]) => (
              <button
                key={nome}
                type="button"
                className={`bottone ${valore === livello ? 'bottone-pieno' : ''}`}
                aria-pressed={valore === livello}
                onClick={() => setParametri(valore ? { livello: valore } : {}, { replace: true })}
              >
                {nome} ({sfide.filter((s) => !valore || s.livello === valore).length})
              </button>
            ))}
          </fieldset>
          <ul className="mt-6 divide-y divide-linea rounded-md border border-bordo">
            {visibili.map((s) => (
              <li key={s.id} className="px-4 py-5 sm:px-5">
                <Scheda sfida={s} suErrore={setErrore} />
              </li>
            ))}
          </ul>
        </>
      )}

      {risultati.length > 0 && (
        <section className="mt-12">
          <h2>Consegne riuscite</h2>
          <table className="mt-3 w-full max-w-[40rem] text-left">
            <thead className="text-tenue">
              <tr className="border-b border-linea">
                <th className="py-2 pr-4 font-normal">Sfida</th>
                <th className="py-2 pr-4 font-normal">Data</th>
                <th className="py-2 pr-4 font-normal">Tempo</th>
                <th className="py-2 font-normal">Domande all'AI</th>
              </tr>
            </thead>
            <tbody>
              {risultati.toReversed().map((r) => (
                <tr key={r.id} className="border-b border-linea">
                  <td className="py-2 pr-4 font-semibold">{titolo(r.sfida)}</td>
                  <td className="py-2 pr-4">{dataBreve(giornoDi(new Date(r.consegnataIl)))}</td>
                  <td className="py-2 pr-4 tabular-nums">{tempo(r.secondi)}</td>
                  <td className="py-2 tabular-nums">{r.messaggi}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </>
  )
}

const situazione = ({ stato, secondi }: SchedaSfida) => {
  if (stato === 'in-corso') return `In corso da ${tempo(secondi)}`
  if (stato === 'risolta') return `Risolta in ${tempo(secondi)}`
  if (stato === 'arresa') return `Lasciata dopo ${tempo(secondi)}`
  return ''
}

function Scheda({ sfida, suErrore }: { sfida: SchedaSfida; suErrore: (e: string) => void }) {
  const naviga = useNavigate()
  const [daConfermare, setDaConfermare] = useState(false)
  const [occupata, setOccupata] = useState(false)
  const { id, stato } = sfida
  const banco = `/interview/${id}`

  async function fai(azione: 'inizia' | 'ricomincia') {
    setOccupata(true)
    try {
      await chiama('POST', `sfide/${id}/${azione}`)
      void naviga(banco)
    } catch (e) {
      suErrore((e as Error).message)
      setOccupata(false)
    }
  }

  return (
    <>
      <div className="flex flex-wrap items-baseline justify-between gap-x-6">
        <div className="flex items-baseline gap-x-3">
          <h2>{sfida.titolo}</h2>
          <span className="text-tenue">{DIFFICOLTA[sfida.livello]}</span>
        </div>
        <p className="text-tenue">{sfida.tecnologie.join(', ')}</p>
      </div>
      <p className="mt-1 max-w-prose">{sfida.descrizione}</p>
      {stato !== 'nuova' && <p className="mt-2 font-semibold text-accento">{situazione(sfida)}</p>}

      {daConfermare ? (
        <div className="mt-4 max-w-prose rounded-sm border border-bordo p-4">
          <p>
            Il progetto torna all'inizio: codice, chat e tempo di questa prova si cancellano.
          </p>
          <div className="mt-3 flex flex-wrap gap-3">
            <button
              type="button"
              className="bottone bottone-pieno"
              disabled={occupata}
              onClick={() => void fai('ricomincia')}
            >
              Ricomincia
            </button>
            <button type="button" className="bottone" onClick={() => setDaConfermare(false)}>
              Lascia tutto com'è
            </button>
          </div>
        </div>
      ) : (
        <div className="mt-4 flex flex-wrap items-center gap-3">
          {stato === 'nuova' && (
            <button
              type="button"
              className="bottone bottone-pieno"
              disabled={occupata}
              onClick={() => void fai('inizia')}
            >
              Inizia
            </button>
          )}
          {stato === 'in-corso' && (
            <>
              <Link to={banco} className="bottone bottone-pieno">
                Continua
              </Link>
              <button type="button" className="bottone" onClick={() => setDaConfermare(true)}>
                Ricomincia
              </button>
            </>
          )}
          {(stato === 'risolta' || stato === 'arresa') && (
            <>
              <Link to={`${banco}/soluzione`} className="bottone bottone-pieno">
                Vedi la spiegazione
              </Link>
              <Link to={banco} className="bottone">
                Apri il codice
              </Link>
              <button type="button" className="bottone" onClick={() => setDaConfermare(true)}>
                Ricomincia
              </button>
            </>
          )}
        </div>
      )}
    </>
  )
}
