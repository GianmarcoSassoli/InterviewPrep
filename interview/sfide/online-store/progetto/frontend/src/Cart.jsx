import { useState } from 'react'
import { euros } from './format'

export function Cart({ cart, coupon, onCoupon, onRemove, onPay }) {
  const [code, setCode] = useState('')
  const [card, setCard] = useState('4242 4242 4242 4242')

  if (cart.lines.length === 0) {
    return (
      <section>
        <h2>Your cart</h2>
        <p>It is empty.</p>
      </section>
    )
  }

  return (
    <section>
      <h2>Your cart</h2>
      <table>
        <tbody>
          {cart.lines.map((line) => (
            <tr key={line.productId}>
              <td>{line.product}</td>
              <td>{line.quantity}</td>
              <td>{euros(line.price)}</td>
              <td className="actions">
                <button onClick={() => void onRemove(line.productId)}>Remove</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <p>
        {cart.discount > 0 && `${euros(cart.fullPrice)}, discount ${euros(cart.discount)}. `}
        To pay: <strong>{euros(cart.total)}</strong>
      </p>
      <div className="pay">
        <form
          onSubmit={(e) => {
            e.preventDefault()
            onCoupon(code)
          }}
        >
          <label>
            Coupon
            <input value={code} onChange={(e) => setCode(e.target.value)} />
          </label>
          <button>{coupon && coupon === code ? 'Applied' : 'Apply'}</button>
        </form>
        <form
          onSubmit={(e) => {
            e.preventDefault()
            void onPay(card)
          }}
        >
          <label>
            Card number
            <input value={card} onChange={(e) => setCard(e.target.value)} required />
          </label>
          <button>Pay</button>
        </form>
      </div>
      <p className="hint">This is a test shop: cards that end with 0000 are refused.</p>
    </section>
  )
}
