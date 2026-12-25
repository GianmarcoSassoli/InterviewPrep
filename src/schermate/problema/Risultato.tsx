import { Link } from 'react-router'
import { Intervalli } from '../../componenti/Intervalli'
import { TestoConCodice } from '../../componenti/Codice'
import { archivio } from '../../db/archivio'
import { annullaTentativo } from '../../db/tentativi'
import { confrontaIpotesi } from '../../logica/confrontaIpotesi'
import { dataMedia, giorniTra } from '../../logica/date'
import type { Problema, Stato, Tentativo } from '../../tipi'
import { nomeComplessita, nomePattern } from './Ipotesi'

interface Props {
  problema: Problema
  tentativo: Tentativo
  stato: Stato | null
  annullabile: boolean
  dopoAnnulla: () => void
}

export function Risultato({ problema, tentativo, stato, annullabile, dopoAnnulla }: Props) {
  const confronto = confrontaIpotesi(problema, tentativo.ipotesi)
  const { ipotesi } = tentativo
  const invariato = tentativo.tipo === 'anticipo' && tentativo.esito === 'solo'
  const giorni = stato ? giorniTra(tentativo.data, stato.scadenza) : 0

  return (
    <section aria-labelledby="risultato">
      <h2 id="risultato">Tentativo salvato</h2>
      {stato && (
        <>
          <p className="mt-1 mb-5">
            {invariato ? 'Lo hai rifatto prima della scadenza, quindi la data resta ' : 'Lo rifai '}
            <strong>
              {giorni === 1 && !invariato
                ? `domani, ${dataMedia(stato.scadenza, tentativo.data)}`
                : `il ${dataMedia(stato.scadenza, tentativo.data)}`}
            </strong>
            {giorni > 1 && !invariato && `, tra ${giorni} giorni`}.
          </p>
          <Intervalli livello={stato.livello} />
        </>
      )}

      <table className="mt-9 w-full max-w-2xl text-left">
        <thead className="text-tenue">
          <tr>
            <th className="w-24 pb-2 font-normal">
              <span className="sr-only">Voce</span>
            </th>
            <th className="pr-4 pb-2 font-normal">La tua ipotesi</th>
            <th className="pb-2 font-normal">Risposta corretta</th>
          </tr>
        </thead>
        <tbody>
          <Riga
            voce="Pattern"
            tua={nomePattern(ipotesi.pattern)}
            corretta={nomePattern(problema.patternId)}
            giusta={confronto.pattern}
          />
          <Riga
            voce="Tempo"
            tua={nomeComplessita(ipotesi.tempo)}
            corretta={confronto.corretta.tempo}
            giusta={confronto.tempo}
          />
          <Riga
            voce="Spazio"
            tua={nomeComplessita(ipotesi.spazio)}
            corretta={confronto.corretta.spazio}
            giusta={confronto.spazio}
          />
        </tbody>
      </table>

      <p className="mt-5 max-w-prose">
        <TestoConCodice testo={problema.approccio} />
      </p>
      <p className="mt-3">
        <Link to={`/pattern/${problema.patternId}`} className="collegamento">
          Apri la scheda {nomePattern(problema.patternId)}
        </Link>
      </p>

      <div className="mt-8 flex flex-wrap gap-3">
        <Link to="/" className="bottone bottone-pieno">
          Torna a Oggi
        </Link>
        {annullabile && (
          <button
            type="button"
            className="bottone"
            onClick={() => {
              archivio.modifica((dati) => annullaTentativo(dati, tentativo.id))
              dopoAnnulla()
            }}
          >
            Annulla tentativo
          </button>
        )}
      </div>
    </section>
  )
}

function Riga(props: { voce: string; tua: string; corretta: string; giusta: boolean }) {
  return (
    <tr className="border-t border-linea align-baseline">
      <th scope="row" className="py-2.5 pr-4 font-normal text-tenue">
        {props.voce}
      </th>
      <td className="py-2.5 pr-4">
        {props.tua}{' '}
        <span className={props.giusta ? 'font-semibold text-accento' : 'font-semibold'}>
          {props.giusta ? 'giusto' : 'sbagliato'}
        </span>
      </td>
      <td className="py-2.5 font-semibold">{props.corretta}</td>
    </tr>
  )
}
