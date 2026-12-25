import { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { Bills } from './Bills'
import { Day } from './Day'
import { tomorrow } from './format'
import { NewVisit } from './NewVisit'

export function App() {
  const [doctors, setDoctors] = useState([])
  const [doctorId, setDoctorId] = useState(null)
  const [day, setDay] = useState(tomorrow)
  const [visits, setVisits] = useState([])
  const [bills, setBills] = useState([])
  const [toCall, setToCall] = useState([])
  const [error, setError] = useState('')

  const refresh = useCallback(async () => {
    try {
      const everybody = await api.doctors()
      const chosen = doctorId ?? everybody[0].id
      setVisits(await api.day(chosen, day))
      setBills(await api.bills())
      setDoctors(everybody)
      setDoctorId(chosen)
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [doctorId, day])

  useEffect(() => {
    void refresh()
  }, [refresh])

  /** Runs an action and reloads everything from the backend. */
  async function run(action) {
    try {
      const result = await action()
      await refresh()
      return result
    } catch (e) {
      setError(e.message)
      return null
    }
  }

  async function away() {
    const removed = await run(() => api.away(doctorId, day))
    if (removed) setToCall(removed)
  }

  function show(change) {
    setToCall([])
    change()
  }

  return (
    <>
      <header>
        <h1>Clinic</h1>
        {doctorId && (
          <div className="choice">
            <label>
              Doctor
              <select
                value={doctorId}
                onChange={(e) => show(() => setDoctorId(Number(e.target.value)))}
              >
                {doctors.map((doctor) => (
                  <option key={doctor.id} value={doctor.id}>
                    {doctor.name}
                  </option>
                ))}
              </select>
            </label>
            <label>
              Day
              <input
                type="date"
                value={day}
                onChange={(e) => e.target.value && show(() => setDay(e.target.value))}
              />
            </label>
          </div>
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

      {doctorId && (
        <main>
          <Day visits={visits} toCall={toCall} onAway={away} />
          <NewVisit
            key={`${doctorId} ${day}`}
            doctorId={doctorId}
            day={day}
            onBook={(visit) => run(() => api.book(visit))}
            onError={setError}
          />
          <Bills bills={bills} onPay={(visitId, amount) => run(() => api.pay(visitId, amount))} />
        </main>
      )}
    </>
  )
}
