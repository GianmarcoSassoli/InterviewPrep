import { useId, useState } from 'react'
import { Campo } from '../../componenti/Campo'
import { ERRORI, ESITI } from '../../data/etichette'
import { archivio } from '../../db/archivio'
import { aggiornaModulo, salvaTentativo } from '../../db/tentativi'
import { giornoDi } from '../../logica/date'
import type { Errore, Esito, Modulo } from '../../tipi'

const DETTAGLI: Record<Esito, string> = {
  solo: 'senza nessun aiuto',
  aiuto: 'mi è servito un suggerimento',
  soluzione: 'non ci sono arrivato',
}

interface Props {
  problemaId: string
  iniziale: Modulo
  dopoSalvataggio: (tentativoId: string) => void
}

export function ModuloTentativo({ problemaId, iniziale, dopoSalvataggio }: Props) {
  const [modulo, setModulo] = useState(iniziale)
  const [controllato, setControllato] = useState(false)
  const base = useId()

  const cambia = (modifica: Partial<Modulo>) => {
    const nuovo = { ...modulo, ...modifica }
    setModulo(nuovo)
    // Così non perdi nulla se chiudi la pagina. Aspetta un attimo, per non salvare a ogni lettera.
    archivio.modifica((dati) => aggiornaModulo(dati, problemaId, nuovo), { rimanda: true })
  }

  const minuti = /^\d{1,3}$/.test(modulo.minuti.trim()) ? Number(modulo.minuti) : 0
  const mancaEsito = controllato && !modulo.esito
  const mancanoMinuti = controllato && minuti < 1

  function salva(e: React.FormEvent) {
    e.preventDefault()
    setControllato(true)
    if (!modulo.esito || minuti < 1) return
    const { esito, errore } = modulo
    const id = crypto.randomUUID()
    const campi = { id, esito, minuti, errore, nota: modulo.nota.trim() }
    const oggi = giornoDi(new Date())
    archivio.modifica((dati) => salvaTentativo(dati, problemaId, campi, oggi))
    dopoSalvataggio(id)
  }

  return (
    <section aria-labelledby={`${base}-titolo`}>
      <h2 id={`${base}-titolo`}>Il tuo tentativo</h2>
      <form onSubmit={salva} noValidate className="mt-4 space-y-6">
        <div role="radiogroup" aria-labelledby={`${base}-esito`}>
          <span id={`${base}-esito`} className="mb-1.5 block">
            Come l'hai risolto
          </span>
          <div className="grid gap-2 sm:grid-cols-3">
            {(Object.keys(ESITI) as Esito[]).map((esito) => (
              <label
                key={esito}
                className={`flex gap-3 rounded-sm border px-4 py-3 ${
                  modulo.esito === esito ? 'border-accento bg-velo' : 'border-bordo hover:bg-piano'
                } has-focus-visible:outline-2 has-focus-visible:outline-offset-2 has-focus-visible:outline-accento`}
              >
                <input
                  type="radio"
                  name={`${base}-esito`}
                  className="mt-1 size-4 shrink-0 accent-accento outline-none!"
                  checked={modulo.esito === esito}
                  onChange={() => cambia({ esito })}
                />
                <span>
                  <span className="block leading-snug font-semibold">{ESITI[esito]}</span>
                  <span className="block text-[0.9375rem] leading-snug text-tenue">
                    {DETTAGLI[esito]}
                  </span>
                </span>
              </label>
            ))}
          </div>
          {mancaEsito && <Avviso>Scegli come l'hai risolto.</Avviso>}
        </div>

        <div className="grid gap-5 sm:grid-cols-[8rem_1fr]">
          <div>
            <label htmlFor={`${base}-minuti`} className="mb-1.5 block">
              Minuti
            </label>
            <input
              id={`${base}-minuti`}
              className="campo"
              inputMode="numeric"
              autoComplete="off"
              maxLength={3}
              value={modulo.minuti}
              aria-invalid={mancanoMinuti}
              aria-describedby={mancanoMinuti ? `${base}-avviso` : undefined}
              onChange={(e) => cambia({ minuti: e.target.value })}
            />
          </div>
          <Campo etichetta="Cosa è andato storto">
            {(id) => (
              <select
                id={id}
                className="campo"
                value={modulo.errore ?? ''}
                onChange={(e) => cambia({ errore: (e.target.value || null) as Errore | null })}
              >
                <option value="">Nessun errore</option>
                {Object.entries(ERRORI).map(([codice, etichetta]) => (
                  <option key={codice} value={codice}>
                    {etichetta}
                  </option>
                ))}
              </select>
            )}
          </Campo>
          {mancanoMinuti && (
            <div id={`${base}-avviso`} className="-mt-3 sm:col-span-2">
              <Avviso>Scrivi i minuti con un numero da 1 a 999.</Avviso>
            </div>
          )}
        </div>

        <Campo etichetta="Nota (facoltativa)">
          {(id) => (
            <textarea
              id={id}
              className="campo min-h-24 resize-y"
              rows={3}
              value={modulo.nota}
              onChange={(e) => cambia({ nota: e.target.value })}
            />
          )}
        </Campo>

        <button type="submit" className="bottone bottone-pieno">
          Salva tentativo
        </button>
      </form>
    </section>
  )
}

function Avviso({ children }: { children: React.ReactNode }) {
  return (
    <p role="alert" className="mt-2 font-semibold">
      {children}
    </p>
  )
}
