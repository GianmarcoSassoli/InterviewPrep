import { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { Expenses } from './Expenses'
import { Members } from './Members'
import { NewExpense } from './NewExpense'
import { SettleUp } from './SettleUp'

export function App() {
  const [trips, setTrips] = useState([])
  const [tripId, setTripId] = useState(null)
  const [trip, setTrip] = useState(null)
  const [error, setError] = useState('')

  const refresh = useCallback(async () => {
    try {
      const all = await api.trips()
      const chosen = tripId ?? all[0].id
      setTrip(await api.trip(chosen))
      setTrips(all)
      setTripId(chosen)
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [tripId])

  useEffect(() => {
    void refresh()
  }, [refresh])

  /** Runs an action and reloads the trip from the backend. */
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
        <h1>Shared Expenses</h1>
        {trip && (
          <label className="check">
            Trip
            <select value={tripId} onChange={(e) => setTripId(Number(e.target.value))}>
              {trips.map(({ id, name }) => (
                <option key={id} value={id}>
                  {name}
                </option>
              ))}
            </select>
          </label>
        )}
      </header>

      {error && (
        <p className="error" role="alert">
          {error}{' '}
          <button className="link" onClick={() => void refresh()}>
            Reload
          </button>
        </p>
      )}

      {trip && (
        <main>
          <Members members={trip.members} onLeave={(id) => run(() => api.leave(trip.id, id))} />
          <SettleUp
            transfers={trip.transfers}
            members={trip.members}
            onPay={(transfer) => run(() => api.pay(trip.id, transfer))}
          />
          <NewExpense
            key={trip.id}
            members={trip.members}
            onAdd={(expense) => run(() => api.addExpense(trip.id, expense))}
          />
          <Expenses expenses={trip.expenses} />
        </main>
      )}
    </>
  )
}
