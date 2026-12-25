import { range, shortDay } from './format'

export function Day({ calendar, onCancel }) {
  return (
    <section>
      <h2>{shortDay(calendar.day)}</h2>
      <table>
        <tbody>
          {calendar.rooms.map((room) => (
            <tr key={room.id}>
              <th>
                {room.name}, {room.seats} seats
              </th>
              <td>
                {room.meetings.length === 0 && 'Free all day'}
                {room.meetings.map((meeting) => (
                  <div key={meeting.id} className="meeting">
                    <span>
                      {range(meeting.from, meeting.to)} <strong>{meeting.title}</strong>,{' '}
                      {meeting.organiser}, {meeting.people} people
                    </span>
                    <button onClick={() => void onCancel(meeting.id)}>Cancel</button>
                  </div>
                ))}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <p>
        Rooms needed at the busiest moment: <strong>{calendar.roomsNeeded}</strong>
      </p>
    </section>
  )
}
