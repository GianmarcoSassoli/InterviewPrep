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
  throw new Error('The backend is not answering. Is it running on port 8089?')
}

export const api = {
  hall: () => request('GET', '/hall'),
  day: (day) => request('GET', `/days/${day}`),
  enter: (entry) => request('POST', '/entries', entry),
  leave: (entryId) => request('POST', `/entries/${entryId}/exit`),
  seats: () => request('GET', '/seats'),
  seat: (group) => request('POST', '/seats', group),
  addGuests: (guests) => request('POST', '/guests', guests),
  programme: (at) => request('GET', `/programme?at=${at}`),
}
