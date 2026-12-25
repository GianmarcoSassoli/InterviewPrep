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
  throw new Error('The backend is not answering. Is it running on port 8097?')
}

export const api = {
  members: () => request('GET', '/members'),
  lots: () => request('GET', '/lots'),
  activity: () => request('GET', '/activity'),
  addLot: (lot) => request('POST', '/lots', lot),
  bid: (lotId, memberId, max) => request('POST', `/lots/${lotId}/bids`, { memberId, max }),
  close: () => request('POST', '/closing'),
}
