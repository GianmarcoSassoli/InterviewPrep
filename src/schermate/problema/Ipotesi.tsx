import { useState } from 'react'
import { Campo } from '../../componenti/Campo'
import { SceltaComplessita } from '../../componenti/SceltaComplessita'
import { PATTERN_PER_ID } from '../../data/catalogo'
import { NON_SO } from '../../data/etichette'
import { PATTERN } from '../../data/pattern'
import { archivio } from '../../db/archivio'
import { confermaIpotesi } from '../../db/tentativi'
import type { Ipotesi } from '../../tipi'

export const nomePattern = (id: string) => PATTERN_PER_ID.get(id)?.nome ?? 'Non lo so'
export const nomeComplessita = (valore: string) => (valore === NON_SO ? 'Non lo so' : valore)

export function FormIpotesi({ problemaId }: { problemaId: string }) {
  const [pattern, setPattern] = useState('')
  const [tempo, setTempo] = useState('')
  const [spazio, setSpazio] = useState('')

  return (
    <form
      onSubmit={(e) => {
        e.preventDefault()
        archivio.modifica((dati) => confermaIpotesi(dati, problemaId, { pattern, tempo, spazio }))
      }}
    >
      <p className="mt-1 text-tenue">
        Prima il pattern, poi la complessità della soluzione migliore. Dopo la conferma registri il
        tentativo.
      </p>
      <div className="mt-5 grid gap-5 sm:grid-cols-[2fr_1fr_1fr]">
        <Campo etichetta="Pattern">
          {(id) => (
            <select
              id={id}
              className="campo"
              value={pattern}
              onChange={(e) => setPattern(e.target.value)}
            >
              <option value="" disabled>
                Scegli
              </option>
              <option value={NON_SO}>Non lo so</option>
              {PATTERN.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.nome}
                </option>
              ))}
            </select>
          )}
        </Campo>
        <SceltaComplessita etichetta="Tempo" valore={tempo} cambia={setTempo} disabled={!pattern} />
        <SceltaComplessita
          etichetta="Spazio"
          valore={spazio}
          cambia={setSpazio}
          disabled={!pattern}
        />
      </div>
      <p className="mt-3 text-[0.9375rem] text-tenue">
        Conta la forma, non il nome delle variabili. Lo spazio esclude il risultato.
      </p>
      <button
        type="submit"
        className="bottone bottone-pieno mt-5"
        disabled={!pattern || !tempo || !spazio}
      >
        Conferma ipotesi
      </button>
    </form>
  )
}

export function IpotesiConfermate({ ipotesi }: { ipotesi: Ipotesi }) {
  return (
    <dl className="mt-4 flex flex-wrap gap-x-10 gap-y-3">
      <Dato nome="Pattern" valore={nomePattern(ipotesi.pattern)} />
      <Dato nome="Tempo" valore={nomeComplessita(ipotesi.tempo)} />
      <Dato nome="Spazio" valore={nomeComplessita(ipotesi.spazio)} />
    </dl>
  )
}

function Dato({ nome, valore }: { nome: string; valore: string }) {
  return (
    <div>
      <dt className="text-tenue">{nome}</dt>
      <dd className="font-semibold">{valore}</dd>
    </div>
  )
}
