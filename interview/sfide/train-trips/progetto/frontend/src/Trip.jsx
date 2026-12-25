import { moment } from './format'

export function Trip({ trains, trip, search, onSearch }) {
  const stations = [...new Set(trains.flatMap((train) => train.stations))].sort()
  const station = (label, name) => (
    <label>
      {label}
      <select value={search[name]} onChange={(e) => onSearch({ ...search, [name]: e.target.value })}>
        {stations.map((name) => (
          <option key={name}>{name}</option>
        ))}
      </select>
    </label>
  )

  return (
    <section>
      <h2>Where do you go?</h2>
      <form>
        {station('From', 'from')}
        {station('To', 'to')}
        <label>
          You are in the station at
          <input
            type="datetime-local"
            value={search.at}
            onChange={(e) => e.target.value && onSearch({ ...search, at: e.target.value })}
          />
        </label>
      </form>
      <h3>The trip that arrives first</h3>
      {trip.legs.length === 0 && <p>There is no way to get there.</p>}
      <ol>
        {trip.legs.map((leg) => (
          <li key={`${leg.train} ${leg.departure}`}>
            <strong>{leg.train}</strong> from {leg.from} ({moment(leg.departure)}) to {leg.to} (
            {moment(leg.arrival)})
          </li>
        ))}
      </ol>
    </section>
  )
}
