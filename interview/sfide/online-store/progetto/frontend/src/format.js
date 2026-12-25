const money = new Intl.NumberFormat('en-IE', { style: 'currency', currency: 'EUR' })
const moment = new Intl.DateTimeFormat('en-GB', {
  day: 'numeric',
  month: 'short',
  hour: '2-digit',
  minute: '2-digit',
})

export const euros = (cents) => money.format(cents / 100)

export const when = (createdAt) => moment.format(new Date(createdAt))
