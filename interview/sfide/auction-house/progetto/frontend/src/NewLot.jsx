import { useState } from 'react'

const EMPTY = { title: '', startPrice: 20, minutes: 60 }

export function NewLot({ onAdd }) {
  const [lot, setLot] = useState(EMPTY)
  const field = (label, name, type) => (
    <label>
      {label}
      <input
        type={type}
        value={lot[name]}
        onChange={(e) => setLot({ ...lot, [name]: e.target.value })}
        required
      />
    </label>
  )

  async function submit(e) {
    e.preventDefault()
    if (await onAdd(lot)) setLot(EMPTY)
  }

  return (
    <section>
      <h2>Sell something</h2>
      <form onSubmit={(e) => void submit(e)}>
        {field('What', 'title', 'text')}
        {field('Start price', 'startPrice', 'number')}
        {field('Minutes', 'minutes', 'number')}
        <button>Start the auction</button>
      </form>
    </section>
  )
}
