import { useState } from 'react'
import { api } from './api'
import { addDays, euros, today } from './format'

export function NewBooking({ onBook, onError }) {
  const [request, setRequest] = useState({
    arrival: addDays(today(), 1),
    departure: addDays(today(), 3),
    people: 2,
  })
  const [offers, setOffers] = useState(null)
  const [guest, setGuest] = useState('')

  function change(field, value) {
    setRequest({ ...request, [field]: value })
    setOffers(null)
  }

  async function search(e) {
    e.preventDefault()
    try {
      setOffers(await api.offers(request))
      onError('')
    } catch (problem) {
      onError(problem.message)
    }
  }

  async function book(roomId) {
    if (await onBook({ ...request, roomId, guest })) {
      setOffers(null)
      setGuest('')
    }
  }

  return (
    <section>
      <h2>New booking</h2>
      <form onSubmit={(e) => void search(e)}>
        <label>
          Arrival
          <input
            type="date"
            value={request.arrival}
            onChange={(e) => change('arrival', e.target.value)}
            required
          />
        </label>
        <label>
          Departure
          <input
            type="date"
            value={request.departure}
            onChange={(e) => change('departure', e.target.value)}
            required
          />
        </label>
        <label>
          People
          <input
            type="number"
            min="1"
            max="5"
            value={request.people}
            onChange={(e) => change('people', e.target.value)}
            required
          />
        </label>
        <button>Find a room</button>
      </form>

      {offers?.length === 0 && <p>There is no free room for these dates.</p>}
      {offers?.length > 0 && (
        <div className="offers">
          <label>
            Name of the guest
            <input value={guest} onChange={(e) => setGuest(e.target.value)} />
          </label>
          <table>
            <tbody>
              {offers.map((offer) => (
                <tr key={offer.roomId}>
                  <td>
                    <strong>{offer.room}</strong>, {offer.beds} beds
                  </td>
                  <td>{euros(offer.price)}</td>
                  <td className="actions">
                    <button disabled={!guest.trim()} onClick={() => void book(offer.roomId)}>
                      Book {offer.room}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
