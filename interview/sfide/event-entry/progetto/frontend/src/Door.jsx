import { useState } from 'react'
import { longDay, time } from './format'

export function Door({ night, onEnter, onLeave }) {
  const [code, setCode] = useState('')
  const [at, setAt] = useState('')
  const [welcome, setWelcome] = useState('')

  async function submit(e) {
    e.preventDefault()
    const entry = await onEnter({ code, at: at || null })
    setWelcome(entry ? `Welcome, ${entry.holder}` : '')
    if (entry) setCode('')
  }

  return (
    <section>
      <h2>{longDay(night.day)}</h2>
      <form onSubmit={(e) => void submit(e)}>
        <label>
          Ticket
          <input value={code} onChange={(e) => setCode(e.target.value)} required />
        </label>
        <label>
          Arrived at (empty for now)
          <input type="datetime-local" value={at} onChange={(e) => setAt(e.target.value)} />
        </label>
        <button>Let in</button>
        {welcome && <strong role="status">{welcome}</strong>}
      </form>

      <div className="columns">
        <div>
          <h3>Came in</h3>
          {night.entries.length === 0 && <p>Nobody yet.</p>}
          <table>
            <tbody>
              {night.entries.map((entry) => (
                <tr key={entry.id}>
                  <td>{entry.code}</td>
                  <td>{entry.holder}</td>
                  <td>{time(entry.enteredAt)}</td>
                  <td className="actions">
                    {entry.leftAt ? (
                      `left at ${time(entry.leftAt)}`
                    ) : (
                      <button onClick={() => void onLeave(entry.id)}>Goes away</button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {night.rush && (
            <p>
              Busiest 15 minutes: from <strong>{time(night.rush.from)}</strong>, with{' '}
              <strong>{night.rush.people}</strong> people
            </p>
          )}
        </div>
        <div>
          <h3>Tickets sold</h3>
          {night.tickets.length === 0 && <p>None for this day.</p>}
          <ul>
            {night.tickets.map((ticket) => (
              <li key={ticket.code}>
                {ticket.code}, {ticket.holder}
              </li>
            ))}
          </ul>
        </div>
      </div>
    </section>
  )
}
