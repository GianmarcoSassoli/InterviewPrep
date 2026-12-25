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
  throw new Error('The backend is not answering. Is it running on port 8090?')
}

export const api = {
  recipes: () => request('GET', '/recipes'),
  ready: () => request('GET', '/recipes/ready'),
  recipe: (id, people) => request('GET', `/recipes/${id}?people=${people}`),
  meals: () => request('GET', '/meals'),
  addMeal: (meal) => request('POST', '/meals', meal),
  removeMeal: (id) => request('DELETE', `/meals/${id}`),
  shoppingList: () => request('GET', '/shopping-list'),
  pantry: () => request('GET', '/pantry'),
  addToPantry: (item) => request('POST', '/pantry', item),
  removeFromPantry: (id) => request('DELETE', `/pantry/${id}`),
}
