import { ERRORI, ESITI } from '../../data/etichette'
import { confrontaIpotesi } from '../../logica/confrontaIpotesi'
import { dataBreve } from '../../logica/date'
import type { Giorno, Problema, Tentativo } from '../../tipi'

interface Props {
  problema: Problema
  tentativi: Tentativo[]
  /** Data dell'ultimo tentativo, anche se qui non è registrato. */
  ultimo: Giorno | null
  /** Errore e nota si vedono solo dopo aver confermato le ipotesi. */
  scoperti: boolean
}

const siNo = (x: boolean) => (x ? 'Indovinato' : 'Sbagliato')

export function Precedenti({ problema, tentativi, ultimo, scoperti }: Props) {
  if (tentativi.length === 0 && !ultimo) return null

  return (
    <section aria-labelledby="precedenti">
      <h2 id="precedenti">Tentativi precedenti</h2>
      {tentativi.length === 0 ? (
        <p className="mt-1 text-tenue">
          Nessuno registrato qui. L'ultimo è del {ultimo && dataBreve(ultimo)}.
        </p>
      ) : (
        <>
          {!scoperti && (
            <p className="mt-1 text-tenue">
              Errori e note si vedono dopo aver confermato le ipotesi: potrebbero svelare la
              soluzione.
            </p>
          )}
          <ul className="mt-4 divide-y divide-linea border-y border-linea">
            {tentativi.map((t) => {
              const confronto = confrontaIpotesi(problema, t.ipotesi)
              return (
                <li key={t.id} className="py-4">
                  <dl className="grid grid-cols-2 gap-x-6 gap-y-3 sm:grid-cols-[1.2fr_0.8fr_1.2fr_1fr_1fr]">
                    <Dato nome="Data" valore={dataBreve(t.data)} forte />
                    <Dato nome="Minuti" valore={String(t.minuti)} />
                    <Dato nome="Come" valore={ESITI[t.esito]} />
                    <Dato nome="Pattern" valore={siNo(confronto.pattern)} />
                    <Dato
                      nome="Complessità"
                      valore={confronto.complessita ? 'Indovinata' : 'Sbagliata'}
                    />
                  </dl>
                  {scoperti && (t.errore || t.nota) && (
                    <div className="mt-3 max-w-prose">
                      {t.errore && <p>{ERRORI[t.errore]}</p>}
                      {t.nota && <p className="whitespace-pre-wrap text-tenue">{t.nota}</p>}
                    </div>
                  )}
                </li>
              )
            })}
          </ul>
        </>
      )}
    </section>
  )
}

function Dato({ nome, valore, forte }: { nome: string; valore: string; forte?: boolean }) {
  return (
    <div>
      <dt className="text-[0.9375rem] text-tenue">{nome}</dt>
      <dd className={forte ? 'font-semibold' : ''}>{valore}</dd>
    </div>
  )
}
