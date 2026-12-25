import { euros } from './format'

function describe(balance) {
  if (balance > 0) return `gets back ${euros(balance)}`
  if (balance < 0) return `owes ${euros(-balance)}`
  return 'is even'
}

export function Members({ members, onLeave }) {
  return (
    <section>
      <h2>People</h2>
      <table>
        <tbody>
          {members.map((member) => (
            <tr key={member.id}>
              <td>
                <strong>{member.name}</strong> {describe(member.balance)}
              </td>
              <td className="actions">
                <button onClick={() => void onLeave(member.id)}>Remove {member.name}</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
