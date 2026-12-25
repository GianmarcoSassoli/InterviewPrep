/** Minutes since the entrance: '2026-12-24T09:40:00Z' becomes '3 h 5 min'. */
export function timeSince(enteredAt) {
  const minutes = Math.max(0, Math.floor((Date.now() - new Date(enteredAt)) / 60_000))
  const hours = Math.floor(minutes / 60)
  return hours > 0 ? `${hours} h ${minutes % 60} min` : `${minutes} min`
}

const money = new Intl.NumberFormat('en-IE', { style: 'currency', currency: 'EUR' })

export const euros = (price) => money.format(price)
