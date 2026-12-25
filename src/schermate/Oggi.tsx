import { Link } from 'react-router'
import { useOggi } from '../componenti/useOggi'
import { PROBLEMI } from '../data/catalogo'
import { DIFFICOLTA } from '../data/etichette'
import { useDati } from '../db/archivio'
import { dataLunga, dataMedia } from '../logica/date'
import { listaDiOggi, type Voce } from '../logica/listaDiOggi'

const motivo = (voce: Voce) => {
  if (voce.motivo === 'ritardo') {
    return `in ritardo di ${voce.giorni} ${voce.giorni === 1 ? 'giorno' : 'giorni'}`
  }
  return voce.motivo
}

function riassunto(voci: Voce[]) {
  const nuovo = voci.some((v) => v.motivo === 'nuovo')
  const revisioni = voci.length - (nuovo ? 1 : 0)
  const parti = []
  if (revisioni > 0) parti.push(revisioni === 1 ? '1 revisione' : `${revisioni} revisioni`)
  if (nuovo) parti.push('1 problema nuovo')
  return parti.join(' e ')
}

export function Oggi() {
  const oggi = useOggi()
  const { stati, tentativi } = useDati()
  const nuovoFatto = tentativi.some((t) => t.data === oggi && t.tipo === 'nuovo')
  const voci = listaDiOggi(PROBLEMI, stati, nuovoFatto, oggi)
  const prossima = stati.map((s) => s.scadenza).sort()[0]

  return (
    <>
      <title>Oggi, InterviewPrep</title>
      <h1>Oggi</h1>
      <p className="mt-1.5 text-tenue">
        <span className="inline-block first-letter:uppercase">{dataLunga(oggi)}</span>
        {voci.length > 0 && <>: {riassunto(voci)}</>}
      </p>

      {voci.length > 0 && (
        <>
          {nuovoFatto && voci[0].motivo === 'nuovo' && (
            <p className="mt-6">Per oggi hai finito. Se vuoi continuare, questo è il prossimo.</p>
          )}
          <ul className="mt-6 divide-y divide-linea rounded-md border border-bordo">
            {voci.map((voce) => (
              <li key={voce.problema.id}>
                <Link
                  to={`/problema/${voce.problema.id}`}
                  className="group grid grid-cols-[1fr_auto] items-baseline gap-x-6 px-4 py-4 hover:bg-piano sm:grid-cols-[1fr_5rem_11rem] sm:px-5"
                >
                  <span className="text-lg leading-snug font-semibold group-hover:underline group-hover:underline-offset-4 max-sm:col-span-2">
                    {voce.problema.titolo}
                  </span>
                  <span className="text-tenue">{DIFFICOLTA[voce.problema.difficolta]}</span>
                  <span
                    className={
                      voce.motivo === 'ritardo' ? 'font-semibold text-accento' : 'text-tenue'
                    }
                  >
                    {motivo(voce)}
                  </span>
                </Link>
              </li>
            ))}
          </ul>
        </>
      )}

      {voci.length === 0 && (
        <p className="mt-6 max-w-prose">
          Hai iniziato tutti i 150 problemi e oggi non ci sono revisioni.
          {prossima && <> La prossima è il {dataMedia(prossima, oggi)}.</>}
        </p>
      )}
    </>
  )
}
