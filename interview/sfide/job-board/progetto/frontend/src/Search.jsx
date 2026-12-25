import { useEffect, useState } from 'react'
import { api } from './api'

export function Search({ onSearch }) {
  const [text, setText] = useState('')
  const [salary, setSalary] = useState(0)
  const [words, setWords] = useState([])

  useEffect(() => {
    let current = true
    const answer = text ? api.words(text) : Promise.resolve([])
    answer.then((found) => current && setWords(found)).catch(() => current && setWords([]))
    return () => {
      current = false
    }
  }, [text])

  function submit(e) {
    e.preventDefault()
    onSearch(text, salary || 0)
  }

  return (
    <section>
      <form onSubmit={submit}>
        <label>
          Job
          <input value={text} onChange={(e) => setText(e.target.value)} />
        </label>
        <label>
          Salary, at least
          <input
            type="number"
            min="0"
            step="1000"
            value={salary}
            onChange={(e) => setSalary(e.target.value)}
          />
        </label>
        <button>Search</button>
      </form>
      {words.length > 0 && (
        <p>
          Do you mean{' '}
          {words.map((word) => (
            <button key={word} className="link suggestion" onClick={() => setText(word)}>
              {word}
            </button>
          ))}
        </p>
      )}
    </section>
  )
}
