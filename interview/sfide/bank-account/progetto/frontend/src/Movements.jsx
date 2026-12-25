import { date, money } from './format'

export function Movements({ movements, doublePayments }) {
  return (
    <section>
      <h2>Movements</h2>
      {doublePayments.map((payment) => (
        <p key={`${payment.recipient} ${payment.secondDay}`} className="error">
          Is this a mistake? You paid {money(payment.amount)} to {payment.recipient} on{' '}
          {date(payment.firstDay)} and again on {date(payment.secondDay)}.
        </p>
      ))}
      <table className="money">
        <thead>
          <tr>
            <th>Day</th>
            <th>What</th>
            <th>Amount</th>
            <th>Balance after</th>
          </tr>
        </thead>
        <tbody>
          {movements.map((movement) => (
            <tr key={movement.id}>
              <td>{date(movement.day)}</td>
              <td>{movement.description}</td>
              <td>{money(movement.amount)}</td>
              <td>{money(movement.balance)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
