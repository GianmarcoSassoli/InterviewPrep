import { useEffect, useState, useSyncExternalStore } from 'react'
import { Link, useParams } from 'react-router'
import { chiama } from '../db/interview'
import type { EsitoConsegna, Modo } from '../tipiInterview'
import { Albero } from './sfida/Albero'
import { Arrenditi } from './sfida/Arrenditi'
import { Assistente } from './sfida/Assistente'
import { Banco } from './sfida/banco'
import { Centro } from './sfida/Centro'
import { Consegna } from './sfida/Consegna'
import { ConsegnaTicket } from './sfida/ConsegnaTicket'
import { Cronometro } from './sfida/Cronometro'
import { Divisore, useMisure } from './sfida/Divisore'
import { Linguetta } from './sfida/Linguetta'
import { Markdown } from './sfida/Markdown'
import { PannelloTest } from './sfida/PannelloTest'
import { PannelloTicket } from './sfida/PannelloTicket'
import { Pm } from './sfida/Pm'
import { SaltaTicket } from './sfida/SaltaTicket'
import { Terminali } from './sfida/Terminali'

type Scheda = 'readme' | 'ticket' | 'pm' | 'ai'

const SCHEDE: [Scheda, string][] = [
  ['readme', 'README'],
  ['ai', 'Assistente'],
]
const SCHEDE_AGENT: [Scheda, string][] = [
  ['readme', 'README'],
  ['ticket', 'Ticket'],
  ['pm', 'PM'],
  ['ai', 'Agente'],
]

/** Il banco di lavoro di una sfida, a tutto schermo. */
export function Sfida() {
  const { id = '' } = useParams()
  return <Lavoro key={id} id={id} />
}

function Lavoro({ id }: { id: string }) {
  const [banco] = useState(() => new Banco(id))
  const stato = useSyncExternalStore(banco.ascolta, banco.istantanea)
  const [destra, setDestra] = useState<Scheda | null>(null)
  const [testoAi, setTestoAi] = useState('')
  const [testoPm, setTestoPm] = useState('')
  const [modo, setModo] = useState<Modo>('ask')
  const [consegna, setConsegna] = useState<EsitoConsegna | 'in corso' | { problema: string } | null>(
    null,
  )
  const [arrende, setArrende] = useState(false)
  const [sulTicket, setSulTicket] = useState<{ azione: 'consegna' | 'salta'; numero: number } | null>(
    null,
  )
  const misure = useMisure()

  useEffect(() => {
    const avvio = setTimeout(() => banco.collega())
    window.addEventListener('pagehide', banco.documenti.salvaUscendo)
    return () => {
      clearTimeout(avvio)
      window.removeEventListener('pagehide', banco.documenti.salvaUscendo)
      banco.documenti.salvaUscendo()
      banco.scollega()
    }
  }, [banco])

  if (stato.fase === 'assente') {
    return (
      <main className="mx-auto max-w-[60rem] px-4 pt-16 sm:px-8">
        <title>Interview, InterviewPrep</title>
        <h1>Questa sfida non è iniziata</h1>
        <p className="mt-3">
          <Link to="/interview" className="collegamento">
            Vai a Interview
          </Link>
        </p>
      </main>
    )
  }
  if (!stato.titolo) return null // si sta collegando: dura un attimo

  async function consegnaOra() {
    setConsegna('in corso')
    try {
      await banco.documenti.salvaTutto()
      setConsegna(await chiama<EsitoConsegna>('POST', `sfide/${id}/consegna`))
    } catch (errore) {
      setConsegna({ problema: (errore as Error).message })
    }
  }

  const aperta = stato.stato === 'in-corso'
  const consegnando = consegna === 'in corso'
  const { agent } = stato
  const schede = agent ? SCHEDE_AGENT : SCHEDE
  const scheda = destra ?? (agent ? 'ticket' : 'readme')
  const numero = agent?.ticket.length ?? 0
  // Finché l'agente lavora il codice può cambiare: il ticket si consegna dopo.
  const agenteAlLavoro = agent !== null && stato.inArrivo !== null

  return (
    <div className="banco flex h-dvh min-w-[60rem] flex-col text-[0.9375rem]">
      <title>{`${stato.titolo}, InterviewPrep`}</title>
      <header className="grid grid-cols-[1fr_auto_1fr] items-center gap-6 border-b border-linea px-4 py-2">
        <div className="flex items-baseline gap-4">
          <Link to={agent ? '/interview?modalita=agent' : '/interview'} className="collegamento">
            Interview
          </Link>
          <h1 className="text-base">{stato.titolo}</h1>
        </div>
        <Cronometro tempo={stato.tempo} />
        <div className="flex justify-end gap-2">
          {aperta ? (
            <>
              {agent ? (
                <button
                  type="button"
                  className="bottone bottone-piccolo"
                  disabled={agenteAlLavoro}
                  onClick={() => setSulTicket({ azione: 'salta', numero })}
                >
                  Salta
                </button>
              ) : (
                <button
                  type="button"
                  className="bottone bottone-piccolo"
                  disabled={consegnando}
                  onClick={() => setArrende(true)}
                >
                  Mi arrendo
                </button>
              )}
              <button
                type="button"
                className="bottone bottone-piccolo"
                disabled={stato.test.inCorso}
                onClick={() => void banco.avviaTest()}
              >
                {stato.test.inCorso ? 'Test in corso' : 'Esegui test'}
              </button>
              {agent ? (
                <button
                  type="button"
                  className="bottone bottone-pieno bottone-piccolo"
                  disabled={agenteAlLavoro}
                  onClick={() => setSulTicket({ azione: 'consegna', numero })}
                >
                  Consegna ticket
                </button>
              ) : (
                <button
                  type="button"
                  className="bottone bottone-pieno bottone-piccolo"
                  disabled={consegnando}
                  onClick={() => void consegnaOra()}
                >
                  {consegnando ? 'Controllo i test…' : 'Consegna'}
                </button>
              )}
            </>
          ) : (
            <Link
              to={`/interview/${id}/${agent ? 'fine' : 'soluzione'}`}
              className="bottone bottone-piccolo"
            >
              {agent ? 'Domande e recap' : 'Vedi la spiegazione'}
            </Link>
          )}
        </div>
      </header>

      {stato.fase === 'interrotto' && (
        <Avviso>
          L'app non risponde: riavvia <strong>npm run dev</strong>. Questa pagina si ricollega da sola
          e tiene le modifiche non salvate.
        </Avviso>
      )}
      {stato.avviso && <Avviso chiudi={() => banco.chiudiAvviso()}>{stato.avviso}</Avviso>}

      <main
        className="grid min-h-0 flex-1"
        style={{
          gridTemplateColumns: `${misure.sinistra}px 1px minmax(0, 1fr) 1px ${misure.destra}px`,
          gridTemplateRows: `minmax(0, 1fr) 1px ${misure.basso}px`,
        }}
      >
        <Albero banco={banco} elenco={stato.elenco} className="col-start-1 row-start-1" />
        <PannelloTest banco={banco} stato={stato} className="col-start-1 row-start-3" />
        <Centro
          banco={banco}
          anteprima={stato.anteprima}
          proposta={agent?.proposta ?? null}
          className="col-start-3 row-start-1"
        />
        <Terminali banco={banco} stato={stato} className="col-start-3 row-start-3" />

        <section
          aria-label={schede.find(([s]) => s === scheda)![1]}
          className="col-start-5 row-span-3 row-start-1 flex min-h-0 flex-col"
        >
          <div className="flex gap-4 border-b border-linea px-4">
            {schede.map(([valore, nome]) => (
              <Linguetta key={valore} attiva={scheda === valore} onClick={() => setDestra(valore)}>
                {nome}
              </Linguetta>
            ))}
          </div>
          {scheda === 'readme' && (
            <div tabIndex={0} className="min-h-0 flex-1 overflow-y-auto px-4 pt-4 pb-10">
              <Markdown testo={stato.readme} />
            </div>
          )}
          {scheda === 'ticket' && agent && <PannelloTicket agent={agent} />}
          {scheda === 'pm' && agent && (
            <Pm banco={banco} stato={stato} testo={testoPm} setTesto={setTestoPm} />
          )}
          {scheda === 'ai' && (
            <Assistente
              banco={banco}
              stato={stato}
              testo={testoAi}
              setTesto={setTestoAi}
              modo={modo}
              setModo={setModo}
            />
          )}
        </section>

        <Divisore
          nome="Larghezza dell'elenco dei file"
          verso="colonne"
          className="col-start-2 row-span-3 row-start-1"
          valore={misure.sinistra}
          cambia={misure.setSinistra}
        />
        <Divisore
          nome="Larghezza del riquadro di destra"
          verso="colonne"
          contrario
          className="col-start-4 row-span-3 row-start-1"
          valore={misure.destra}
          cambia={misure.setDestra}
        />
        <Divisore
          nome="Altezza dei terminali"
          verso="righe"
          contrario
          className="col-span-3 col-start-1 row-start-2"
          valore={misure.basso}
          cambia={misure.setBasso}
        />
      </main>

      {sulTicket?.azione === 'consegna' && (
        <ConsegnaTicket
          banco={banco}
          numero={sulTicket.numero}
          chiudi={() => setSulTicket(null)}
          avanti={() => setDestra('ticket')}
        />
      )}
      {sulTicket?.azione === 'salta' && (
        <SaltaTicket
          banco={banco}
          numero={sulTicket.numero}
          ultimo={sulTicket.numero === agent?.totali}
          chiudi={() => setSulTicket(null)}
          avanti={() => setDestra('ticket')}
        />
      )}
      {arrende && <Arrenditi banco={banco} chiudi={() => setArrende(false)} />}
      {consegna && consegna !== 'in corso' && (
        <Consegna
          id={id}
          esito={consegna}
          chiudi={() => setConsegna(null)}
          apri={(classe, nome) => {
            setConsegna(null)
            banco.apriProva(classe, nome)
          }}
        />
      )}
    </div>
  )
}

function Avviso({ children, chiudi }: { children: React.ReactNode; chiudi?: () => void }) {
  return (
    <div role="alert" className="flex items-center gap-4 border-b border-linea bg-velo px-4 py-2">
      <p className="flex-1">{children}</p>
      {chiudi && (
        <button type="button" className="collegamento" onClick={chiudi}>
          Chiudi
        </button>
      )}
    </div>
  )
}
