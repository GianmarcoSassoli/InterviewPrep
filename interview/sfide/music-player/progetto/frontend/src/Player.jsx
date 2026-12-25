export function Player({ player, onNext, onPrevious }) {
  return (
    <section className="player" aria-label="Player">
      {player ? (
        <p>
          <strong>{player.song.title}</strong>, {player.song.artist}
          <br />
          Song {player.number} of {player.songs}, {player.song.length}
        </p>
      ) : (
        <p>Nothing is playing. Choose a playlist.</p>
      )}
      <div>
        <button disabled={!player} onClick={() => void onPrevious()}>
          Back
        </button>{' '}
        <button disabled={!player} onClick={() => void onNext()}>
          Next
        </button>
      </div>
    </section>
  )
}
