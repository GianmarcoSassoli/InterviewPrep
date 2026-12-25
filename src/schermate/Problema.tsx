import { useParams, useSearchParams } from 'react-router'
import { NonTrovata } from '../App'
import { useOggi } from '../componenti/useOggi'
import { PROBLEMA_PER_ID } from '../data/catalogo'
import { DIFFICOLTA } from '../data/etichette'
import { useDati } from '../db/archivio'
import { dataMedia, giorniTra } from '../logica/date'
import type { Giorno, Problema as TipoProblema, Stato } from '../tipi'
import { FormIpotesi, IpotesiConfermate } from './problema/Ipotesi'
import { ModuloTentativo } from './problema/ModuloTentativo'
import { Precedenti } from './problema/Precedenti'
import { Risultato } from './problema/Risultato'

export function Problema() {
  const problema = PROBLEMA_PER_ID.get(useParams().id ?? '')
  return problema ? <Pagina key={problema.id} problema={problema} /> : <NonTrovata />
}

function situazione(stato: Stato | null, oggi: Giorno) {
  if (!stato) return 'nuovo'
  const ritardo = giorniTra(stato.scadenza, oggi)
  if (ritardo > 0)
    return `revisione in ritardo di ${ritardo} ${ritardo === 1 ? 'giorno' : 'giorni'}`
  if (ritardo === 0) return 'revisione di oggi'
  return `prossima revisione il ${dataMedia(stato.scadenza, oggi)}`
}

function Pagina({ problema }: { problema: TipoProblema }) {
  const oggi = useOggi()
  const [parametri, setParametri] = useSearchParams()
  const dati = useDati()
  const suo = (riga: { problemaId: string }) => riga.problemaId === problema.id
  const stato = dati.stati.find(suo) ?? null
  const bozza = dati.bozze.find(suo) ?? null
  const tentativi = dati.tentativi.filter(suo).reverse()

  // Dopo il salvataggio l'indirizzo contiene il tentativo, così il risultato resta anche ricaricando.
  const salvato = tentativi.find((t) => t.id === parametri.get('tentativo'))

  return (
    <>
      <title>{`${problema.titolo}, InterviewPrep`}</title>
      <div className="flex flex-wrap items-start justify-between gap-x-8 gap-y-5">
        <div>
          <h1>{problema.titolo}</h1>
          <p className="mt-1.5 text-tenue">
            {DIFFICOLTA[problema.difficolta]}, {situazione(stato, oggi)}
          </p>
        </div>
        <div className="flex flex-col gap-2 sm:items-end">
          <div className="flex flex-wrap gap-2">
            <a className="bottone" href={problema.url} target="_blank" rel="noreferrer">
              Apri su LeetCode
            </a>
            <a className="bottone" href={problema.video} target="_blank" rel="noreferrer">
              Video NeetCode
            </a>
          </div>
          {problema.urlAlternativo && (
            <a
              className="collegamento text-[0.9375rem]"
              href={problema.urlAlternativo}
              target="_blank"
              rel="noreferrer"
            >
              Su LeetCode è Premium, su NeetCode è gratis
            </a>
          )}
        </div>
      </div>

      <div className="mt-10 space-y-12">
        {salvato ? (
          <Risultato
            problema={problema}
            tentativo={salvato}
            stato={stato}
            annullabile={dati.tentativi.at(-1)?.id === salvato.id}
            dopoAnnulla={() => setParametri({}, { replace: true })}
          />
        ) : (
          <>
            <section aria-labelledby="ipotesi">
              <h2 id="ipotesi">Le tue ipotesi</h2>
              {bozza ? (
                <IpotesiConfermate ipotesi={bozza.ipotesi} />
              ) : (
                <FormIpotesi problemaId={problema.id} />
              )}
            </section>
            {bozza && (
              <ModuloTentativo
                problemaId={problema.id}
                iniziale={bozza.modulo}
                dopoSalvataggio={(id) => {
                  setParametri({ tentativo: id }, { replace: true })
                  window.scrollTo(0, 0)
                }}
              />
            )}
          </>
        )}
        <Precedenti
          problema={problema}
          tentativi={tentativi.filter((t) => t.id !== salvato?.id)}
          ultimo={(salvato ? salvato.statoPrima : stato)?.ultimoTentativo ?? null}
          scoperti={Boolean(bozza || salvato)}
        />
      </div>
    </>
  )
}
