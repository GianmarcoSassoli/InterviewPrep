const format = new Intl.DateTimeFormat('en-GB', { day: 'numeric', month: 'long', timeZone: 'UTC' })

/** '2026-12-27' becomes '27 December'. */
export const day = (iso) => format.format(new Date(iso))
