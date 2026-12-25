import { euros, word } from './format'

/** A list of jobs. The children say which buttons each job has. */
export function Jobs({ title, jobs, children }) {
  return (
    <section>
      <h2>{title}</h2>
      {jobs.length === 0 ? (
        <p>Nothing here.</p>
      ) : (
        <table>
          <tbody>
            {jobs.map((job) => (
              <tr key={job.id}>
                <td>{job.id}</td>
                <td>
                  <strong>{job.customer}</strong>, {word(job.device).toLowerCase()}
                </td>
                <td>{job.problem}</td>
                <td>{word(job.urgency)}</td>
                <td>{euros(job.price)}</td>
                <td className="actions">{children?.(job)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
