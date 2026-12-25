const euro = new Intl.NumberFormat('en-IE', { style: 'currency', currency: 'EUR' })

export const money = (amount) => euro.format(amount)

/** 'PLACED' becomes 'Placed'. */
export const word = (name) => name[0] + name.slice(1).toLowerCase()
