import { shortTime } from './format'

export function Day({ visits, toCall, onAway }) {
  return (
    <section>
      <h2>Visits of the day</h2>
      {visits.length === 0 ? (
        <p>There are no visits.</p>
      ) : (
        <>
          <table>
            <tbody>
              {visits.map((visit) => (
                <tr key={visit.id}>
                  <td>
                    {shortTime(visit.from)} to {shortTime(visit.to)}
                  </td>
                  <td>
                    <strong>{visit.patient}</strong> {visit.urgent && '(urgent)'}
                  </td>
                  <td>{visit.phone || 'No phone number'}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <p>
            <button onClick={() => void onAway()}>The doctor is away</button>
          </p>
        </>
      )}
      {toCall.length > 0 && (
        <>
          <p>The visits have been deleted. Call these patients:</p>
          <ul>
            {toCall.map((visit) => (
              <li key={visit.id}>
                {visit.patient}, {visit.phone}
              </li>
            ))}
          </ul>
        </>
      )}
    </section>
  )
}
