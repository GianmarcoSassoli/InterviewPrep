import { useCallback } from 'react'
import { api } from './api'
import { Problem } from './Problem'
import { useBackend } from './useBackend'

/** How the season of one team is going. The matches are here to load it again when they change. */
export function Team({ id, matches }) {
  const load = useCallback(() => api.team(id), [id, matches])
  const { data: team, error, reload } = useBackend(load)

  return (
    <>
      <Problem error={error} onReload={reload} />
      {team && (
        <ul>
          <li>Matches played: {team.played}</li>
          <li>Goals in each match, on average: {team.goalsPerMatch.toFixed(2)}</li>
          <li>Longest run without a defeat: {team.longestUnbeatenRun}</li>
        </ul>
      )}
    </>
  )
}
