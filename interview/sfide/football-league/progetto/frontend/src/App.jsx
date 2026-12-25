import { useState } from 'react'
import { api } from './api'
import { Matches } from './Matches'
import { Problem } from './Problem'
import { Standings } from './Standings'
import { Team } from './Team'
import { useBackend } from './useBackend'

async function load() {
  const [standings, teams, matches] = await Promise.all([
    api.standings(),
    api.teams(),
    api.matches(),
  ])
  return { standings, teams, matches }
}

export function App() {
  const { data, error, reload, run } = useBackend(load)
  const [team, setTeam] = useState('')

  return (
    <>
      <header>
        <h1>Football League</h1>
      </header>
      <Problem error={error} onReload={reload} />

      {data && (
        <main>
          <Standings standings={data.standings} />
          <section>
            <h2>One team</h2>
            <label className="check">
              Team
              <select value={team} onChange={(e) => setTeam(e.target.value)}>
                <option value="">Choose</option>
                {data.teams.map(({ id, name }) => (
                  <option key={id} value={id}>
                    {name}
                  </option>
                ))}
              </select>
            </label>
            {team && <Team key={team} id={team} matches={data.matches} />}
          </section>
          <Matches
            teams={data.teams}
            matches={data.matches}
            onResult={(id, result) => run(() => api.setResult(id, result))}
            onPlan={(match) => run(() => api.plan(match))}
          />
        </main>
      )}
    </>
  )
}
