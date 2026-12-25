import { shortDay } from './format'

export function Visits({ visits, onCancel }) {
  return (
    <section>
      <h2>Next visits</h2>
      {visits.length === 0 && <p>There are none.</p>}
      <table>
        <tbody>
          {visits.map((visit) => (
            <tr key={visit.id}>
              <td>{shortDay(visit.day)}</td>
              <td>
                <strong>{visit.pet}</strong>
              </td>
              <td>{visit.visitor}</td>
              <td className="actions">
                <button onClick={() => void onCancel(visit.id)}>Cancel</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
