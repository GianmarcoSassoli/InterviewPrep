import { range, shortDay, word } from './format'

export function Waiting({ requests, onRaise }) {
  return (
    <section>
      <h2>Waiting for a room</h2>
      {requests.length === 0 ? (
        <p>Nobody is waiting.</p>
      ) : (
        <table>
          <tbody>
            {requests.map((request) => (
              <tr key={request.id}>
                <td>
                  <strong>{request.title}</strong>, {request.organiser}
                </td>
                <td>
                  {shortDay(request.day)}, {range(request.from, request.to)}
                </td>
                <td>{request.people} people</td>
                <td>{word(request.priority)}</td>
                <td className="actions">
                  {request.priority !== 'HIGH' && (
                    <button onClick={() => void onRaise(request.id)}>It is urgent</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
