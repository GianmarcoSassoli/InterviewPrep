import { INTERVALLI } from '../logica/applicaEsito'
import type { Livello } from '../tipi'

/** Il percorso 1, 3, 7, 21, 45 giorni con il punto in cui si trova il problema. */
export function Intervalli({ livello }: { livello: Livello }) {
  return (
    <ol className="flex max-w-md gap-1" aria-label="Giorni tra una revisione e la successiva">
      {INTERVALLI.map((giorni, i) => (
        <li
          key={giorni}
          aria-current={i === livello ? 'step' : undefined}
          className={`flex-1 border-t-4 pt-1.5 ${
            i <= livello ? 'border-accento' : 'border-linea'
          } ${i === livello ? 'font-bold' : 'text-tenue'}`}
        >
          {i === livello ? `${giorni} ${giorni === 1 ? 'giorno' : 'giorni'}` : giorni}
        </li>
      ))}
    </ol>
  )
}
