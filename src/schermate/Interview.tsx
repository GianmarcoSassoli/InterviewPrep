import { useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router'
import { DIFFICOLTA } from '../data/etichette'
import { chiama, leggiRisultati, leggiSfide } from '../db/interview'
import { dataBreve, giornoDi } from '../logica/date'
import { tempo } from '../logica/risultati'
import type { Difficolta } from '../tipi'
import type { Modalita, Risultato, SchedaSfida } from '../tipiInterview'

const LIVELLI: ['' | Difficolta, string][] = [
  ['', 'Tutte'],
  ...(Object.entries(DIFFICOLTA) as [Difficolta, string][]),
]

const MODALITA: [Modalita, string, string][] = [
  [
    'chatbot',
    'Interview Chatbot',
    "Un'applicazione che non conosci, un ticket e un assistente AI che ti aiuta a ragionare ma non risolve al posto tuo. I test ci sono già: falliscono finché non trovi i bug.",
  ],
  [
    'agent',
    'Interview Agent',
    'Solo backend, con tutti i test verdi e ticket vaghi, uno alla volta. Chiedi al PM, scrivi un test che fallisce, poi correggi a mano o con un agente. Alla fine un Interviewer valuta come hai lavorato.',
  ],
]

export function Interview() {
  const [sfide, setSfide] = useState<SchedaSfida[] | null>(null)
  const [risultati, setRisultati] = useState<Risultato[]>([])
  const [errore, setErrore] = useState('')

  // Il filtro sta nell'indirizzo: tornando indietro da una sfida lo ritrovi.
  const [parametri, setParametri] = useSearchParams()
  const livello = parametri.get('livello') ?? ''
  const modalita: Modalita = parametri.get('modalita') === 'agent' ? 'agent' : 'chatbot'
  const sue = sfide?.filter((s) => s.modalita === modalita)
  const visibili = sue?.filter((s) => !livello || s.livello === livello)
  function filtra(m: Modalita, l: string) {
    const nuovi = { ...(m === 'agent' && { modalita: m }), ...(l && { livello: l }) }
    setParametri(nuovi, { replace: true })
  }

  useEffect(() => {
    Promise.all([leggiSfide(), leggiRisultati()]).then(
      ([s, r]) => {
        setSfide(s)
        setRisultati(r)
      },
      (e: Error) => setErrore(e.message),
    )
  }, [])

  const consegne = risultati.filter((r) => !r.ticket).toReversed()
  const prove = risultati.filter((r) => r.ticket).toReversed()
  const titolo = (id: string) => sfide?.find((s) => s.id === id)?.titolo ?? id

  return (
    <>
      <title>Interview, InterviewPrep</title>
      <h1>Interview</h1>
      <div role="group" aria-label="Modalità" className="mt-6 flex flex-wrap gap-x-6 border-b border-linea">
        {MODALITA.map(([valore, nome]) => (
          <button
            key={valore}
            type="button"
            aria-pressed={valore === modalita}
            onClick={() => filtra(valore, livello)}
            className={`-mb-px border-b-2 pb-2 text-lg ${
              valore === modalita
                ? 'border-accento font-semibold'
                : 'border-transparent text-tenue hover:text-inchiostro'
            }`}
          >
            {nome}
          </button>
        ))}
      </div>
      <p className="mt-4 max-w-prose">{MODALITA.find(([m]) => m === modalita)![2]}</p>

      {errore && (
        <p role="alert" className="mt-6 font-semibold">
          {errore}
        </p>
      )}

      {sue && visibili && (
        <>
          <fieldset className="mt-8 flex flex-wrap gap-3">
            <legend className="sr-only">Livello</legend>
            {LIVELLI.map(([valore, nome]) => (
              <button
                key={nome}
                type="button"
                className={`bottone ${valore === livello ? 'bottone-pieno' : ''}`}
                aria-pressed={valore === livello}
                onClick={() => filtra(modalita, valore)}
              >
                {nome} ({sue.filter((s) => !valore || s.livello === valore).length})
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

      {modalita === 'agent' && prove.length > 0 && <Prove prove={prove} titolo={titolo} />}
      {modalita === 'chatbot' && consegne.length > 0 && (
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
              {consegne.map((r) => (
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

interface PropsProve {
  prove: Risultato[]
  titolo: (id: string) => string
}

/** Le prove agent finite, con il loro recap. */
function Prove({ prove, titolo }: PropsProve) {
  return (
    <section className="mt-12">
      <h2>Prove finite</h2>
      <table className="mt-3 w-full max-w-[40rem] text-left">
        <thead className="text-tenue">
          <tr className="border-b border-linea">
            <th className="py-2 pr-4 font-normal">Sfida</th>
            <th className="py-2 pr-4 font-normal">Data</th>
            <th className="py-2 pr-4 font-normal">Tempo</th>
            <th className="py-2 pr-4 font-normal">Ticket chiusi</th>
            <th className="py-2 font-normal">Recap</th>
          </tr>
        </thead>
        <tbody>
          {prove.map((r) => (
            <tr key={r.id} className="border-b border-linea">
              <td className="py-2 pr-4 font-semibold">{titolo(r.sfida)}</td>
              <td className="py-2 pr-4">{dataBreve(giornoDi(new Date(r.consegnataIl)))}</td>
              <td className="py-2 pr-4 tabular-nums">{tempo(r.secondi)}</td>
              <td className="py-2 pr-4 tabular-nums">
                {r.ticket!.chiusi} su {r.ticket!.totali}
              </td>
              <td className="py-2">
                {r.recap ? (
                  <Link to={`/interview/recap/${r.id}`} className="collegamento">
                    Leggi
                  </Link>
                ) : (
                  <span className="text-tenue">Non ancora scritto</span>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}

const chiusi = ({ chiusi: n, totali }: { chiusi: number; totali: number }) =>
  `${n} ticket ${n === 1 ? 'chiuso' : 'chiusi'} su ${totali}`

const situazione = ({ stato, secondi, ticket }: SchedaSfida) => {
  if (ticket && stato === 'in-corso') return `In corso da ${tempo(secondi)}, ${chiusi(ticket)}`
  if (ticket && stato === 'finita') return `Finita in ${tempo(secondi)}, ${chiusi(ticket)}`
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
            Il progetto torna all'inizio: codice, chat e tempo di questa prova si cancellano. Le
            prove già finite restano nell'elenco.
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
          {(stato === 'risolta' || stato === 'arresa' || stato === 'finita') && (
            <>
              <Link
                to={`${banco}/${stato === 'finita' ? 'fine' : 'soluzione'}`}
                className="bottone bottone-pieno"
              >
                {stato === 'finita' ? 'Domande e recap' : 'Vedi la spiegazione'}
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
