import { euros, timeSince } from './format'

export function Vehicles({ stays, onLeave }) {
  return (
    <section>
      <h2>Vehicles inside</h2>
      {stays.length === 0 ? (
        <p>The car park is empty.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Plate</th>
              <th>Spot</th>
              <th>Time inside</th>
              <th>To pay</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {stays.map((stay) => (
              <tr key={stay.id}>
                <td>
                  <strong>{stay.plate}</strong>
                  {stay.resident && ' resident'}
                </td>
                <td>{stay.spot}</td>
                <td>{timeSince(stay.enteredAt)}</td>
                <td>{euros(stay.price)}</td>
                <td className="actions">
                  <button onClick={() => void onLeave(stay.id)}>Exit</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
