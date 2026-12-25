import { useState } from 'react'
import { moment } from './format'

export function DirectTrains({ trains, search, onBuy }) {
  const [passenger, setPassenger] = useState('')

  async function buy(train) {
    const { trainId, day } = train
    if (await onBuy({ trainId, day, from: search.from, to: search.to, passenger })) setPassenger('')
  }

  return (
    <section>
      <h2>Trains without changes on this day</h2>
      {trains.length === 0 && <p>There are none.</p>}
      <table>
        <tbody>
          {trains.map((train) => (
            <tr key={`${train.trainId} ${train.day}`}>
              <td>
                <strong>{train.train}</strong>
              </td>
              <td>leaves {moment(train.departure)}</td>
              <td>arrives {moment(train.arrival)}</td>
              <td>{train.freeSeats > 0 ? `${train.freeSeats} free seats` : 'full'}</td>
              <td className="actions">
                <button disabled={!passenger} onClick={() => void buy(train)}>
                  Buy
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <form>
        <label>
          Name of the passenger
          <input value={passenger} onChange={(e) => setPassenger(e.target.value)} />
        </label>
      </form>
    </section>
  )
}
