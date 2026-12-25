import { useState } from 'react'
import { api } from './api'
import { shortTime } from './format'

export function NewVisit({ doctorId, day, onBook, onError }) {
  const [minutes, setMinutes] = useState(30)
  const [urgent, setUrgent] = useState(false)
  const [times, setTimes] = useState(null)
  const [patient, setPatient] = useState('')
  const [phone, setPhone] = useState('')

  async function search(e) {
    e.preventDefault()
    try {
      setTimes(await api.times(doctorId, day, minutes, urgent))
      onError('')
    } catch (problem) {
      onError(problem.message)
    }
  }

  async function book(time) {
    if (await onBook({ doctorId, day, time, minutes, urgent, patient, phone })) {
      setTimes(null)
      setPatient('')
      setPhone('')
    }
  }

  return (
    <section>
      <h2>New visit</h2>
      <form onSubmit={(e) => void search(e)}>
        <label>
          Length
          <select
            value={minutes}
            onChange={(e) => {
              setMinutes(Number(e.target.value))
              setTimes(null)
            }}
          >
            {[15, 30, 45, 60].map((length) => (
              <option key={length} value={length}>
                {length} minutes
              </option>
            ))}
          </select>
        </label>
        <label className="check">
          <input
            type="checkbox"
            checked={urgent}
            onChange={(e) => {
              setUrgent(e.target.checked)
              setTimes(null)
            }}
          />
          Urgent
        </label>
        <button>Find a time</button>
      </form>

      {times?.length === 0 && <p>There is no free time for this visit.</p>}
      {times?.length > 0 && (
        <>
          <div className="patient">
            <label>
              Patient
              <input value={patient} onChange={(e) => setPatient(e.target.value)} />
            </label>
            <label>
              Phone
              <input value={phone} onChange={(e) => setPhone(e.target.value)} />
            </label>
          </div>
          <p>Choose when the visit starts:</p>
          <div className="times">
            {times.map((time) => (
              <button key={time} onClick={() => void book(time)}>
                {shortTime(time)}
              </button>
            ))}
          </div>
        </>
      )}
    </section>
  )
}
