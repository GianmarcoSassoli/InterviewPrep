import { useCallback, useState } from 'react'
import { api } from './api'
import { quantity } from './format'
import { Problem } from './Problem'
import { useBackend } from './useBackend'

/** One recipe, with the quantities for the people who eat. */
export function Recipe({ id, onCook, onClose }) {
  const [people, setPeople] = useState(4)
  const load = useCallback(() => api.recipe(id, people), [id, people])
  const { data: recipe, error, reload } = useBackend(load)

  return (
    <section className="open" aria-label="Open recipe">
      <Problem error={error} onReload={reload} />
      {recipe && (
        <>
          <h2>{recipe.name}</h2>
          <p>Ready in {recipe.minutes} minutes</p>
          <label className="check">
            People
            <input
              type="number"
              min="1"
              value={people}
              onChange={(e) => setPeople(Number(e.target.value))}
            />
          </label>
          <ul>
            {recipe.ingredients.map((ingredient) => (
              <li key={ingredient.name}>
                {ingredient.name}, {quantity(ingredient.quantity, ingredient.unit)}
              </li>
            ))}
          </ul>
          <button onClick={() => void onCook({ recipeId: id, people })}>Cook this week</button>{' '}
        </>
      )}
      <button onClick={onClose}>Close</button>
    </section>
  )
}
