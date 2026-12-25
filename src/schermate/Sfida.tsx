import { useEffect, useState, useSyncExternalStore } from 'react'
import { Link, useParams } from 'react-router'
import { chiama } from '../db/interview'
import type { EsitoConsegna } from '../tipiInterview'
import { Albero } from './sfida/Albero'
import { Arrenditi } from './sfida/Arrenditi'
import { Assistente } from './sfida/Assistente'
import { Banco } from './sfida/banco'
import { Centro } from './sfida/Centro'
import { Consegna } from './sfida/Consegna'
import { Cronometro } from './sfida/Cronometro'
import { Divisore, useMisure } from './sfida/Divisore'
import { Linguetta } from './sfida/Linguetta'
import { Markdown } from './sfida/Markdown'
import { PannelloTest } from './sfida/PannelloTest'
import { Terminali } from './sfida/Terminali'

/** Il banco di lavoro di una sfida, a tutto schermo. */
export function Sfida() {
  const { id = '' } = useParams()
  return <Lavoro key={id} id={id} />
}

function Lavoro({ id }: { id: string }) {
  const [banco] = useState(() => new Banco(id))
  const stato = useSyncExternalStore(banco.ascolta, banco.istantanea)
  const [destra, setDestra] = useState<'readme' | 'ai'>('readme')
  const [consegna, setConsegna] = useState<EsitoConsegna | 'in corso' | { problema: string } | null>(
    null,
  )
  const [arrende, setArrende] = useState(false)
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

  return (
    <div className="banco flex h-dvh min-w-[60rem] flex-col text-[0.9375rem]">
      <title>{`${stato.titolo}, InterviewPrep`}</title>
      <header className="grid grid-cols-[1fr_auto_1fr] items-center gap-6 border-b border-linea px-4 py-2">
        <div className="flex items-baseline gap-4">
          <Link to="/interview" className="collegamento">
            Interview
          </Link>
          <h1 className="text-base">{stato.titolo}</h1>
        </div>
        <Cronometro tempo={stato.tempo} />
        <div className="flex justify-end gap-2">
          {aperta ? (
            <>
              <button
                type="button"
                className="bottone bottone-piccolo"
                disabled={consegnando}
                onClick={() => setArrende(true)}
              >
                Mi arrendo
              </button>
              <button
                type="button"
                className="bottone bottone-piccolo"
                disabled={stato.test.inCorso}
                onClick={() => void banco.avviaTest()}
              >
                {stato.test.inCorso ? 'Test in corso' : 'Esegui test'}
              </button>
              <button
                type="button"
                className="bottone bottone-pieno bottone-piccolo"
                disabled={consegnando}
                onClick={() => void consegnaOra()}
              >
                {consegnando ? 'Controllo i test…' : 'Consegna'}
              </button>
            </>
          ) : (
            <Link to={`/interview/${id}/soluzione`} className="bottone bottone-piccolo">
              Vedi la spiegazione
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
        <Centro banco={banco} anteprima={stato.anteprima} className="col-start-3 row-start-1" />
        <Terminali banco={banco} stato={stato} className="col-start-3 row-start-3" />

        <section
          aria-label={destra === 'readme' ? 'README' : 'Assistente'}
          className="col-start-5 row-span-3 row-start-1 flex min-h-0 flex-col"
        >
          <div className="flex gap-4 border-b border-linea px-4">
            <Linguetta attiva={destra === 'readme'} onClick={() => setDestra('readme')}>
              README
            </Linguetta>
            <Linguetta attiva={destra === 'ai'} onClick={() => setDestra('ai')}>
              Assistente
            </Linguetta>
          </div>
          {destra === 'readme' ? (
            <div tabIndex={0} className="min-h-0 flex-1 overflow-y-auto px-4 pt-4 pb-10">
              <Markdown testo={stato.readme} />
            </div>
          ) : (
            <Assistente banco={banco} stato={stato} />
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
