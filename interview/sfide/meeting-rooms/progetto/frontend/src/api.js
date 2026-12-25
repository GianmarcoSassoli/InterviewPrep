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
  throw new Error('The backend is not answering. Is it running on port 8088?')
}

export const api = {
  day: (day) => request('GET', `/days/${day}`),
  book: (meeting) => request('POST', '/meetings', meeting),
  cancel: (meetingId) => request('DELETE', `/meetings/${meetingId}`),
  series: () => request('GET', '/series'),
  stop: (series) => request('DELETE', `/series/${series}`),
  requests: () => request('GET', '/requests'),
  ask: (meeting) => request('POST', '/requests', meeting),
  raise: (requestId) => request('POST', `/requests/${requestId}/raise`),
  openDay: () => request('GET', '/open-day'),
}
