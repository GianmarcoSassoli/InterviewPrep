async function request(method, path, body) {
  const response = await fetch(`/api${path}`, {
    method,
    headers: body && { 'Content-Type': 'application/json' },
    body: body && JSON.stringify(body),
  }).catch(() => null)

  const text = response ? await response.text() : ''
  const data = text.startsWith('{') || text.startsWith('[') ? JSON.parse(text) : null
  if (response?.ok) return data
  throw new Error(data?.message ?? 'The backend is not answering. Is it running on port 8080?')
}

export const api = {
  books: () => request('GET', '/books'),
  members: () => request('GET', '/members'),
  holds: () => request('GET', '/holds'),
  borrow: (bookId, memberId) => request('POST', '/loans', { bookId, memberId }),
  returnBook: (loanId) => request('POST', `/loans/${loanId}/return`),
  joinLine: (bookId, memberId) => request('POST', '/holds', { bookId, memberId }),
  leaveLine: (holdId) => request('DELETE', `/holds/${holdId}`),
}
