import { useState } from 'react'

export function Playlist({ playlist, songs, onPlay, onAdd, onMove, onRemove }) {
  const [songId, setSongId] = useState(songs[0]?.id)
  const last = playlist.songs.length - 1

  function submit(e) {
    e.preventDefault()
    void onAdd(songId)
  }

  return (
    <section>
      <h2>
        {playlist.name}, {playlist.length}
      </h2>
      <p>
        <button onClick={() => void onPlay(false)}>Play</button>{' '}
        <button onClick={() => void onPlay(true)}>Shuffle</button>
      </p>
      <table>
        <tbody>
          {playlist.songs.map((song, place) => (
            <tr key={place}>
              <td>{place + 1}</td>
              <td>
                <strong>{song.title}</strong>, {song.artist}
              </td>
              <td>{song.length}</td>
              <td className="actions">
                <button disabled={place === 0} onClick={() => void onMove(place, 0)}>
                  To the top
                </button>{' '}
                <button disabled={place === last} onClick={() => void onMove(place, place + 1)}>
                  Down
                </button>{' '}
                <button onClick={() => void onRemove(place)}>Remove</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <form onSubmit={submit}>
        <label>
          Add a song
          <select value={songId} onChange={(e) => setSongId(Number(e.target.value))}>
            {songs.map((song) => (
              <option key={song.id} value={song.id}>
                {song.title}, {song.artist}
              </option>
            ))}
          </select>
        </label>
        <button>Add</button>
      </form>
    </section>
  )
}
