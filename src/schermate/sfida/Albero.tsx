import { useMemo, useSyncExternalStore } from 'react'
import { alberoDi, type Cartella } from '../../logica/albero'
import type { Banco } from './banco'

interface Props {
  banco: Banco
  elenco: string[]
  className: string
}

const POCHI = 20 // sotto questo numero di file le cartelle partono aperte

export function Albero({ banco, elenco, className }: Props) {
  const { attivo, aperti } = useSyncExternalStore(
    banco.documenti.ascolta,
    banco.documenti.istantanea,
  )
  const albero = useMemo(() => alberoDi(elenco), [elenco])

  return (
    <nav aria-label="File" className={`flex min-h-0 flex-col ${className}`}>
      <h2 className="border-b border-linea px-3 py-2 text-[0.9375rem]">File</h2>
      <div className="min-h-0 flex-1 overflow-auto py-1.5 text-sm">
        <Contenuto
          cartella={albero}
          livello={0}
          aperte={elenco.length <= POCHI}
          attivo={attivo}
          daSalvare={new Set(aperti.filter((a) => a.daSalvare).map((a) => a.percorso))}
          apri={(p) => void banco.documenti.apri(p)}
        />
      </div>
    </nav>
  )
}

interface PropsContenuto {
  cartella: Cartella
  livello: number
  aperte: boolean
  attivo: string | null
  daSalvare: Set<string>
  apri: (percorso: string) => void
}

function Contenuto({ cartella, livello, aperte, attivo, daSalvare, apri }: PropsContenuto) {
  const rientro = { paddingLeft: `${0.75 + livello * 0.75}rem` }
  return (
    <ul>
      {cartella.cartelle.map((c) => (
        <li key={c.percorso}>
          <details open={aperte}>
            <summary
              style={rientro}
              className="cursor-pointer py-0.5 pr-3 whitespace-nowrap text-tenue marker:text-bordo hover:text-inchiostro"
            >
              {c.nome}
            </summary>
            <Contenuto
              cartella={c}
              livello={livello + 1}
              aperte={aperte}
              attivo={attivo}
              daSalvare={daSalvare}
              apri={apri}
            />
          </details>
        </li>
      ))}
      {cartella.file.map((f) => (
        <li key={f.percorso}>
          <button
            type="button"
            style={rientro}
            aria-current={f.percorso === attivo || undefined}
            onClick={() => apri(f.percorso)}
            className={`w-full py-0.5 pr-3 text-left whitespace-nowrap -outline-offset-2 ${
              f.percorso === attivo ? 'bg-velo font-semibold' : 'hover:bg-piano'
            }`}
          >
            {f.nome}
            {daSalvare.has(f.percorso) && <span className="text-accento"> *</span>}
          </button>
        </li>
      ))}
    </ul>
  )
}
