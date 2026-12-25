import { time } from './format'

export function Activity({ activity }) {
  return (
    <section>
      <h2>Last offers</h2>
      <ul>
        {activity.map(({ lot, member, at }) => (
          <li key={`${lot} ${member} ${at}`}>
            {time(at)} {member}, {lot}
          </li>
        ))}
      </ul>
    </section>
  )
}
