import { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { Door } from './Door'
import { today } from './format'
import { Guests } from './Guests'
import { Programme } from './Programme'
import { Seats } from './Seats'

export function App() {
  const [day, setDay] = useState(today)
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  const refresh = useCallback(async () => {
    try {
      const [hall, night, seats] = await Promise.all([api.hall(), api.day(day), api.seats()])
      setData({ hall, night, seats })
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [day])

  useEffect(() => {
    void refresh()
  }, [refresh])

  /** Runs an action and reloads everything from the backend. It gives back the answer, or nothing. */
  async function run(action) {
    let answer
    let problem = ''
    try {
      answer = (await action()) ?? true
    } catch (e) {
      problem = e.message
    }
    await refresh()
    if (problem) setError(problem)
    return answer
  }

  return (
    <>
      <header>
        <h1>Event Entry</h1>
        {data && (
          <span>
            Inside now: <strong>{data.hall.inside}</strong> of {data.hall.places}
          </span>
        )}
        <label className="check">
          Day
          <input
            type="date"
            value={day}
            onChange={(e) => e.target.value && setDay(e.target.value)}
          />
        </label>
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
          <Door
            night={data.night}
            onEnter={(entry) => run(() => api.enter(entry))}
            onLeave={(id) => run(() => api.leave(id))}
          />
          <Seats seats={data.seats} onSeat={(group) => run(() => api.seat(group))} />
          <Programme />
          <Guests onAdd={(list) => run(() => api.addGuests({ day, list }))} />
        </main>
      )}
    </>
  )
}
