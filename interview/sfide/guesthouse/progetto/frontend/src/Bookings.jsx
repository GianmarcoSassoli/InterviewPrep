import { addDays, euros, shortDay } from './format'

export function Bookings({ bookings, onChangeDates, onCancel }) {
  return (
    <section>
      <h2>Bookings</h2>
      {bookings.length === 0 ? (
        <p>There are no bookings.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Guest</th>
              <th>Room</th>
              <th>Arrival</th>
              <th>Departure</th>
              <th>Nights</th>
              <th>Price</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {bookings.map((booking) => (
              <tr key={booking.id}>
                <td>
                  <strong>{booking.guest}</strong>
                </td>
                <td>{booking.room}</td>
                <td>{shortDay(booking.arrival)}</td>
                <td>{shortDay(booking.departure)}</td>
                <td>{booking.nights}</td>
                <td>{euros(booking.price)}</td>
                <td className="actions">
                  <button
                    onClick={() =>
                      void onChangeDates(booking.id, booking.arrival, addDays(booking.departure, 1))
                    }
                  >
                    One more night
                  </button>{' '}
                  <button onClick={() => void onCancel(booking.id)}>Cancel</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
