import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { chiama } from '../../db/interview'
import type { Controllo, EsitoTicket } from '../../tipiInterview'
import type { Banco } from './banco'
import { inParole } from './PannelloTest'

interface Props {
  banco: Banco
  numero: number
  chiudi: () => void
  /** Il ticket è chiuso: mostra il prossimo. */
  avanti: () => void
}

/** La spiegazione a parole, poi i quattro controlli. */
export function ConsegnaTicket({ banco, numero, chiudi, avanti }: Props) {
  const finestra = useRef<HTMLDialogElement>(null)
  const [spiegazione, setSpiegazione] = useState('')
  const [inCorso, setInCorso] = useState(false)
  const [esito, setEsito] = useState<EsitoTicket | null>(null)
  const [problema, setProblema] = useState('')
  useEffect(() => finestra.current?.showModal(), [])
  // Se avevi già provato a consegnare questo ticket, ritrovi ciò che avevi scritto.
  useEffect(() => {
    chiama<string>('GET', `sfide/${banco.id}/spiegazione`).then(
      (prima) => setSpiegazione((s) => s || prima),
      () => {},
    )
  }, [banco])

  async function consegna() {
    setInCorso(true)
    setProblema('')
    try {
      await banco.documenti.salvaTutto()
      setEsito(await chiama<EsitoTicket>('POST', `sfide/${banco.id}/ticket`, { spiegazione }))
    } catch (errore) {
      setProblema((errore as Error).message)
    }
    setInCorso(false)
  }

  const chiudiFinestra = () => finestra.current?.close()

  return (
    <dialog
      ref={finestra}
      onClose={chiudi}
      onCancel={(e) => {
        if (inCorso) e.preventDefault()
      }}
      aria-labelledby="titolo-consegna"
      className="finestra"
    >
      {esito ? (
        <>
          <h2 id="titolo-consegna">
            {esito.chiuso ? `Ticket ${numero} chiuso` : `Il ticket ${numero} non è ancora chiuso`}
          </h2>
          <ul className="mt-4 space-y-3">
            {esito.controlli.map(({ nome, esito: c }) => (
              <Riga
                key={nome}
                nome={nome}
                controllo={c}
                apri={(classe, prova) => {
                  chiudiFinestra()
                  banco.apriProva(classe, prova)
                }}
              />
            ))}
          </ul>
          {esito.errore && (
            <pre className="mt-3 max-h-60 overflow-auto rounded-sm bg-piano p-3 font-mono text-[0.8125rem]">
              {esito.errore}
            </pre>
          )}
          <div className="mt-6 flex gap-3">
            {esito.finita ? (
              <Link to={`/interview/${banco.id}/fine`} className="bottone bottone-pieno">
                Vai alle domande finali
              </Link>
            ) : (
              <button
                type="button"
                className="bottone bottone-pieno"
                onClick={() => {
                  chiudiFinestra()
                  if (esito.chiuso) avanti()
                }}
              >
                {esito.chiuso ? 'Vai al prossimo ticket' : 'Continua a lavorare'}
              </button>
            )}
          </div>
        </>
      ) : (
        <form
          onSubmit={(e) => {
            e.preventDefault()
            void consegna()
          }}
        >
          <h2 id="titolo-consegna">Consegna il ticket {numero}</h2>
          <label htmlFor="spiegazione" className="mt-2 block">
            In due o tre frasi: qual era la causa, cosa hai corretto e cosa ha fatto l'AI. La valuta
            l'Interviewer alla fine, non blocca la consegna.
          </label>
          <textarea
            id="spiegazione"
            rows={5}
            className="campo mt-3 resize-none"
            disabled={inCorso}
            value={spiegazione}
            onChange={(e) => setSpiegazione(e.target.value)}
          />
          {problema && (
            <p role="alert" className="mt-3 font-semibold">
              {problema}
            </p>
          )}
          <div className="mt-6 flex items-center gap-3">
            <button type="submit" className="bottone bottone-pieno" disabled={inCorso}>
              {inCorso ? 'Controllo…' : 'Consegna'}
            </button>
            {inCorso ? (
              <p role="status" className="text-tenue">
                Lancio i test tre volte: può volerci un minuto.
              </p>
            ) : (
              <button type="button" className="bottone" onClick={chiudiFinestra}>
                Continua a lavorare
              </button>
            )}
          </div>
        </form>
      )}
    </dialog>
  )
}

interface PropsRiga {
  nome: string
  controllo: Controllo
  apri: (classe: string, nome: string) => void
}

function Riga({ nome, controllo: { passato, testo, prove }, apri }: PropsRiga) {
  const [segno, aVoce] =
    passato === null ? ['–', 'da fare'] : passato ? ['✓', 'passato'] : ['✗', 'non passato']
  return (
    <li className="grid grid-cols-[1.25rem_1fr] gap-x-2">
      <span aria-hidden className={passato ? 'font-bold text-accento' : 'font-bold'}>
        {segno}
      </span>
      <div>
        <p className="font-semibold">
          {nome}
          <span className="sr-only">, {aVoce}</span>
        </p>
        <p className={passato ? 'text-tenue' : ''}>{testo}</p>
        {prove.length > 0 && (
          <ul className="mt-1 max-h-40 space-y-1 overflow-y-auto">
            {prove.map((p) => (
              <li key={`${p.classe}.${p.nome}`}>
                <button
                  type="button"
                  className="collegamento text-left"
                  onClick={() => apri(p.classe, p.nome)}
                >
                  {inParole(p.nome)}
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>
    </li>
  )
}
