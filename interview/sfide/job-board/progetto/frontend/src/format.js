const short = new Intl.DateTimeFormat('en-GB', { day: 'numeric', month: 'short' })
const euro = new Intl.NumberFormat('en-IE')

/** '2027-03-01' becomes '1 Mar'. */
export const shortDay = (day) => short.format(new Date(`${day}T00:00`))

/** From 28000 and 34000 to '28,000 to 34,000 euros'. */
export const salary = (min, max) => `${euro.format(min)} to ${euro.format(max)} euros`

/** 'RECEIVED' becomes 'Received'. */
export const word = (name) => name[0] + name.slice(1).toLowerCase()
