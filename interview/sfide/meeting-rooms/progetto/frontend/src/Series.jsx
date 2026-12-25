import { range, shortDay } from './format'

export function Series({ list, onStop }) {
  return (
    <section>
      <h2>Weekly meetings</h2>
      {list.length === 0 && <p>There are none.</p>}
      {list.map(({ series, title, meetings }) => (
        <details key={series}>
          <summary>
            {title}, {meetings[0].room}, {meetings.length} meetings
          </summary>
          <p>
            <button onClick={() => void onStop(series)}>Stop from now on</button>
          </p>
          <ul>
            {meetings.map((meeting) => (
              <li key={meeting.id}>
                {shortDay(meeting.day)}, {range(meeting.from, meeting.to)}
              </li>
            ))}
          </ul>
        </details>
      ))}
    </section>
  )
}
