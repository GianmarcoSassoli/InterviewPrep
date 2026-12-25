import { useState } from 'react'
import { api } from './api'
import { History } from './History'
import { Player } from './Player'
import { Playlist } from './Playlist'
import { Problem } from './Problem'
import { useBackend } from './useBackend'

async function load() {
  const [songs, playlists, player, history] = await Promise.all([
    api.songs(),
    api.playlists(),
    api.player(),
    api.history(),
  ])
  return { songs, playlists, player, history }
}

export function App() {
  const { data, error, reload, run } = useBackend(load)
  const [name, setName] = useState('')

  async function create(e) {
    e.preventDefault()
    if (await run(() => api.createPlaylist(name))) setName('')
  }

  return (
    <>
      <header>
        <h1>Music Player</h1>
      </header>
      <Problem error={error} onReload={reload} />

      {data && (
        <main>
          <Player
            player={data.player}
            onNext={() => run(api.next)}
            onPrevious={() => run(api.previous)}
          />
          {data.playlists.map((playlist) => (
            <Playlist
              key={playlist.id}
              playlist={playlist}
              songs={data.songs}
              onPlay={(shuffle) => run(() => api.start(playlist.id, shuffle))}
              onAdd={(songId) => run(() => api.addSong(playlist.id, songId))}
              onMove={(from, to) => run(() => api.moveSong(playlist.id, from, to))}
              onRemove={(place) => run(() => api.removeSong(playlist.id, place))}
            />
          ))}
          <section>
            <h2>New playlist</h2>
            <form onSubmit={(e) => void create(e)}>
              <label>
                Name
                <input value={name} onChange={(e) => setName(e.target.value)} required />
              </label>
              <button>Create</button>
            </form>
          </section>
          <History history={data.history} />
        </main>
      )}
    </>
  )
}
