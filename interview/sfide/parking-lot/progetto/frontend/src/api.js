async function request(method, path, body) {
  const response = await fetch(`/api${path}`, {
    method,
    headers: body && { 'Content-Type': 'application/json' },
    body: body && JSON.stringify(body),
  }).catch(() => null)

  const text = response ? await response.text() : ''
  const data = text.startsWith('{') || text.startsWith('[') ? JSON.parse(text) : null
  if (response?.ok) return data
  throw new Error(data?.message ?? 'The backend is not answering. Is it running on port 8081?')
}

export const api = {
  spots: () => request('GET', '/spots'),
  stays: () => request('GET', '/stays'),
  enter: (plate, kind, resident) => request('POST', '/stays', { plate, kind, resident }),
  leave: (stayId) => request('POST', `/stays/${stayId}/exit`),
}
