import { useState } from 'react'
import { shortDay, tomorrow, word } from './format'

export function Pets({ pets, onAdopt, onBook }) {
  const [chosen, setChosen] = useState(null)

  return (
    <section>
      <h2>Looking for a home</h2>
      {pets.length === 0 && <p>No pet like this at the moment.</p>}
      <table>
        <tbody>
          {pets.map((pet) => (
            <tr key={pet.id}>
              <td>
                <strong>{pet.name}</strong>
              </td>
              <td>
                {word(pet.species)}, {pet.size.toLowerCase()}
              </td>
              <td>{pet.age}</td>
              <td>here since {shortDay(pet.arrivedOn)}</td>
              <td className="actions">
                <button onClick={() => setChosen(pet)}>Choose</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {chosen && (
        <Person
          key={chosen.id}
          pet={chosen}
          onAdopt={onAdopt}
          onBook={onBook}
          onDone={() => setChosen(null)}
        />
      )}
    </section>
  )
}

/** Books a visit to a pet, or gives it a home. */
function Person({ pet, onAdopt, onBook, onDone }) {
  const [person, setPerson] = useState('')
  const [day, setDay] = useState(tomorrow)

  async function submit(e) {
    e.preventDefault()
    const adoption = e.nativeEvent.submitter?.value === 'adopt'
    const done = adoption
      ? await onAdopt(pet.id, person)
      : await onBook({ petId: pet.id, visitor: person, day })
    if (done) onDone()
  }

  return (
    <form className="chosen" onSubmit={(e) => void submit(e)}>
      <label>
        Who wants to meet {pet.name}?
        <input value={person} onChange={(e) => setPerson(e.target.value)} required />
      </label>
      <label>
        Day of the visit
        <input type="date" value={day} onChange={(e) => setDay(e.target.value)} required />
      </label>
      <button value="visit">Book the visit</button>
      <button value="adopt">Adopt now</button>
    </form>
  )
}
