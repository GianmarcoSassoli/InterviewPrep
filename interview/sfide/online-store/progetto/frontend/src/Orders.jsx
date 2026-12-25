import { euros, when } from './format'

export function Orders({ orders }) {
  return (
    <section>
      <h2>Orders</h2>
      <table>
        <thead>
          <tr>
            <th>Order</th>
            <th>Customer</th>
            <th>Products</th>
            <th>Sent from</th>
            <th>Paid</th>
          </tr>
        </thead>
        <tbody>
          {orders.map((order) => (
            <tr key={order.id}>
              <td>
                {order.id}, {when(order.createdAt)}
              </td>
              <td>{order.customer}</td>
              <td>
                {order.lines.map((line) => (
                  <div key={line.product}>
                    {line.quantity} × {line.product} at {euros(line.unitPrice)}
                  </div>
                ))}
              </td>
              <td>
                {order.parcels.map((parcel) => (
                  <div key={`${parcel.warehouse} ${parcel.product}`}>
                    {parcel.warehouse}: {parcel.pieces}
                  </div>
                ))}
              </td>
              <td>{euros(order.total)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
