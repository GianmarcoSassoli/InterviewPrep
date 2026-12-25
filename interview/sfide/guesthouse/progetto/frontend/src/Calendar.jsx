import { shortDay } from './format'

/** Who sleeps where in the next two weeks. */
export function Calendar({ rooms }) {
  return (
    <section>
      <h2>Calendar</h2>
      <div className="wide">
        <table className="calendar">
          <thead>
            <tr>
              <th>Room</th>
              {rooms[0]?.nights.map((night) => (
                <th key={night.date}>{shortDay(night.date)}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {rooms.map((room) => (
              <tr key={room.room}>
                <th>{room.room}</th>
                {room.nights.map((night) => (
                  <td key={night.date} className={night.guests.length > 0 ? 'taken' : ''}>
                    {night.guests.map((guest) => (
                      <div key={guest}>{guest}</div>
                    ))}
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}
