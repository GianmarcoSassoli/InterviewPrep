const short = new Intl.DateTimeFormat('en-GB', { weekday: 'short', day: 'numeric', month: 'short' })

export const tomorrow = () => {
  const date = new Date()
  date.setDate(date.getDate() + 1)
  return date.toLocaleDateString('sv')
}

/** '2027-03-01' becomes 'Mon 1 Mar'. */
export const shortDay = (day) => short.format(new Date(`${day}T00:00`))

/** '2027-03-01T08:20:00' becomes 'Mon 1 Mar, 08:20'. */
export const moment = (at) => `${shortDay(at.slice(0, 10))}, ${at.slice(11, 16)}`
