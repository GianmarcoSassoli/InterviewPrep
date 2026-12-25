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
  throw new Error('The backend is not answering. Is it running on port 8091?')
}

export const api = {
  pets: (species, size) => request('GET', `/pets?${new URLSearchParams({ species, size })}`),
  adopted: () => request('GET', '/pets/adopted'),
  adopt: (petId, person) => request('POST', `/pets/${petId}/adoption`, { person }),
  visits: () => request('GET', '/visits'),
  book: (visit) => request('POST', '/visits', visit),
  cancel: (visitId) => request('DELETE', `/visits/${visitId}`),
}
