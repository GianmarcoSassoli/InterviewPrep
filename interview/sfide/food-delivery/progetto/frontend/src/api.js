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
  throw new Error('The backend is not answering. Is it running on port 8093?')
}

export const api = {
  menu: () => request('GET', '/menu'),
  changePrice: (dishId, price) => request('PUT', `/menu/${dishId}/price`, { price }),
  couriers: () => request('GET', '/couriers'),
  town: () => request('GET', '/town'),
  orders: () => request('GET', '/orders'),
  order: (order) => request('POST', '/orders', order),
  deliver: (orderId) => request('POST', `/orders/${orderId}/delivery`),
  cancel: (orderId) => request('DELETE', `/orders/${orderId}`),
}
