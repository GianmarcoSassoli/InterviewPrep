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
  throw new Error('The backend is not answering. Is it running on port 8084?')
}

export const api = {
  doctors: () => request('GET', '/doctors'),
  day: (doctorId, day) => request('GET', `/doctors/${doctorId}/days/${day}`),
  away: (doctorId, day) => request('DELETE', `/doctors/${doctorId}/days/${day}`),
  times: (doctorId, day, minutes, urgent) =>
    request('GET', `/doctors/${doctorId}/days/${day}/times?minutes=${minutes}&urgent=${urgent}`),
  book: (visit) => request('POST', '/visits', visit),
  bills: () => request('GET', '/bills'),
  pay: (visitId, amount) => request('POST', `/bills/${visitId}/payments`, { amount }),
}
