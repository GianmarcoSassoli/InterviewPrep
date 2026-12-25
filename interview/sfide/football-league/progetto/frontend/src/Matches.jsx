import { useState } from 'react'
import { shortDay, today } from './format'

export function Matches({ teams, matches, onResult, onPlan }) {
  return (
    <section>
      <h2>Matches</h2>
      <table>
        <tbody>
          {matches.map((match) => (
            <Match key={match.id} match={match} onResult={onResult} />
          ))}
        </tbody>
      </table>
      <NewMatch teams={teams} onPlan={onPlan} />
    </section>
  )
}

/** A match with its result. The result can always be corrected. */
function Match({ match, onResult }) {
  const [home, setHome] = useState(match.homeGoals ?? '')
  const [away, setAway] = useState(match.awayGoals ?? '')
  const goals = (value, onChange, name) => (
    <input
      type="number"
      min="0"
      aria-label={`Goals of the ${name}`}
      value={value}
      onChange={(e) => onChange(e.target.value)}
    />
  )

  return (
    <tr>
      <td>{shortDay(match.day)}</td>
      <td>
        <strong>{match.home}</strong> against <strong>{match.away}</strong>
      </td>
      <td className="actions">
        {goals(home, setHome, match.home)} {goals(away, setAway, match.away)}{' '}
        <button
          disabled={home === '' || away === ''}
          onClick={() => void onResult(match.id, { homeGoals: home, awayGoals: away })}
        >
          {match.homeGoals === null ? 'Save' : 'Correct'}
        </button>
      </td>
    </tr>
  )
}

function NewMatch({ teams, onPlan }) {
  const [homeId, setHomeId] = useState(teams[0].id)
  const [awayId, setAwayId] = useState(teams[1].id)
  const [day, setDay] = useState(today)
  const choice = (label, value, onChange) => (
    <label>
      {label}
      <select value={value} onChange={(e) => onChange(Number(e.target.value))}>
        {teams.map((team) => (
          <option key={team.id} value={team.id}>
            {team.name}
          </option>
        ))}
      </select>
    </label>
  )

  function submit(e) {
    e.preventDefault()
    void onPlan({ homeId, awayId, day })
  }

  return (
    <>
      <h3>New match</h3>
      <form onSubmit={submit}>
        {choice('At home', homeId, setHomeId)}
        {choice('Away', awayId, setAwayId)}
        <label>
          Day
          <input type="date" value={day} onChange={(e) => setDay(e.target.value)} required />
        </label>
        <button>Add</button>
      </form>
    </>
  )
}
