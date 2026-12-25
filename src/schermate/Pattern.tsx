import { NavLink, useNavigate, useParams } from 'react-router'
import { NonTrovata } from '../App'
import { Campo } from '../componenti/Campo'
import { Codice, TestoConCodice } from '../componenti/Codice'
import { PATTERN_PER_ID } from '../data/catalogo'
import { PATTERN } from '../data/pattern'

export function Pattern() {
  const { id = PATTERN[0].id } = useParams()
  const naviga = useNavigate()
  const scheda = PATTERN_PER_ID.get(id)
  if (!scheda) return <NonTrovata />

  return (
    <>
      <title>{`${scheda.nome}, InterviewPrep`}</title>
      <Campo etichetta="Scheda" className="mb-8 md:hidden">
        {(id) => (
          <select
            id={id}
            className="campo"
            value={scheda.id}
            onChange={(e) => void naviga(`/pattern/${e.target.value}`)}
          >
            {PATTERN.map((p) => (
              <option key={p.id} value={p.id}>
                {p.nome}
              </option>
            ))}
          </select>
        )}
      </Campo>

      <div className="md:grid md:grid-cols-[12rem_minmax(0,1fr)] md:gap-10">
        <nav aria-label="Schede" className="max-md:hidden">
          <ul className="space-y-0.5">
            {PATTERN.map((p) => (
              <li key={p.id}>
                <NavLink
                  to={`/pattern/${p.id}`}
                  className={`block border-l-2 py-1 pl-3 leading-snug ${
                    p.id === scheda.id
                      ? 'border-accento font-semibold'
                      : 'border-linea text-tenue hover:text-inchiostro'
                  }`}
                  aria-current={p.id === scheda.id ? 'page' : undefined}
                >
                  {p.nome}
                </NavLink>
              </li>
            ))}
          </ul>
        </nav>

        <article className="min-w-0 space-y-10">
          <div>
            <h1>{scheda.nome}</h1>
            <p className="mt-3 text-lg">
              <TestoConCodice testo={scheda.idea} />
            </p>
          </div>
          <section>
            <h2>Quando riconoscerlo</h2>
            <Elenco voci={scheda.segnali} />
          </section>
          {scheda.template.map((t) => (
            <section key={t.titolo}>
              <h2 className="mb-3">{t.titolo}</h2>
              <Codice testo={t.codiceJava} />
            </section>
          ))}
          <section>
            <h2>Consigli per Java</h2>
            <Elenco voci={scheda.consigliJava} />
          </section>
        </article>
      </div>
    </>
  )
}

function Elenco({ voci }: { voci: string[] }) {
  return (
    <ul className="mt-3 max-w-prose list-disc space-y-2 pl-5 marker:text-bordo">
      {voci.map((v) => (
        <li key={v}>
          <TestoConCodice testo={v} />
        </li>
      ))}
    </ul>
  )
}
