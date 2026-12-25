const money = new Intl.NumberFormat('en-IE', { style: 'currency', currency: 'EUR' })

export const euros = (cents) => money.format(cents / 100)

/** 'PHONE' becomes 'Phone'. */
export const word = (name) => name[0] + name.slice(1).toLowerCase()
