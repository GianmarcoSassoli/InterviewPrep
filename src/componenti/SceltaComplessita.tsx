import { COMPLESSITA, NON_SO } from '../data/etichette'
import { Campo } from './Campo'

interface Props {
  etichetta: string
  valore: string
  cambia: (valore: string) => void
  disabled?: boolean
}

export function SceltaComplessita({ etichetta, valore, cambia, disabled }: Props) {
  return (
    <Campo etichetta={etichetta}>
      {(id) => (
        <select
          id={id}
          className="campo"
          value={valore}
          disabled={disabled}
          onChange={(e) => cambia(e.target.value)}
        >
          <option value="" disabled>
            Scegli
          </option>
          <option value={NON_SO}>Non lo so</option>
          {COMPLESSITA.map(({ gruppo, valori }) => (
            <optgroup key={gruppo} label={gruppo}>
              {valori.map((v) => (
                <option key={v} value={v}>
                  {v}
                </option>
              ))}
            </optgroup>
          ))}
        </select>
      )}
    </Campo>
  )
}
