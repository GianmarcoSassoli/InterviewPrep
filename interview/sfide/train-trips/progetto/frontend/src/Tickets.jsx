import { moment } from './format'

export function Tickets({ tickets, onGiveBack }) {
  return (
    <section>
      <h2>Tickets</h2>
      {tickets.length === 0 && <p>Nobody has bought a ticket yet.</p>}
      <table>
        <tbody>
          {tickets.map((ticket) => (
            <tr key={ticket.id}>
              <td>
                <strong>{ticket.passenger}</strong>
              </td>
              <td>
                {ticket.train}, {ticket.from} to {ticket.to}
              </td>
              <td>{moment(ticket.departure)}</td>
              <td className="actions">
                <button onClick={() => void onGiveBack(ticket.id)}>Give back</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
