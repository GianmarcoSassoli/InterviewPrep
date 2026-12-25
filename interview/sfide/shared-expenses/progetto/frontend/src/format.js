const short = new Intl.DateTimeFormat('en-GB', { weekday: 'short', day: 'numeric', month: 'short' })
const money = new Intl.NumberFormat('en-IE', { style: 'currency', currency: 'EUR' })

export const today = () => new Date().toLocaleDateString('sv')

/** '2027-03-01' becomes 'Mon, 1 Mar'. */
export const shortDay = (day) => short.format(new Date(`${day}T00:00`))

export const euros = (cents) => money.format(cents / 100)
