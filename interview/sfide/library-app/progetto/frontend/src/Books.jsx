import { api } from './api'
import { day } from './day'

const STATUS = { AVAILABLE: 'Available', ON_LOAN: 'On loan', RESERVED: 'On the pickup shelf' }

export function Books({ data, memberId, onMember, run }) {
  return (
    <main>
      <label>
        Member at the desk{' '}
        <select value={memberId} onChange={(e) => onMember(Number(e.target.value))}>
          {data.members.map((m) => (
            <option key={m.id} value={m.id}>
              {m.name}
            </option>
          ))}
        </select>
      </label>

      <table>
        <thead>
          <tr>
            <th>Book</th>
            <th>Status</th>
            <th>In line</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {data.books.map((book) => (
            <tr key={book.id}>
              <td>
                <strong>{book.title}</strong>
                <br />
                {book.author}
              </td>
              <td>
                {STATUS[book.status]}
                {book.borrower && (
                  <>
                    <br />
                    {book.borrower}, due {day(book.dueOn)}
                  </>
                )}
              </td>
              <td>{book.waiting || ''}</td>
              <td className="actions">
                {book.status === 'ON_LOAN' ? (
                  <button onClick={() => void run(() => api.returnBook(book.loanId))}>Return</button>
                ) : (
                  <button onClick={() => void run(() => api.borrow(book.id, memberId))}>Lend</button>
                )}
                {book.status !== 'AVAILABLE' && (
                  <button onClick={() => void run(() => api.joinLine(book.id, memberId))}>
                    Add to waiting list
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </main>
  )
}
