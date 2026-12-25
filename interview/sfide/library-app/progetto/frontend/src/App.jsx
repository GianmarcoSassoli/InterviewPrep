import { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { Books } from './Books'
import { WaitingList } from './WaitingList'

export function App() {
  const [page, setPage] = useState('books')
  const [data, setData] = useState(null)
  const [memberId, setMemberId] = useState(null)
  const [error, setError] = useState('')

  const refresh = useCallback(async () => {
    try {
      const [books, members, holds] = await Promise.all([api.books(), api.members(), api.holds()])
      setData({ books, members, holds })
      setMemberId((current) => current ?? members[0]?.id)
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [])

  useEffect(() => {
    void refresh()
  }, [refresh])

  /** Runs an action, then reloads everything from the backend. */
  async function run(action) {
    try {
      await action()
      await refresh()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <>
      <header>
        <h1>Library desk</h1>
        <nav>
          <button className={page === 'books' ? 'current' : ''} onClick={() => setPage('books')}>
            Books
          </button>
          <button className={page === 'holds' ? 'current' : ''} onClick={() => setPage('holds')}>
            Waiting list
          </button>
        </nav>
      </header>

      {error && (
        <p className="error" role="alert">
          {error}{' '}
          <button className="link" onClick={() => void refresh()}>
            Reload
          </button>
        </p>
      )}

      {data && page === 'books' && (
        <Books data={data} memberId={memberId} onMember={setMemberId} run={run} />
      )}
      {data && page === 'holds' && <WaitingList holds={data.holds} run={run} />}
    </>
  )
}
