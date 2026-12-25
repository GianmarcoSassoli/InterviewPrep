import { useState } from 'react'

const EMPTY = { title: '', company: '', minSalary: 20000, maxSalary: 30000 }

export function NewAd({ onPublish }) {
  const [ad, setAd] = useState(EMPTY)
  const field = (label, name, type = 'text') => (
    <label>
      {label}
      <input
        type={type}
        value={ad[name]}
        onChange={(e) => setAd({ ...ad, [name]: e.target.value })}
        required
      />
    </label>
  )

  async function submit(e) {
    e.preventDefault()
    if (await onPublish(ad)) setAd(EMPTY)
  }

  return (
    <section>
      <h2>New ad</h2>
      <form onSubmit={(e) => void submit(e)}>
        {field('Title', 'title')}
        {field('Company', 'company')}
        {field('Salary from', 'minSalary', 'number')}
        {field('to', 'maxSalary', 'number')}
        <button>Publish</button>
      </form>
    </section>
  )
}
