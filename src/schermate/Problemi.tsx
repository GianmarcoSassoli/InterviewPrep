import { Link, useSearchParams } from 'react-router'
import { Campo } from '../componenti/Campo'
import { useOggi } from '../componenti/useOggi'
import { PROBLEMI } from '../data/catalogo'
import { DIFFICOLTA } from '../data/etichette'
import { useDati } from '../db/archivio'
import { dataBreve } from '../logica/date'
import type { Difficolta } from '../tipi'

const STATI = {
  tutti: 'Tutti',
  'da-iniziare': 'Da iniziare',
  iniziati: 'Iniziati',
  'da-rifare': 'Da rifare oggi',
}

export function Problemi() {
  const oggi = useOggi()
  const [parametri, setParametri] = useSearchParams()
  const stati = new Map(useDati().stati.map((s) => [s.problemaId, s]))

  // I filtri stanno nell'indirizzo: tornando indietro da un problema li ritrovi.
  const cerca = parametri.get('cerca') ?? ''
  const difficolta = parametri.get('difficolta') ?? ''
  const filtro = parametri.get('stato') ?? 'tutti'
  const imposta = (nome: string, valore: string) => {
    const nuovi = new URLSearchParams(parametri)
    if (valore) nuovi.set(nome, valore)
    else nuovi.delete(nome)
    setParametri(nuovi, { replace: true })
  }

  const visibili = PROBLEMI.filter((p) => {
    const stato = stati.get(p.id)
    if (cerca && !p.titolo.toLowerCase().includes(cerca.trim().toLowerCase())) return false
    if (difficolta && p.difficolta !== difficolta) return false
    if (filtro === 'da-iniziare') return !stato
    if (filtro === 'iniziati') return Boolean(stato)
    if (filtro === 'da-rifare') return Boolean(stato && stato.scadenza <= oggi)
    return true
  })

  return (
    <>
      <title>Problemi, InterviewPrep</title>
      <h1>Problemi</h1>
      <p className="mt-1.5 text-tenue">I NeetCode 150 nel loro ordine, {stati.size} iniziati</p>

      <div className="mt-6 grid gap-4 sm:grid-cols-[2fr_1fr_1fr]">
        <Campo etichetta="Cerca per nome">
          {(id) => (
            <input
              id={id}
              type="search"
              className="campo"
              value={cerca}
              onChange={(e) => imposta('cerca', e.target.value)}
            />
          )}
        </Campo>
        <Campo etichetta="Difficoltà">
          {(id) => (
            <select
              id={id}
              className="campo"
              value={difficolta}
              onChange={(e) => imposta('difficolta', e.target.value)}
            >
              <option value="">Tutte</option>
              {(Object.keys(DIFFICOLTA) as Difficolta[]).map((d) => (
                <option key={d} value={d}>
                  {DIFFICOLTA[d]}
                </option>
              ))}
            </select>
          )}
        </Campo>
        <Campo etichetta="Stato">
          {(id) => (
            <select
              id={id}
              className="campo"
              value={filtro}
              onChange={(e) => imposta('stato', e.target.value === 'tutti' ? '' : e.target.value)}
            >
              {Object.entries(STATI).map(([valore, nome]) => (
                <option key={valore} value={valore}>
                  {nome}
                </option>
              ))}
            </select>
          )}
        </Campo>
      </div>

      {visibili.length === 0 && (
        <p className="mt-8">
          Nessun problema con questi filtri.{' '}
          <button type="button" className="collegamento" onClick={() => setParametri({})}>
            Mostra tutti
          </button>
        </p>
      )}

      {visibili.length > 0 && (
        <table className="mt-8 w-full text-left">
          <thead className="text-tenue">
            <tr className="border-b border-bordo">
              <th className="w-12 pb-2 font-normal max-sm:hidden">N.</th>
              <th className="pb-2 font-normal">Problema</th>
              <th className="pb-2 pl-4 font-normal max-sm:hidden">Difficoltà</th>
              <th className="pb-2 pl-4 font-normal">Prossima revisione</th>
              <th className="pb-2 pl-4 font-normal max-sm:hidden">
                <span className="sr-only">Link</span>
              </th>
            </tr>
          </thead>
          <tbody>
            {visibili.map((p) => {
              const stato = stati.get(p.id)
              const ritardo = stato && stato.scadenza < oggi
              return (
                <tr key={p.id} className="border-b border-linea align-baseline">
                  <td className="py-2.5 text-tenue max-sm:hidden">{p.ordine}</td>
                  <td className="py-2.5">
                    <Link
                      to={`/problema/${p.id}`}
                      className="font-semibold hover:underline hover:underline-offset-4"
                    >
                      {p.titolo}
                    </Link>
                    <span className="block text-[0.9375rem] text-tenue sm:hidden">
                      {DIFFICOLTA[p.difficolta]}
                    </span>
                  </td>
                  <td className="py-2.5 pl-4 text-tenue max-sm:hidden">
                    {DIFFICOLTA[p.difficolta]}
                  </td>
                  <td
                    className={`py-2.5 pl-4 whitespace-nowrap ${
                      ritardo ? 'font-semibold text-accento' : stato ? '' : 'text-tenue'
                    }`}
                  >
                    {!stato
                      ? 'da iniziare'
                      : stato.scadenza === oggi
                        ? 'oggi'
                        : dataBreve(stato.scadenza)}
                  </td>
                  <td className="py-2.5 pl-4 text-right whitespace-nowrap max-sm:hidden">
                    <a
                      href={p.url}
                      target="_blank"
                      rel="noreferrer"
                      className="collegamento"
                      aria-label={`${p.titolo} su LeetCode`}
                    >
                      LeetCode
                    </a>
                    <a
                      href={p.video}
                      target="_blank"
                      rel="noreferrer"
                      className="collegamento ml-4"
                      aria-label={`Video NeetCode di ${p.titolo}`}
                    >
                      Video
                    </a>
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      )}
    </>
  )
}
