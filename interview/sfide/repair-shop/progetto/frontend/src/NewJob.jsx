import { useState } from 'react'
import { word } from './format'

const EMPTY = {
  customer: '',
  device: 'PHONE',
  problem: '',
  urgency: 'NORMAL',
  quantity: 1,
  extraCheck: '',
}

export function NewJob({ parts, onReceive }) {
  const [job, setJob] = useState({ ...EMPTY, partId: parts[0].id })
  const field = (name) => ({
    value: job[name],
    onChange: (e) => setJob({ ...job, [name]: e.target.value }),
  })

  async function submit(e) {
    e.preventDefault()
    if (await onReceive(job)) setJob({ ...EMPTY, partId: parts[0].id })
  }

  return (
    <section>
      <h2>New job</h2>
      <form onSubmit={(e) => void submit(e)}>
        <label>
          Customer
          <input {...field('customer')} required />
        </label>
        <label>
          Device
          <select {...field('device')}>
            {['PHONE', 'TABLET', 'LAPTOP'].map((device) => (
              <option key={device} value={device}>
                {word(device)}
              </option>
            ))}
          </select>
        </label>
        <label>
          Problem
          <input {...field('problem')} required />
        </label>
        <label>
          Urgency
          <select {...field('urgency')}>
            {['NORMAL', 'FAST', 'EXPRESS'].map((urgency) => (
              <option key={urgency} value={urgency}>
                {word(urgency)}
              </option>
            ))}
          </select>
        </label>
        <label>
          Spare part
          <select {...field('partId')}>
            {parts.map((part) => (
              <option key={part.id} value={part.id}>
                {part.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          How many
          <input type="number" min="1" {...field('quantity')} required />
        </label>
        <label>
          Extra check (optional)
          <input {...field('extraCheck')} />
        </label>
        <button>Add to the queue</button>
      </form>
    </section>
  )
}
