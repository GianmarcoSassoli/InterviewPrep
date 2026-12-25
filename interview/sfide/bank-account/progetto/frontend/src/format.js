const euro = new Intl.NumberFormat('en-IE', { style: 'currency', currency: 'EUR' })
const long = new Intl.DateTimeFormat('en-GB', { day: 'numeric', month: 'short', year: 'numeric' })

export const money = (amount) => euro.format(amount)

/** '2027-03-01' becomes '1 Mar 2027'. */
export const date = (day) => long.format(new Date(`${day}T00:00`))

export const today = () => new Date().toLocaleDateString('sv')
