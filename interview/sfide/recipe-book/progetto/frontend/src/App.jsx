import { useState } from 'react'
import { api } from './api'
import { Pantry } from './Pantry'
import { Problem } from './Problem'
import { Recipe } from './Recipe'
import { useBackend } from './useBackend'
import { Week } from './Week'

async function load() {
  const [recipes, ready, meals, shopping, pantry] = await Promise.all([
    api.recipes(),
    api.ready(),
    api.meals(),
    api.shoppingList(),
    api.pantry(),
  ])
  return { recipes, ready, meals, shopping, pantry }
}

export function App() {
  const { data, error, reload, run } = useBackend(load)
  const [open, setOpen] = useState(null)

  return (
    <>
      <header>
        <h1>Recipe Book</h1>
      </header>
      <Problem error={error} onReload={reload} />

      {data && (
        <main>
          <section>
            <h2>Recipes</h2>
            <ul>
              {data.recipes.map((recipe) => (
                <li key={recipe.id}>
                  <button className="link" onClick={() => setOpen(recipe.id)}>
                    {recipe.name}
                  </button>
                </li>
              ))}
            </ul>
          </section>
          {open && (
            <Recipe
              key={open}
              id={open}
              onCook={(meal) => run(() => api.addMeal(meal))}
              onClose={() => setOpen(null)}
            />
          )}
          <Week
            meals={data.meals}
            shopping={data.shopping}
            onRemove={(id) => run(() => api.removeMeal(id))}
          />
          <Pantry
            items={data.pantry}
            ready={data.ready}
            onAdd={(name) => run(() => api.addToPantry({ name }))}
            onRemove={(id) => run(() => api.removeFromPantry(id))}
          />
        </main>
      )}
    </>
  )
}
