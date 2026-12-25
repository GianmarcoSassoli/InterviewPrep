import { useState } from 'react'
import { tomorrow } from './format'

export function Delays({ trains, onReport }) {
  const [trainId, setTrainId] = useState(trains[0]?.id)
  const [station, setStation] = useState(trains[0]?.stations[0])
  const [day, setDay] = useState(tomorrow)
  const [minutes, setMinutes] = useState(15)
  const train = trains.find(({ id }) => id === trainId)

  function choose(id) {
    setTrainId(id)
    setStation(trains.find((other) => other.id === id).stations[0])
  }

  function submit(e) {
    e.preventDefault()
    void onReport({ trainId, day, station, minutes })
  }

  return (
    <section>
      <h2>A train is late</h2>
      <form onSubmit={submit}>
        <label>
          Train
          <select value={trainId} onChange={(e) => choose(Number(e.target.value))}>
            {trains.map(({ id, name }) => (
              <option key={id} value={id}>
                {name}
              </option>
            ))}
          </select>
        </label>
        <label>
          Started on
          <input type="date" value={day} onChange={(e) => setDay(e.target.value)} required />
        </label>
        <label>
          From this station on
          <select value={station} onChange={(e) => setStation(e.target.value)}>
            {train?.stations.map((name) => (
              <option key={name}>{name}</option>
            ))}
          </select>
        </label>
        <label>
          Minutes
          <input
            type="number"
            min="0"
            value={minutes}
            onChange={(e) => setMinutes(e.target.value)}
            required
          />
        </label>
        <button>Write the delay</button>
      </form>
    </section>
  )
}
