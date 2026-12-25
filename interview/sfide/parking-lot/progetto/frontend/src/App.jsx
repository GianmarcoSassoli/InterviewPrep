import { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { Entrance } from './Entrance'
import { euros } from './format'
import { SpotMap } from './SpotMap'
import { Vehicles } from './Vehicles'

export function App() {
  const [data, setData] = useState(null)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const refresh = useCallback(async () => {
    try {
      const [spots, stays] = await Promise.all([api.spots(), api.stays()])
      setData({ spots, stays })
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [])

  useEffect(() => {
    void refresh()
  }, [refresh])

  /** Runs an action, reloads everything from the backend and tells the attendant what to do. */
  async function run(action, describe) {
    setMessage('')
    try {
      const result = await action()
      await refresh()
      setMessage(describe(result))
      return true
    } catch (e) {
      setError(e.message)
      return false
    }
  }

  const enter = (plate, kind, resident) =>
    run(
      () => api.enter(plate, kind, resident),
      (stay) => `Send ${stay.plate} to spot ${stay.spot}.`,
    )
  const leave = (stayId) =>
    run(
      () => api.leave(stayId),
      (stay) =>
        stay.price > 0 ? `${stay.plate} pays ${euros(stay.price)}.` : `${stay.plate} has nothing to pay.`,
    )

  return (
    <>
      <header>
        <h1>Parking Lot</h1>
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
          <Entrance onEnter={enter} />
          <p className="message" role="status">
            {message}
          </p>
          <SpotMap spots={data.spots} />
          <Vehicles stays={data.stays} onLeave={leave} />
        </main>
      )}
    </>
  )
}
