const short = new Intl.DateTimeFormat('en-GB', { weekday: 'short', day: 'numeric', month: 'short' })

export const today = () => new Date().toLocaleDateString('sv')

/** '2027-03-01' becomes 'Mon, 1 Mar'. */
export const shortDay = (day) => short.format(new Date(`${day}T00:00`))

/** From '09:15:00' and '10:00:00' to '09:15 to 10:00'. */
export const range = (from, to) => `${from.slice(0, 5)} to ${to.slice(0, 5)}`

/** 'HIGH' becomes 'High'. */
export const word = (name) => name[0] + name.slice(1).toLowerCase()
