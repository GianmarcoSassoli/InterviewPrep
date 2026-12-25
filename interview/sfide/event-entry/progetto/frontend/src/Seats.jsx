import { useState } from 'react'

const EMPTY = { name: '', people: 2 }

export function Seats({ seats, onSeat }) {
  const [group, setGroup] = useState(EMPTY)
  const rows = [...new Set(seats.map((seat) => seat.row))]

  async function submit(e) {
    e.preventDefault()
    if (await onSeat(group)) setGroup(EMPTY)
  }

  return (
    <section>
      <h2>Seats for groups</h2>
      <table className="seats">
        <tbody>
          {rows.map((row) => (
            <tr key={row}>
              <th>{row}</th>
              {seats
                .filter((seat) => seat.row === row)
                .map((seat) => (
                  <td key={seat.number} className={seat.takenBy ? 'taken' : ''}>
                    {seat.number}
                    <br />
                    {seat.takenBy ?? 'free'}
                  </td>
                ))}
            </tr>
          ))}
        </tbody>
      </table>
      <form onSubmit={(e) => void submit(e)}>
        <label>
          Group
          <input
            value={group.name}
            onChange={(e) => setGroup({ ...group, name: e.target.value })}
            required
          />
        </label>
        <label>
          People
          <input
            type="number"
            min="1"
            value={group.people}
            onChange={(e) => setGroup({ ...group, people: e.target.value })}
            required
          />
        </label>
        <button>Find seats together</button>
      </form>
    </section>
  )
}
