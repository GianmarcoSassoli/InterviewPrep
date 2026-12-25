import { range } from './format'

export function OpenDay({ openDay }) {
  return (
    <section>
      <h2>Open day</h2>
      <div className="columns">
        <Talks title="Proposed talks" talks={openDay.proposed} />
        <Talks title="Programme" talks={openDay.programme} />
      </div>
    </section>
  )
}

function Talks({ title, talks }) {
  return (
    <div>
      <h3>{title}</h3>
      <ul>
        {talks.map((talk) => (
          <li key={talk.id}>
            {range(talk.startsAt, talk.endsAt)} {talk.title}, {talk.speaker}
          </li>
        ))}
      </ul>
    </div>
  )
}
