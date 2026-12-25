import { salary, shortDay } from './format'

export function Ads({ found, onPage, onChoose, onClose }) {
  return (
    <section>
      <h2>Ads</h2>
      {found.ads.length === 0 && <p>No ads here.</p>}
      <table>
        <tbody>
          {found.ads.map((ad) => (
            <tr key={ad.id}>
              <td>{shortDay(ad.publishedOn)}</td>
              <td>
                <strong>{ad.title}</strong>, {ad.company}
              </td>
              <td>{salary(ad.minSalary, ad.maxSalary)}</td>
              <td className="actions">
                <button onClick={() => onChoose(ad)}>Candidates</button>{' '}
                <button onClick={() => void onClose(ad)}>Close</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <p>
        <button disabled={found.page === 1} onClick={() => onPage(found.page - 1)}>
          Newer
        </button>{' '}
        Page {found.page} of {found.pages}{' '}
        <button disabled={found.page >= found.pages} onClick={() => onPage(found.page + 1)}>
          Older
        </button>
      </p>
    </section>
  )
}
