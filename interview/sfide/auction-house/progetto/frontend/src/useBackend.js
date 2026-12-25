import { useCallback, useEffect, useState } from 'react'

/** Loads the data of the page, and loads it again after every action. */
export function useBackend(load) {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  const reload = useCallback(async () => {
    try {
      setData(await load())
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [load])

  useEffect(() => {
    void reload()
  }, [reload])

  /** Runs an action. It gives back the answer of the backend, or null if it went wrong. */
  async function run(action) {
    let answer = null
    let problem = ''
    try {
      answer = (await action()) ?? true
    } catch (e) {
      problem = e.message
    }
    await reload()
    if (problem) setError(problem)
    return answer
  }

  return { data, error, reload, run }
}
