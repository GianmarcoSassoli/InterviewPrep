import { useEffect, useRef } from 'react'
import { Link } from 'react-router'
import { tempo } from '../../logica/risultati'
import type { EsitoConsegna } from '../../tipiInterview'
import { inParole } from './PannelloTest'

interface Props {
  id: string
  esito: EsitoConsegna | { problema: string }
  chiudi: () => void
  apri: (classe: string, nome: string) => void
}

/** Com'è andata la consegna. */
export function Consegna({ id, esito, chiudi, apri }: Props) {
  const finestra = useRef<HTMLDialogElement>(null)
  useEffect(() => finestra.current?.showModal(), [])

  return (
    <dialog
      ref={finestra}
      onClose={chiudi}
      aria-labelledby="titolo-consegna"
      className="finestra"
    >
      {'problema' in esito ? (
        <Testo titolo="La consegna non è partita">{esito.problema}</Testo>
      ) : esito.riuscita ? (
        <Testo titolo={`Risolta in ${tempo(esito.secondi)}`}>
          Tutti i {esito.prove.length} test passano. Il risultato è salvato.
        </Testo>
      ) : esito.prove.length === 0 ? (
        <>
          <Testo titolo="I test non sono partiti">Di solito succede quando il codice non compila.</Testo>
          <pre className="mt-3 max-h-60 overflow-auto rounded-sm bg-piano p-3 font-mono text-[0.8125rem]">
            {esito.errore}
          </pre>
        </>
      ) : (
        <NonAncora esito={esito} apri={apri} />
      )}
      <div className="mt-6 flex gap-3">
        {'riuscita' in esito && esito.riuscita ? (
          <>
            <Link to={`/interview/${id}/soluzione`} className="bottone bottone-pieno">
              Vedi la spiegazione
            </Link>
            <button type="button" className="bottone" onClick={() => finestra.current?.close()}>
              Resta qui
            </button>
          </>
        ) : (
          <button
            type="button"
            className="bottone bottone-pieno"
            onClick={() => finestra.current?.close()}
          >
            Continua a lavorare
          </button>
        )}
      </div>
    </dialog>
  )
}

function Testo({ titolo, children }: { titolo: string; children: React.ReactNode }) {
  return (
    <>
      <h2 id="titolo-consegna">{titolo}</h2>
      <p className="mt-2">{children}</p>
    </>
  )
}

function NonAncora({ esito, apri }: { esito: EsitoConsegna; apri: Props['apri'] }) {
  const falliti = esito.prove.filter((p) => !p.passata)
  return (
    <>
      <Testo titolo="Non ancora">
        {falliti.length === 0
          ? 'Mancano dei test all’appello: controlla di non aver cambiato la configurazione di Maven.'
          : `${falliti.length === 1 ? 'Fallisce 1 test' : `Falliscono ${falliti.length} test`} su ${esito.prove.length}. Il cronometro va avanti.`}
      </Testo>
      <ul className="mt-3 max-h-72 space-y-2 overflow-y-auto">
        {falliti.map((p) => (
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
    </>
  )
}
