import { useEffect, useState } from 'react'
import { api } from './api'
import { now, time } from './format'

export function Programme() {
  const [at, setAt] = useState(now)
  const [programme, setProgramme] = useState(null)

  useEffect(() => {
    let current = true
    api.programme(at).then(
      (answer) => current && setProgramme(answer),
      () => current && setProgramme(null),
    )
    return () => {
      current = false
    }
  }, [at])

  return (
    <section>
      <h2>Programme</h2>
      <label className="check">
        Who is on stage at
        <input
          type="datetime-local"
          value={at}
          onChange={(e) => e.target.value && setAt(e.target.value)}
        />
        {programme && <strong>{programme.onStage?.artist ?? 'Nobody'}</strong>}
      </label>
      <ul>
        {programme?.shows.map((show) => (
          <li key={show.id}>
            {time(show.startsAt)} to {time(show.endsAt)} {show.artist}
          </li>
        ))}
      </ul>
    </section>
  )
}
