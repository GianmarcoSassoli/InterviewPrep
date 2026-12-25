import { euros } from './format'

export function SettleUp({ transfers, members, onPay }) {
  const nameOf = (id) => members.find((member) => member.id === id)?.name ?? 'Somebody'

  return (
    <section>
      <h2>Settle up</h2>
      {transfers.length === 0 ? (
        <p>There is nothing to pay back.</p>
      ) : (
        <table>
          <tbody>
            {transfers.map((transfer) => (
              <tr key={`${transfer.fromId} ${transfer.toId}`}>
                <td>
                  <strong>{nameOf(transfer.fromId)}</strong> pays {euros(transfer.amount)} to{' '}
                  <strong>{nameOf(transfer.toId)}</strong>
                </td>
                <td className="actions">
                  <button onClick={() => void onPay(transfer)}>Paid</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
