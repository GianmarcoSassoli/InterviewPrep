import { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { Checks } from './Checks'
import { Jobs } from './Jobs'
import { NewJob } from './NewJob'
import { Shelf } from './Shelf'

export function App() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  const refresh = useCallback(async () => {
    try {
      const [board, parts] = await Promise.all([api.board(), api.parts()])
      setData({ board, parts })
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [])

  useEffect(() => {
    void refresh()
  }, [refresh])

  /** Runs an action and reloads everything from the backend. */
  async function run(action) {
    try {
      await action()
      await refresh()
      return true
    } catch (e) {
      setError(e.message)
      return false
    }
  }

  const cancel = (job) => (
    <button onClick={() => void run(() => api.cancel(job.id))}>Cancel</button>
  )

  return (
    <>
      <header>
        <h1>Repair Shop</h1>
      </header>

      {error && (
        <p className="error" role="alert">
          {error}{' '}
          <button className="link" onClick={() => void refresh()}>
            Reload
          </button>
        </p>
      )}

      {data && (
        <main>
          <Jobs title="To repair" jobs={data.board.waiting}>
            {(job) => (
              <>
                <button onClick={() => void run(() => api.start(job.id))}>Start</button> {cancel(job)}
              </>
            )}
          </Jobs>
          <Jobs title="On the bench" jobs={data.board.repairing}>
            {(job) => (
              <>
                <button onClick={() => void run(() => api.repaired(job.id))}>Repaired</button>{' '}
                {cancel(job)}
              </>
            )}
          </Jobs>
          <Checks
            jobs={data.board.checking}
            onCheck={(id, position, passed) => run(() => api.check(id, position, passed))}
          />
          <Jobs title="Ready" jobs={data.board.ready} />
          <NewJob parts={data.parts} onReceive={(job) => run(() => api.receive(job))} />
          <Shelf parts={data.parts} />
        </main>
      )}
    </>
  )
}
