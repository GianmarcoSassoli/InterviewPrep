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
  throw new Error('The backend is not answering. Is it running on port 8086?')
}

export const api = {
  board: () => request('GET', '/jobs'),
  parts: () => request('GET', '/parts'),
  receive: (job) => request('POST', '/jobs', job),
  start: (id) => request('POST', `/jobs/${id}/start`),
  repaired: (id) => request('POST', `/jobs/${id}/repaired`),
  check: (id, position, passed) =>
    request('POST', `/jobs/${id}/checks/${position}?passed=${passed}`),
  cancel: (id) => request('POST', `/jobs/${id}/cancel`),
}
