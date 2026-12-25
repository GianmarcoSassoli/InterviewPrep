const short = new Intl.DateTimeFormat('en-GB', { weekday: 'short', day: 'numeric', month: 'short' })
const money = new Intl.NumberFormat('en-IE', { style: 'currency', currency: 'EUR' })

/** Days are texts like '2027-03-01', so they mean the same in every time zone. */
const toText = (date) => date.toLocaleDateString('sv')

export function tomorrow() {
  const date = new Date()
  date.setDate(date.getDate() + 1)
  return toText(date)
}

/** '2027-03-01' becomes 'Mon, 1 Mar'. */
export const shortDay = (day) => short.format(new Date(`${day}T00:00`))

/** '09:15:00' becomes '09:15'. */
export const shortTime = (time) => time.slice(0, 5)

export const euros = (amount) => money.format(amount)
