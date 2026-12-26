import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { Recap } from '../componenti/Recap'
import { chiama, leggiFinale, leggiSoluzione } from '../db/interview'
import type { Soluzione, VistaFinale } from '../tipiInterview'
import { Correzioni, Torna } from './Spiegazione'

const OGNI = 1500 // ms tra un controllo e l'altro, mentre l'Interviewer scrive

/** Dopo l'ultimo ticket: le domande dell'Interviewer, il recap, poi spiegazioni e correzioni. */
export function Finale() {
  const { id = '' } = useParams()
  const [finale, setFinale] = useState<VistaFinale | null>(null)
  const [errore, setErrore] = useState('')

  const aggiorna = useCallback(
    () =>
      leggiFinale(id).then(
        (f) => {
          setFinale(f)
          setErrore('')
        },
        (e: Error) => setErrore(e.message),
      ),
    [id],
  )
  const inCorso = finale === null || finale.inCorso
  useEffect(() => {
    void aggiorna()
    if (!inCorso) return
    const battito = setInterval(() => void aggiorna(), OGNI)
    return () => clearInterval(battito)
  }, [aggiorna, inCorso])

  if (!finale) {
    return (
      errore && (
        <>
          <title>Recap, InterviewPrep</title>
          <h1>Il recap non è disponibile</h1>
          <p className="mt-3">{errore}</p>
          <Torna agent />
        </>
      )
    )
  }

  async function manda(azione: 'risposte' | 'riprova', dati?: unknown) {
    try {
      await chiama('POST', `sfide/${id}/${azione}`, dati)
      await aggiorna()
    } catch (e) {
      setErrore((e as Error).message)
    }
  }

  const { fase, domande, problema } = finale
  const titolo = fase === 'domande' ? 'ultime domande' : 'il recap'
  return (
    <>
      <title>{`Fine di ${finale.titolo}, InterviewPrep`}</title>
      <h1>
        {finale.titolo}: {titolo}
      </h1>
      {errore && (
        <p role="alert" className="mt-4 font-semibold">
          {errore}
        </p>
      )}

      {problema && (
        <div role="alert" className="mt-6 max-w-prose rounded-md border border-bordo px-5 py-4">
          <p className="font-semibold">L'Interviewer non ha risposto.</p>
          <p className="mt-1">{problema}</p>
          <p className="mt-1 text-tenue">Il risultato della prova è già salvato.</p>
          <div className="mt-3 flex flex-wrap gap-3">
            <button
              type="button"
              className="bottone bottone-pieno"
              onClick={() => void manda('riprova')}
            >
              Riprova
            </button>
            {fase === 'domande' && (
              <button
                type="button"
                className="bottone"
                onClick={() => void manda('risposte', { risposte: [] })}
              >
                Vai avanti senza domande
              </button>
            )}
          </div>
        </div>
      )}

      {fase === 'domande' && !problema && (
        <>
          {domande ? (
            <Domande
              domande={domande.map((d) => d.domanda)}
              manda={(risposte) => manda('risposte', { risposte })}
            />
          ) : (
            <Attesa>L'Interviewer legge quello che hai fatto e prepara le domande…</Attesa>
          )}
        </>
      )}
      {fase === 'recap' && !problema && (
        <Attesa>
          L'app lancia i tuoi test su più versioni del codice, poi l'Interviewer scrive il recap. Può
          volerci qualche minuto: puoi anche tornare dopo.
        </Attesa>
      )}
      {finale.recap && <Recap dati={finale.recap} />}

      {finale.recap && domande && domande.length > 0 && (
        <details className="mt-10 max-w-prose">
          <summary className="cursor-pointer font-bold">Le domande e le tue risposte</summary>
          <dl className="mt-3 space-y-4">
            {domande.map((d) => (
              <div key={d.domanda}>
                <dt className="font-semibold">{d.domanda}</dt>
                <dd className="mt-1 whitespace-pre-wrap">{d.risposta || 'Nessuna risposta.'}</dd>
              </div>
            ))}
          </dl>
        </details>
      )}

      {fase !== 'domande' && <Spiegazioni id={id} aperte={fase === 'pronto'} />}
      <Torna agent />
    </>
  )
}

function Attesa({ children }: { children: React.ReactNode }) {
  return (
    <p role="status" className="mt-4 max-w-prose text-tenue">
      {children}
    </p>
  )
}

interface PropsDomande {
  domande: string[]
  manda: (risposte: string[]) => Promise<void>
}

function Domande({ domande, manda }: PropsDomande) {
  const [risposte, setRisposte] = useState(() => domande.map(() => ''))
  const [inviate, setInviate] = useState(false)
  return (
    <form
      className="mt-3 max-w-prose"
      onSubmit={(e) => {
        e.preventDefault()
        setInviate(true)
        void manda(risposte).finally(() => setInviate(false))
      }}
    >
      <p>
        Rispondi a parole tue, come se spiegassi a chi ti intervista. Le spiegazioni dei bug arrivano
        dopo.
      </p>
      {domande.map((domanda, i) => (
        <div key={domanda} className="mt-6">
          <label htmlFor={`risposta-${i}`} className="block font-semibold">
            {i + 1}. {domanda}
          </label>
          <textarea
            id={`risposta-${i}`}
            rows={4}
            className="campo mt-2"
            disabled={inviate}
            value={risposte[i]}
            onChange={(e) => setRisposte(risposte.with(i, e.target.value))}
          />
        </div>
      ))}
      <button type="submit" className="bottone bottone-pieno mt-6" disabled={inviate}>
        Vai al recap
      </button>
    </form>
  )
}

/** Le spiegazioni dei bug. Prima del recap si aprono solo se lo chiedi. */
function Spiegazioni({ id, aperte }: { id: string; aperte: boolean }) {
  const [soluzione, setSoluzione] = useState<Soluzione | null>(null)
  const [chieste, setChieste] = useState(false)
  const mostra = aperte || chieste
  useEffect(() => {
    if (mostra) leggiSoluzione(id).then(setSoluzione, () => {})
  }, [id, mostra])

  if (!mostra) {
    return (
      <button type="button" className="bottone mt-8" onClick={() => setChieste(true)}>
        Vedi intanto le spiegazioni
      </button>
    )
  }
  if (!soluzione) return null
  return (
    <section className="mt-14 border-t border-linea pt-10">
      <h2>Le spiegazioni</h2>
      <Correzioni soluzione={soluzione} />
      <p className="mt-10">
        <Link to={`/interview/${id}`} className="collegamento">
          Apri il codice
        </Link>
      </p>
    </section>
  )
}
