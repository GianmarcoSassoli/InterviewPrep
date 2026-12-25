import { money, word } from './format'

export function Orders({ orders, onDeliver, onCancel }) {
  return (
    <section>
      <h2>Orders</h2>
      {orders.length === 0 && <p>No orders yet.</p>}
      <table>
        <tbody>
          {orders.map((order) => (
            <tr key={order.id}>
              <td>
                <strong>{order.customer}</strong>
                <br />
                {order.dishes.join(', ')}
              </td>
              <td>{money(order.total)}</td>
              <td>
                {order.courier}, {order.minutes} minutes
              </td>
              <td className="actions">
                {order.status === 'PLACED' ? (
                  <>
                    <button onClick={() => void onDeliver(order.id)}>Delivered</button>{' '}
                    <button onClick={() => void onCancel(order.id)}>Cancel</button>
                  </>
                ) : (
                  word(order.status)
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
