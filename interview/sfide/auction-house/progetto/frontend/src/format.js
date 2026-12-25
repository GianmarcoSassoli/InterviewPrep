const euro = new Intl.NumberFormat('en-IE', { style: 'currency', currency: 'EUR' })
const clock = new Intl.DateTimeFormat('en-GB', { hour: '2-digit', minute: '2-digit' })

export const money = (amount) => euro.format(amount)

export const time = (moment) => clock.format(new Date(moment))
