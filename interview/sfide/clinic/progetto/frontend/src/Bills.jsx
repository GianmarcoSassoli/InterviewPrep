import { useState } from 'react'
import { euros, shortDay } from './format'

export function Bills({ bills, onPay }) {
  return (
    <section>
      <h2>To pay</h2>
      {bills.length === 0 ? (
        <p>Everybody has paid.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Patient</th>
              <th>Visit</th>
              <th>Price</th>
              <th>Left to pay</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {bills.map((bill) => (
              <Bill key={`${bill.id} ${bill.due}`} bill={bill} onPay={onPay} />
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}

function Bill({ bill, onPay }) {
  const [amount, setAmount] = useState(bill.due)

  return (
    <tr>
      <td>
        <strong>{bill.patient}</strong>
      </td>
      <td>
        {bill.doctor}, {shortDay(bill.day)}
      </td>
      <td>{euros(bill.price)}</td>
      <td>{euros(bill.due)}</td>
      <td className="actions">
        <input
          type="number"
          step="0.01"
          aria-label={`Amount paid by ${bill.patient}`}
          value={amount}
          onChange={(e) => setAmount(e.target.value)}
        />{' '}
        <button onClick={() => void onPay(bill.id, Number(amount))}>Pay</button>
      </td>
    </tr>
  )
}
