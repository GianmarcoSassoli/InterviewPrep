const time = new Intl.DateTimeFormat('en-GB', { hour: '2-digit', minute: '2-digit' })
const day = new Intl.DateTimeFormat('en-GB', { day: 'numeric', month: 'short' })

/** '09:40' for the messages of today, '23 Dec 09:40' for the others. */
export function when(sentAt) {
  const date = new Date(sentAt)
  const today = date.toDateString() === new Date().toDateString()
  return today ? time.format(date) : `${day.format(date)} ${time.format(date)}`
}
