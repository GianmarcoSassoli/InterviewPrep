import { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { Day } from './Day'
import { today } from './format'
import { NewMeeting } from './NewMeeting'
import { OpenDay } from './OpenDay'
import { Series } from './Series'
import { Waiting } from './Waiting'

export function App() {
  const [day, setDay] = useState(today)
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  const refresh = useCallback(async () => {
    try {
      const [calendar, series, requests, openDay] = await Promise.all([
        api.day(day),
        api.series(),
        api.requests(),
        api.openDay(),
      ])
      setData({ calendar, series, requests, openDay })
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [day])

  useEffect(() => {
    void refresh()
  }, [refresh])

  /** Runs an action and reloads everything from the backend. */
  async function run(action) {
    let problem = ''
    try {
      await action()
    } catch (e) {
      problem = e.message
    }
    await refresh()
    if (problem) setError(problem)
    return !problem
  }

  return (
    <>
      <header>
        <h1>Meeting Rooms</h1>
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
          <Day calendar={data.calendar} onCancel={(id) => run(() => api.cancel(id))} />
          <NewMeeting
            rooms={data.calendar.rooms}
            onBook={(meeting) => run(() => api.book({ ...meeting, day }))}
            onAsk={(meeting) => run(() => api.ask({ ...meeting, day }))}
          />
          <Waiting requests={data.requests} onRaise={(id) => run(() => api.raise(id))} />
          <Series list={data.series} onStop={(series) => run(() => api.stop(series))} />
          <OpenDay openDay={data.openDay} />
        </main>
      )}
    </>
  )
}
