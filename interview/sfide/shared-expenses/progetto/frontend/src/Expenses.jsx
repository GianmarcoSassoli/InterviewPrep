import { euros, shortDay } from './format'

export function Expenses({ expenses }) {
  return (
    <section>
      <h2>Expenses</h2>
      {expenses.length === 0 ? (
        <p>There are no expenses yet.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Day</th>
              <th>What for</th>
              <th>Paid by</th>
              <th>Shared by</th>
              <th>Amount</th>
            </tr>
          </thead>
          <tbody>
            {expenses.map((expense) => (
              <tr key={expense.id}>
                <td>{shortDay(expense.day)}</td>
                <td>{expense.title}</td>
                <td>{expense.payer}</td>
                <td>{expense.sharedBy.join(', ')}</td>
                <td>{euros(expense.amount)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
