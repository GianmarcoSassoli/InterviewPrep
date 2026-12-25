/** From 1000 and 'g' to '1000 g'. */
export const quantity = (amount, unit) => `${Number(amount.toFixed(1))} ${unit}`.trim()
