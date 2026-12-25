import { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { Bookings } from './Bookings'
import { Calendar } from './Calendar'
import { NewBooking } from './NewBooking'

export function App() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  const refresh = useCallback(async () => {
    try {
      const [calendar, bookings] = await Promise.all([api.calendar(), api.bookings()])
      setData({ calendar, bookings })
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [])

  useEffect(() => {
    void refresh()
  }, [refresh])

  /** Runs an action and reloads everything from the backend. */
  async function run(action) {
    try {
      await action()
      await refresh()
      return true
    } catch (e) {
      setError(e.message)
      return false
    }
  }

  return (
    <>
      <header>
        <h1>Guesthouse</h1>
      </header>

      {error && (
        <p className="error" role="alert">
          {error}{' '}
          <button className="link" onClick={() => void refresh()}>
            Reload
          </button>
        </p>
      )}

      {data && (
        <main>
          <NewBooking onBook={(booking) => run(() => api.book(booking))} onError={setError} />
          <Calendar rooms={data.calendar} />
          <Bookings
            bookings={data.bookings}
            onChangeDates={(id, arrival, departure) => run(() => api.changeDates(id, arrival, departure))}
            onCancel={(id) => run(() => api.cancel(id))}
          />
        </main>
      )}
    </>
  )
}
