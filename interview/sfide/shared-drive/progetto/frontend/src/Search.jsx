import { useState } from 'react'
import { api } from './api'
import { Problem } from './Problem'

/** Finds files by name. With two of them, it tells which folder to share. */
export function Search() {
  const [text, setText] = useState('')
  const [found, setFound] = useState(null)
  const [chosen, setChosen] = useState([])
  const [common, setCommon] = useState(null)
  const [error, setError] = useState('')

  async function search(e) {
    e?.preventDefault()
    try {
      setFound(await api.search(text))
      setChosen([])
      setCommon(null)
      setError('')
    } catch (problem) {
      setError(problem.message)
    }
  }

  async function choose(id) {
    const now = chosen.includes(id) ? chosen.filter((other) => other !== id) : [...chosen, id]
    setChosen(now)
    setCommon(null)
    if (now.length !== 2) return
    try {
      setCommon(await api.commonFolder(...now))
    } catch (problem) {
      setError(problem.message)
    }
  }

  return (
    <section>
      <h2>Search</h2>
      <Problem error={error} onReload={search} />
      <form onSubmit={(e) => void search(e)}>
        <label>
          Name of the file
          <input value={text} onChange={(e) => setText(e.target.value)} />
        </label>
        <button>Search</button>
      </form>
      {found?.length === 0 && <p>Nothing found.</p>}
      {found?.map((file) => (
        <label key={file.id} className="check">
          <input
            type="checkbox"
            checked={chosen.includes(file.id)}
            onChange={() => void choose(file.id)}
          />
          {file.name}, in {file.folder}
        </label>
      ))}
      {found?.length > 1 && !common && <p>Choose two files to know which folder to share.</p>}
      {common && (
        <p role="status">
          The smallest folder with both files is <strong>{common.name}</strong>
        </p>
      )}
    </section>
  )
}
