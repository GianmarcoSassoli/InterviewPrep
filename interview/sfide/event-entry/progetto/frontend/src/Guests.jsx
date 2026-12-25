import { useState } from 'react'

export function Guests({ onAdd }) {
  const [list, setList] = useState('')
  const [answer, setAnswer] = useState(null)

  async function submit(e) {
    e.preventDefault()
    const added = await onAdd(list)
    setAnswer(added ?? null)
    if (added) setList(added.wrongLines.join('\n'))
  }

  return (
    <section>
      <h2>Guest list of this day</h2>
      <form onSubmit={(e) => void submit(e)}>
        <label>
          One guest for each line, with the number of people
          <textarea
            rows="5"
            placeholder={'Ada Rossi, 2\nLeo Marin, 1'}
            value={list}
            onChange={(e) => setList(e.target.value)}
            required
          />
        </label>
        <button>Make the tickets</button>
      </form>
      {answer && (
        <p role="status">
          New tickets: <strong>{answer.newTickets}</strong>.{' '}
          {answer.wrongLines.length > 0 && 'The lines still in the box are wrong.'}
        </p>
      )}
    </section>
  )
}
