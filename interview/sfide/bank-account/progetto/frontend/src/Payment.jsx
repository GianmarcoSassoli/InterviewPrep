import { useState } from 'react'

const EMPTY = { recipient: '', amount: '' }

export function Payment({ onPay }) {
  const [payment, setPayment] = useState(EMPTY)

  async function submit(e) {
    e.preventDefault()
    if (await onPay(payment)) setPayment(EMPTY)
  }

  return (
    <section>
      <h2>Pay</h2>
      <form onSubmit={(e) => void submit(e)}>
        <label>
          Who
          <input
            value={payment.recipient}
            onChange={(e) => setPayment({ ...payment, recipient: e.target.value })}
            required
          />
        </label>
        <label>
          Euros
          <input
            type="number"
            min="0.01"
            step="0.01"
            value={payment.amount}
            onChange={(e) => setPayment({ ...payment, amount: e.target.value })}
            required
          />
        </label>
        <button>Pay</button>
      </form>
    </section>
  )
}
