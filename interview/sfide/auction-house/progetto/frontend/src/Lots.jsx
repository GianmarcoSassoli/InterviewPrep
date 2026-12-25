import { useState } from 'react'
import { money, time } from './format'

const ENDINGS = { ENDED: 'time is over', SOLD: 'sold', UNSOLD: 'not sold' }

export function Lots({ lots, me, onBid, onClose }) {
  return (
    <section>
      <h2>Auctions</h2>
      <table>
        <tbody>
          {lots.map((lot) => (
            <tr key={lot.id}>
              <td>
                <strong>{lot.title}</strong>
              </td>
              <td>{money(lot.price)}</td>
              <td>{leader(lot, me)}</td>
              <td>{ENDINGS[lot.status] ?? `until ${time(lot.endsAt)}`}</td>
              <td className="actions">
                {lot.status === 'OPEN' && <Bid lot={lot} onBid={(max) => onBid(lot.id, max)} />}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <p>
        <button onClick={() => void onClose()}>Close the auctions that are over</button>
      </p>
    </section>
  )
}

function leader(lot, me) {
  if (!lot.leader) return 'no offers'
  return lot.leader === me.name ? 'you are winning' : `${lot.leader} is winning`
}

function Bid({ lot, onBid }) {
  const [max, setMax] = useState('')

  async function submit(e) {
    e.preventDefault()
    if (await onBid(max)) setMax('')
  }

  return (
    <form className="bid" onSubmit={(e) => void submit(e)}>
      <input
        type="number"
        min="1"
        aria-label={`Your maximum for ${lot.title}`}
        placeholder="at most"
        value={max}
        onChange={(e) => setMax(e.target.value)}
        required
      />
      <button>Offer</button>
    </form>
  )
}
