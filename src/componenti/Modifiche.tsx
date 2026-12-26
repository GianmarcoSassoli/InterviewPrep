import { differenze, punti, type Riga } from '../logica/differenze'

const SEGNO = { uguale: ' ', tolta: '-', aggiunta: '+' }

interface Props {
  prima: string
  dopo: string
  attorno?: number // righe uguali da mostrare intorno a ogni cambiamento
}

/** Le righe cambiate tra due versioni di un file: tolte e aggiunte. */
export function Modifiche({ prima, dopo, attorno }: Props) {
  const gruppi = punti(differenze(prima, dopo), attorno)
  if (gruppi.length === 0) {
    return <p className="rounded-sm bg-piano px-4 py-3">Nessuna modifica in questo file.</p>
  }
  return (
    <div className="rounded-sm bg-piano py-2 font-mono text-[0.8125rem] leading-relaxed">
      {gruppi.map((righe, g) => {
        const margine = rientro(righe)
        return (
          <pre
            key={g}
            className={`break-words whitespace-pre-wrap ${g > 0 ? 'mt-2 border-t border-linea pt-2' : ''}`}
          >
            {righe.map((r, i) => (
              // Le righe lunghe vanno a capo rientrate, così il cambiamento si vede sempre.
              <div
                key={i}
                className={`pr-4 pl-12 -indent-8 ${
                  r.tipo === 'aggiunta' ? 'bg-velo font-semibold' : ''
                }`}
              >
                {SEGNO[r.tipo]}{' '}
                {r.tipo === 'tolta' ? (
                  <del className="text-tenue decoration-bordo">{r.testo.slice(margine)}</del>
                ) : (
                  r.testo.slice(margine)
                )}
              </div>
            ))}
          </pre>
        )
      })}
    </div>
  )
}

/** Gli spazi iniziali comuni a tutte le righe: toglierli lascia più posto al codice. */
function rientro(righe: Riga[]) {
  const piene = righe.filter((r) => r.testo.trim())
  return Math.min(...piene.map((r) => r.testo.length - r.testo.trimStart().length))
}
