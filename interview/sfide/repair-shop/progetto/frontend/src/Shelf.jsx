import { euros } from './format'

export function Shelf({ parts }) {
  return (
    <section>
      <h2>Spare parts</h2>
      <table>
        <tbody>
          {parts.map((part) => (
            <tr key={part.id}>
              <td>{part.name}</td>
              <td>{part.stock} left</td>
              <td>{euros(part.price)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
