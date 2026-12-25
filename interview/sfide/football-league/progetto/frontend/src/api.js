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
  throw new Error('The backend is not answering. Is it running on port 8092?')
}

export const api = {
  standings: () => request('GET', '/standings'),
  teams: () => request('GET', '/teams'),
  team: (id) => request('GET', `/teams/${id}`),
  matches: () => request('GET', '/matches'),
  plan: (match) => request('POST', '/matches', match),
  setResult: (matchId, result) => request('PUT', `/matches/${matchId}/result`, result),
}
