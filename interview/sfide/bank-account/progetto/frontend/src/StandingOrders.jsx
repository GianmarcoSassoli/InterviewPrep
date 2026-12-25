import { useState } from 'react'
import { date, money, today } from './format'

const EMPTY = { recipient: '', amount: '', firstDay: today() }

export function StandingOrders({ orders, onAdd }) {
  const [order, setOrder] = useState(EMPTY)
  const field = (label, name, type) => (
    <label>
      {label}
      <input
        type={type}
        value={order[name]}
        onChange={(e) => setOrder({ ...order, [name]: e.target.value })}
        required
      />
    </label>
  )

  async function submit(e) {
    e.preventDefault()
    if (await onAdd(order)) setOrder(EMPTY)
  }

  return (
    <section>
      <h2>Every month</h2>
      {orders.length === 0 && <p>No monthly payments.</p>}
      <ul>
        {orders.map((item) => (
          <li key={item.id}>
            <strong>{item.recipient}</strong>, {money(item.amount)}. Next days:{' '}
            {item.nextDays.map(date).join(', ')}
          </li>
        ))}
      </ul>
      <form onSubmit={(e) => void submit(e)}>
        {field('Pay every month', 'recipient', 'text')}
        {field('How much', 'amount', 'number')}
        {field('First day', 'firstDay', 'date')}
        <button>Add</button>
      </form>
    </section>
  )
}
