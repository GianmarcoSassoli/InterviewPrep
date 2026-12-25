import { PROBLEMI } from '../data/catalogo'
import { ERRORI } from '../data/etichette'
import { PATTERN } from '../data/pattern'
import { useDati } from '../db/archivio'
import { calcolaStatistiche, TENTATIVI_MINIMI } from '../logica/statistiche'

const percento = (parte: number, totale: number) => `${Math.round((parte / totale) * 100)}%`

export function Progressi() {
  const { stati, tentativi } = useDati()
  const s = calcolaStatistiche(PROBLEMI, PATTERN, stati, tentativi)

  return (
    <>
      <title>Progressi, InterviewPrep</title>
      <h1>Progressi</h1>
      <div className="mt-6 space-y-12">
        <section aria-label="A che punto sei">
          <p className="text-lg">
            <strong>{s.fatti}</strong> problemi fatti su {PROBLEMI.length}, di cui{' '}
            <strong>{s.solidi}</strong> solidi.
          </p>
          <div
            className="mt-3 flex h-3 overflow-hidden rounded-sm bg-linea"
            role="img"
            aria-label={`${s.solidi} solidi, ${s.fatti - s.solidi} fatti ma non ancora solidi, ${PROBLEMI.length - s.fatti} da iniziare`}
          >
            <div className="bg-accento" style={{ width: percento(s.solidi, 150) }} />
            <div
              className="bg-accento opacity-45"
              style={{ width: percento(s.fatti - s.solidi, 150) }}
            />
          </div>
          <p className="mt-2 text-tenue">
            Un problema è solido quando la prossima revisione è a 21 giorni o più.
          </p>
        </section>

        <section>
          <h2>Le tue ipotesi</h2>
          {s.tentativi === 0 ? (
            <p className="mt-1 text-tenue">Si riempie dal primo tentativo che salvi qui.</p>
          ) : (
            <dl className="mt-3 flex flex-wrap gap-x-14 gap-y-4">
              <Ipotesi nome="Pattern indovinati" quanti={s.patternIndovinati} su={s.tentativi} />
              <Ipotesi
                nome="Complessità indovinate"
                quanti={s.complessitaIndovinate}
                su={s.tentativi}
              />
            </dl>
          )}
        </section>

        <section>
          <h2>Cosa va storto</h2>
          {s.errori.length === 0 ? (
            <p className="mt-1 text-tenue">Nessun errore registrato finora.</p>
          ) : (
            <ol className="mt-3 divide-y divide-linea border-y border-linea">
              {s.errori.map(({ errore, quante }) => (
                <li key={errore} className="flex justify-between gap-6 py-2.5">
                  <span>{ERRORI[errore]}</span>
                  <span className="font-semibold tabular-nums">
                    {quante} {quante === 1 ? 'volta' : 'volte'}
                  </span>
                </li>
              ))}
            </ol>
          )}
        </section>

        <section>
          <h2>Per pattern</h2>
          <table className="mt-3 w-full text-left">
            <thead className="text-tenue">
              <tr className="border-b border-bordo">
                <th className="pb-2 font-normal">Pattern</th>
                <th className="pb-2 pl-4 text-right font-normal">Fatti</th>
                <th className="pb-2 pl-4 text-right font-normal">Risolti da solo</th>
              </tr>
            </thead>
            <tbody>
              {s.perPattern.map((r) => (
                <tr key={r.pattern.id} className="border-b border-linea">
                  <td className="py-2.5">{r.pattern.nome}</td>
                  <td className="py-2.5 pl-4 text-right">
                    {r.fatti} su {r.problemi}
                  </td>
                  <td
                    className={`py-2.5 pl-4 text-right tabular-nums ${
                      r.tentativi < TENTATIVI_MINIMI ? 'text-tenue' : 'font-semibold'
                    }`}
                  >
                    {r.tentativi < TENTATIVI_MINIMI
                      ? 'pochi dati'
                      : `${percento(r.daSolo, r.tentativi)} di ${r.tentativi}`}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      </div>
    </>
  )
}

function Ipotesi({ nome, quanti, su }: { nome: string; quanti: number; su: number }) {
  return (
    <div>
      <dt className="text-tenue">{nome}</dt>
      <dd>
        <strong>{percento(quanti, su)}</strong> ({quanti} su {su})
      </dd>
    </div>
  )
}
