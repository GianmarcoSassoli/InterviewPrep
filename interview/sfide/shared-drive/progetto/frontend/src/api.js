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
  throw new Error('The backend is not answering. Is it running on port 8099?')
}

/** "me" is the id of the person who is using the application. */
export const api = {
  people: () => request('GET', '/people'),
  space: () => request('GET', '/space'),
  folders: () => request('GET', '/folders'),
  open: (me, folder) => request('GET', `/folders/open?me=${me}${folder ? `&folder=${folder}` : ''}`),
  createFolder: (me, folder) => request('POST', `/folders?me=${me}`, folder),
  moveFolder: (me, id, parentId) => request('PUT', `/folders/${id}/parent?me=${me}`, { parentId }),
  trash: () => request('GET', '/folders/trash'),
  moveToTrash: (me, id) => request('DELETE', `/folders/${id}?me=${me}`),
  restore: (me, id) => request('POST', `/folders/${id}/restore?me=${me}`),
  upload: (me, file) => request('POST', `/files?me=${me}`, file),
  versions: (id) => request('GET', `/files/${id}/versions`),
  saveAgain: (me, id, bytes) => request('POST', `/files/${id}/versions?me=${me}`, { bytes }),
  search: (text) => request('GET', `/files/search?text=${encodeURIComponent(text)}`),
  commonFolder: (first, second) =>
    request('GET', `/files/common-folder?first=${first}&second=${second}`),
}
