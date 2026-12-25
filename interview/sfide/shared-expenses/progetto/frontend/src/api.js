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
  throw new Error('The backend is not answering. Is it running on port 8085?')
}

export const api = {
  trips: () => request('GET', '/trips'),
  trip: (id) => request('GET', `/trips/${id}`),
  addExpense: (tripId, expense) => request('POST', `/trips/${tripId}/expenses`, expense),
  pay: (tripId, transfer) => request('POST', `/trips/${tripId}/payments`, transfer),
  leave: (tripId, personId) => request('DELETE', `/trips/${tripId}/members/${personId}`),
}
