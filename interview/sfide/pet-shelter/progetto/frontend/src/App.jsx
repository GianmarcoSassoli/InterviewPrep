import { useCallback, useState } from 'react'
import { api } from './api'
import { word } from './format'
import { Pets } from './Pets'
import { Problem } from './Problem'
import { useBackend } from './useBackend'
import { Visits } from './Visits'

export function App() {
  const [species, setSpecies] = useState('')
  const [size, setSize] = useState('')
  const load = useCallback(async () => {
    const [pets, adopted, visits] = await Promise.all([
      api.pets(species, size),
      api.adopted(),
      api.visits(),
    ])
    return { pets, adopted, visits }
  }, [species, size])
  const { data, error, reload, run } = useBackend(load)

  return (
    <>
      <header>
        <h1>Pet Shelter</h1>
      </header>
      <Problem error={error} onReload={reload} />

      <form>
        <Choice label="Species" names={['DOG', 'CAT', 'RABBIT']} value={species} onChange={setSpecies} />
        <Choice label="Size" names={['SMALL', 'MEDIUM', 'LARGE']} value={size} onChange={setSize} />
      </form>

      {data && (
        <main>
          <Pets
            pets={data.pets}
            onAdopt={(id, person) => run(() => api.adopt(id, person))}
            onBook={(visit) => run(() => api.book(visit))}
          />
          <Visits visits={data.visits} onCancel={(id) => run(() => api.cancel(id))} />
          <section>
            <h2>They have a home</h2>
            {data.adopted.length === 0 && <p>Nobody yet.</p>}
            <ul>
              {data.adopted.map((pet) => (
                <li key={pet.id}>
                  {pet.name}, with {pet.adoptedBy}
                </li>
              ))}
            </ul>
          </section>
        </main>
      )}
    </>
  )
}

function Choice({ label, names, value, onChange }) {
  return (
    <label>
      {label}
      <select value={value} onChange={(e) => onChange(e.target.value)}>
        <option value="">Any</option>
        {names.map((name) => (
          <option key={name} value={name}>
            {word(name)}
          </option>
        ))}
      </select>
    </label>
  )
}
