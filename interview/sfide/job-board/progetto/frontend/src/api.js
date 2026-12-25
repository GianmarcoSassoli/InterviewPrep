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
  throw new Error('The backend is not answering. Is it running on port 8094?')
}

export const api = {
  ads: (text, salary, page) => request('GET', `/ads?${new URLSearchParams({ text, salary, page })}`),
  words: (text) => request('GET', `/ads/words?${new URLSearchParams({ text })}`),
  publish: (ad) => request('POST', '/ads', ad),
  close: (adId) => request('DELETE', `/ads/${adId}`),
  applications: (adId) => request('GET', `/ads/${adId}/applications`),
  apply: (adId, candidate) => request('POST', `/ads/${adId}/applications`, { candidate }),
  moveOn: (id) => request('POST', `/applications/${id}/next-stage`),
  reject: (id) => request('POST', `/applications/${id}/rejection`),
}
