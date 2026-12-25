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
  throw new Error('The backend is not answering. Is it running on port 8098?')
}

const query = (values) => new URLSearchParams(values).toString()

export const api = {
  trains: () => request('GET', '/trains'),
  trip: (from, to, at) => request('GET', `/trip?${query({ from, to, at })}`),
  directTrains: (from, to, day) => request('GET', `/direct-trains?${query({ from, to, day })}`),
  tickets: () => request('GET', '/tickets'),
  buy: (ticket) => request('POST', '/tickets', ticket),
  giveBack: (ticketId) => request('DELETE', `/tickets/${ticketId}`),
  reportDelay: (delay) => request('POST', '/delays', delay),
}
