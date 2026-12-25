import { useCallback, useState } from 'react'
import { api } from './api'
import { word } from './format'
import { Problem } from './Problem'
import { useBackend } from './useBackend'

const IN_PROGRESS = ['RECEIVED', 'INTERVIEW', 'OFFER']

/** The people who want one job. */
export function Candidates({ ad }) {
  const [name, setName] = useState('')
  const load = useCallback(() => api.applications(ad.id), [ad.id])
  const { data, error, reload, run } = useBackend(load)

  async function submit(e) {
    e.preventDefault()
    if (await run(() => api.apply(ad.id, name))) setName('')
  }

  return (
    <section>
      <h2>
        Candidates, {ad.title}
        {ad.closed && ' (closed)'}
      </h2>
      <Problem error={error} onReload={reload} />
      {data?.length === 0 && <p>Nobody has applied yet.</p>}
      <table>
        <tbody>
          {data?.map((application) => (
            <tr key={application.id}>
              <td>
                <strong>{application.candidate}</strong>
              </td>
              <td>{word(application.stage)}</td>
              <td className="actions">
                {IN_PROGRESS.includes(application.stage) && (
                  <>
                    <button onClick={() => void run(() => api.moveOn(application.id))}>
                      Next stage
                    </button>{' '}
                    <button onClick={() => void run(() => api.reject(application.id))}>Reject</button>
                  </>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <form onSubmit={(e) => void submit(e)}>
        <label>
          New candidate
          <input value={name} onChange={(e) => setName(e.target.value)} required />
        </label>
        <button>Add</button>
      </form>
    </section>
  )
}
