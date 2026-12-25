import { useState } from 'react'

export function Pantry({ items, ready, onAdd, onRemove }) {
  const [name, setName] = useState('')

  async function submit(e) {
    e.preventDefault()
    if (await onAdd(name)) setName('')
  }

  return (
    <section>
      <h2>At home</h2>
      <ul>
        {items.map((item) => (
          <li key={item.id}>
            {item.name}{' '}
            <button className="link" onClick={() => void onRemove(item.id)}>
              finished
            </button>
          </li>
        ))}
      </ul>
      <form onSubmit={(e) => void submit(e)}>
        <label>
          Ingredient
          <input value={name} onChange={(e) => setName(e.target.value)} required />
        </label>
        <button>Add</button>
      </form>

      <h3>You can cook now</h3>
      {ready.length === 0 && <p>Something is always missing.</p>}
      <ul>
        {ready.map((recipe) => (
          <li key={recipe.id}>{recipe.name}</li>
        ))}
      </ul>
    </section>
  )
}
