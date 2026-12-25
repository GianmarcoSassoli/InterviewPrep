export function Standings({ standings }) {
  return (
    <section>
      <h2>Table</h2>
      <table className="numbers">
        <thead>
          <tr>
            <th></th>
            <th>Team</th>
            <th>Played</th>
            <th>Won</th>
            <th>Drawn</th>
            <th>Lost</th>
            <th>Goals</th>
            <th>Points</th>
          </tr>
        </thead>
        <tbody>
          {standings.map((line) => (
            <tr key={line.team}>
              <td>{line.position}</td>
              <td>
                <strong>{line.team}</strong>
              </td>
              <td>{line.played}</td>
              <td>{line.won}</td>
              <td>{line.drawn}</td>
              <td>{line.lost}</td>
              <td>
                {line.scored} : {line.conceded}
              </td>
              <td>
                <strong>{line.points}</strong>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
