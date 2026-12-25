import { useState } from 'react'
import { today } from './format'

export function NewExpense({ members, onAdd }) {
  const [title, setTitle] = useState('')
  const [amount, setAmount] = useState('')
  const [day, setDay] = useState(today)
  const [payerId, setPayerId] = useState(members[0].id)
  const [out, setOut] = useState([])

  async function submit(e) {
    e.preventDefault()
    const sharedBy = members.map((member) => member.id).filter((id) => !out.includes(id))
    if (await onAdd({ title, day, amount: Math.round(amount * 100), payerId, sharedBy })) {
      setTitle('')
      setAmount('')
      setOut([])
    }
  }

  const toggle = (id) =>
    setOut(out.includes(id) ? out.filter((other) => other !== id) : [...out, id])

  return (
    <section>
      <h2>New expense</h2>
      <form onSubmit={(e) => void submit(e)}>
        <label>
          What for
          <input value={title} onChange={(e) => setTitle(e.target.value)} required />
        </label>
        <label>
          Euros
          <input
            type="number"
            min="0"
            step="0.01"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            required
          />
        </label>
        <label>
          Day
          <input type="date" value={day} onChange={(e) => setDay(e.target.value)} required />
        </label>
        <label>
          Paid by
          <select value={payerId} onChange={(e) => setPayerId(Number(e.target.value))}>
            {members.map((member) => (
              <option key={member.id} value={member.id}>
                {member.name}
              </option>
            ))}
          </select>
        </label>
        <fieldset>
          <legend>Shared by</legend>
          {members.map((member) => (
            <label key={member.id} className="check">
              <input
                type="checkbox"
                checked={!out.includes(member.id)}
                onChange={() => toggle(member.id)}
              />
              {member.name}
            </label>
          ))}
        </fieldset>
        <button>Add</button>
      </form>
    </section>
  )
}
