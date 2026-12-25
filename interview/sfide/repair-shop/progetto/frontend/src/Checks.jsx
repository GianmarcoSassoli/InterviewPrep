import { word } from './format'

export function Checks({ jobs, onCheck }) {
  return (
    <section>
      <h2>Final checks</h2>
      {jobs.length === 0 && <p>Nothing here.</p>}
      {jobs.map((job) => (
        <div key={job.id} className="checks">
          <p>
            {job.id} <strong>{job.customer}</strong>, {word(job.device).toLowerCase()}
          </p>
          <ul>
            {job.checks.map((check, position) => (
              <li key={check.title}>
                {check.title}{' '}
                {check.result === 'TO_DO' ? (
                  <>
                    <button onClick={() => void onCheck(job.id, position, true)}>Yes</button>{' '}
                    <button onClick={() => void onCheck(job.id, position, false)}>No</button>
                  </>
                ) : (
                  <strong>{check.result === 'PASSED' ? 'yes' : 'no'}</strong>
                )}
              </li>
            ))}
          </ul>
        </div>
      ))}
    </section>
  )
}
