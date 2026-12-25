const short = new Intl.DateTimeFormat('en-GB', { weekday: 'short', day: 'numeric', month: 'short' })
const money = new Intl.NumberFormat('en-IE', { style: 'currency', currency: 'EUR' })

/** Days are texts like '2027-03-01', so they mean the same in every time zone. */
const toDate = (day) => new Date(`${day}T00:00`)

export function addDays(day, howMany) {
  const date = toDate(day)
  date.setDate(date.getDate() + howMany)
  return date.toLocaleDateString('sv')
}

export const today = () => new Date().toLocaleDateString('sv')

/** '2027-03-01' becomes 'Mon, 1 Mar'. */
export const shortDay = (day) => short.format(toDate(day))

export const euros = (cents) => money.format(cents / 100)
