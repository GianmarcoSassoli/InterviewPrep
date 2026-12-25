import { api } from './api'
import { day } from './day'

export function WaitingList({ holds, run }) {
  const books = new Map()
  for (const hold of holds) {
    books.set(hold.bookId, [...(books.get(hold.bookId) ?? []), hold])
  }
  if (books.size === 0) return <main>Nobody is waiting for a book.</main>

  return (
    <main>
      {[...books.values()].map((line) => (
        <section key={line[0].bookId}>
          <h2>{line[0].bookTitle}</h2>
          <table>
            <tbody>
              {line.map((hold) => (
                <tr key={hold.id}>
                  <td>{hold.memberName}</td>
                  <td>
                    {hold.ready ? (
                      <strong className="ready">Ready, keep until {day(hold.pickupBy)}</strong>
                    ) : (
                      `Number ${hold.position} in line`
                    )}
                  </td>
                  <td className="actions">
                    {hold.ready && (
                      <button onClick={() => void run(() => api.borrow(hold.bookId, hold.memberId))}>
                        Hand over
                      </button>
                    )}
                    <button onClick={() => void run(() => api.leaveLine(hold.id))}>Remove</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      ))}
    </main>
  )
}
