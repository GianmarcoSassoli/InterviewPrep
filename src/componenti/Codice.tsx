import { Fragment } from 'react'

const PEZZI =
  /(\/\/[^\n]*)|('(?:\\.|[^'\\])'|"(?:\\.|[^"\\])*")|\b(boolean|break|char|class|continue|double|else|false|final|for|if|int|long|new|null|private|return|static|true|void|while)\b/g

/** Codice Java con una colorazione minima: parole chiave in grassetto, commenti attenuati. */
export function Codice({ testo }: { testo: string }) {
  const parti: React.ReactNode[] = []
  let da = 0
  for (const m of testo.matchAll(PEZZI)) {
    parti.push(testo.slice(da, m.index))
    if (m[1]) parti.push(<span className="text-tenue">{m[1]}</span>)
    else if (m[2]) parti.push(<span className="text-accento">{m[2]}</span>)
    else parti.push(<span className="font-semibold text-accento">{m[3]}</span>)
    da = m.index + m[0].length
  }
  parti.push(testo.slice(da))
  return (
    <pre
      tabIndex={0}
      className="overflow-x-auto rounded-sm bg-piano p-4 font-mono text-[0.8125rem] leading-relaxed"
    >
      <code>
        {parti.map((p, i) => (
          <Fragment key={i}>{p}</Fragment>
        ))}
      </code>
    </pre>
  )
}

/** Testo con `pezzi di codice` tra apici inversi. */
export function TestoConCodice({ testo }: { testo: string }) {
  return testo.split('`').map((pezzo, i) =>
    i % 2 === 1 ? (
      <code key={i} className="rounded-sm bg-piano px-1 py-0.5 font-mono text-[0.9em]">
        {pezzo}
      </code>
    ) : (
      <Fragment key={i}>{pezzo}</Fragment>
    ),
  )
}
