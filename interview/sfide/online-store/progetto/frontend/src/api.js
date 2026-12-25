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
  throw new Error('The backend is not answering. Is it running on port 8087?')
}

const cartOf = (customer) => `/customers/${encodeURIComponent(customer)}/cart`

export const api = {
  products: () => request('GET', '/products'),
  bestSellers: () => request('GET', '/products/best-sellers'),
  changePrice: (productId, price) => request('PUT', `/products/${productId}/price`, { price }),
  cart: (customer, coupon) =>
    request('GET', `${cartOf(customer)}?coupon=${encodeURIComponent(coupon)}`),
  addToCart: (customer, productId) =>
    request('POST', cartOf(customer), { productId, quantity: 1 }),
  removeFromCart: (customer, productId) =>
    request('DELETE', `${cartOf(customer)}/${productId}`),
  pay: (customer, coupon, card) =>
    request('POST', `/customers/${encodeURIComponent(customer)}/orders`, { coupon, card }),
  orders: () => request('GET', '/orders'),
  stocks: () => request('GET', '/stocks'),
  deliver: (stockId, pieces) => request('POST', `/stocks/${stockId}/deliveries?pieces=${pieces}`),
}
