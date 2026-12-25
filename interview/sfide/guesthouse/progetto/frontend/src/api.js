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
  throw new Error('The backend is not answering. Is it running on port 8083?')
}

export const api = {
  calendar: () => request('GET', '/rooms/calendar'),
  bookings: () => request('GET', '/bookings'),
  offers: ({ arrival, departure, people }) =>
    request('GET', `/rooms/offers?arrival=${arrival}&departure=${departure}&people=${people}`),
  book: (booking) => request('POST', '/bookings', booking),
  changeDates: (id, arrival, departure) =>
    request('PUT', `/bookings/${id}/dates`, { arrival, departure }),
  cancel: (id) => request('DELETE', `/bookings/${id}`),
}
