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
  throw new Error('The backend is not answering. Is it running on port 8082?')
}

/** "me" is the id of the person who is using the application. */
export const api = {
  people: () => request('GET', '/people'),
  chats: (me) => request('GET', `/chats?me=${me}`),
  writeTo: (me, personId) => request('POST', `/chats?me=${me}`, { personId }),
  conversation: (me, chatId) => request('GET', `/chats/${chatId}/messages?me=${me}`),
  markAsRead: (me, chatId) => request('POST', `/chats/${chatId}/read?me=${me}`),
  send: (me, chatId, text) => request('POST', `/chats/${chatId}/messages?me=${me}`, { text }),
  search: (me, text) => request('GET', `/messages?me=${me}&text=${encodeURIComponent(text)}`),
}
