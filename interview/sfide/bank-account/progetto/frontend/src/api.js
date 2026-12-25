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
  throw new Error('The backend is not answering. Is it running on port 8096?')
}

export const api = {
  accounts: () => request('GET', '/accounts'),
  movements: (id) => request('GET', `/accounts/${id}/movements`),
  doublePayments: (id) => request('GET', `/accounts/${id}/double-payments`),
  standingOrders: (id) => request('GET', `/accounts/${id}/standing-orders`),
  pay: (id, payment) => request('POST', `/accounts/${id}/payments`, payment),
  withdraw: (id, amount) => request('POST', `/accounts/${id}/cash`, { amount }),
  addStandingOrder: (id, order) => request('POST', `/accounts/${id}/standing-orders`, order),
}
