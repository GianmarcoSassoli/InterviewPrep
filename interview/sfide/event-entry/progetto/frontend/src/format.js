const short = new Intl.DateTimeFormat('en-GB', { weekday: 'long', day: 'numeric', month: 'long' })

/** From a date to '2027-07-02T21:30', on the clock of the festival. */
const toText = (date) => date.toLocaleString('sv').replace(' ', 'T').slice(0, 16)

export const now = () => toText(new Date())

/** The day of the festival: until 6 in the morning it is still the day before. */
export const today = () => {
  const date = new Date()
  date.setHours(date.getHours() - 6)
  return toText(date).slice(0, 10)
}

/** '2027-07-02' becomes 'Friday 2 July'. */
export const longDay = (day) => short.format(new Date(`${day}T00:00`))

/** '2027-07-02T21:30:00' becomes '21:30'. */
export const time = (moment) => moment.slice(11, 16)
