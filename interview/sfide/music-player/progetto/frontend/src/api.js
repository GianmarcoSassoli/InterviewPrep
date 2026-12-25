async function request(method, path, body) {
  const response = await fetch(`/api${path}`, {
    method,
    headers: body && { 'Content-Type': 'application/json' },
    body: body && JSON.stringify(body),
  }).catch(() => null)

  const text = response ? await response.text() : ''
  const data = text.startsWith('{') || text.startsWith('[') ? JSON.parse(text) : null
  if (response?.ok) return data
  if (data) throw new Error(data.message ?? 'Something went wrong in the backend. Look at its terminal.')
  throw new Error('The backend is not answering. Is it running on port 8095?')
}

export const api = {
  songs: () => request('GET', '/songs'),
  playlists: () => request('GET', '/playlists'),
  createPlaylist: (name) => request('POST', '/playlists', { name }),
  addSong: (playlistId, songId) => request('POST', `/playlists/${playlistId}/songs`, { songId }),
  moveSong: (playlistId, from, to) => request('PUT', `/playlists/${playlistId}/songs/${from}`, { to }),
  removeSong: (playlistId, place) => request('DELETE', `/playlists/${playlistId}/songs/${place}`),
  player: () => request('GET', '/player'),
  start: (playlist, shuffle) =>
    request('POST', `/player/start?${new URLSearchParams({ playlist, shuffle })}`),
  next: () => request('POST', '/player/next'),
  previous: () => request('POST', '/player/previous'),
  history: () => request('GET', '/history'),
}
