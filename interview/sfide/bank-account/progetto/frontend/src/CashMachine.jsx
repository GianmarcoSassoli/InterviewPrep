import { useState } from 'react'

export function CashMachine({ onWithdraw }) {
  const [amount, setAmount] = useState(100)
  const [notes, setNotes] = useState(null)

  async function submit(e) {
    e.preventDefault()
    setNotes(await onWithdraw(amount))
  }

  return (
    <section>
      <h2>Cash machine</h2>
      <form onSubmit={(e) => void submit(e)}>
        <label>
          Amount
          <input
            type="number"
            min="10"
            max="500"
            step="10"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            required
          />
        </label>
        <button>Take the money</button>
      </form>
      {notes && <p role="status">Here are your notes: {notes.join(', ')}</p>}
    </section>
  )
}
