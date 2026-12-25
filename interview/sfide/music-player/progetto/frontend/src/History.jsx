export function History({ history }) {
  return (
    <section>
      <h2>History</h2>
      <div className="columns">
        <div>
          <h3>Played recently</h3>
          <ol>
            {history.recent.map((song) => (
              <li key={song.id}>
                {song.title}, {song.artist}
              </li>
            ))}
          </ol>
          {history.recent.length === 0 && <p>Nothing yet.</p>}
        </div>
        <div>
          <h3>Most played</h3>
          <ol>
            {history.mostPlayed.map((song) => (
              <li key={`${song.title} ${song.artist}`}>
                {song.title}, {song.artist}, {song.plays} times
              </li>
            ))}
          </ol>
        </div>
      </div>
    </section>
  )
}
