const short = new Intl.DateTimeFormat('en-GB', { weekday: 'short', day: 'numeric', month: 'short' })

/** '2027-03-01' becomes 'Mon 1 Mar'. */
export const shortDay = (day) => short.format(new Date(`${day}T00:00`))

export const today = () => new Date().toLocaleDateString('sv')
