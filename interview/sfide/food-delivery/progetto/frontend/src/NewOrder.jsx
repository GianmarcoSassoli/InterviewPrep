import { useState } from 'react'
import { money } from './format'
import { Town } from './Town'

export function NewOrder({ menu, town, couriers, onOrder }) {
  const [customer, setCustomer] = useState('')
  const [time, setTime] = useState('20:30')
  const [address, setAddress] = useState(null)
  const [quantities, setQuantities] = useState({})

  async function submit(e) {
    e.preventDefault()
    const choices = menu
      .map((dish) => ({ dishId: dish.id, quantity: Number(quantities[dish.id] ?? 0) }))
      .filter((choice) => choice.quantity > 0)
    if (await onOrder({ customer, time, address, choices })) {
      setCustomer('')
      setQuantities({})
    }
  }

  return (
    <section>
      <h2>New order</h2>
      <form onSubmit={(e) => void submit(e)}>
        <label>
          Customer
          <input value={customer} onChange={(e) => setCustomer(e.target.value)} required />
        </label>
        <label>
          Time
          <input type="time" value={time} onChange={(e) => setTime(e.target.value)} required />
        </label>
        <div className="line">
          {menu.map((dish) => (
            <label key={dish.id}>
              {dish.name}, {money(dish.price)}
              <input
                type="number"
                min="0"
                value={quantities[dish.id] ?? 0}
                onChange={(e) => setQuantities({ ...quantities, [dish.id]: e.target.value })}
              />
            </label>
          ))}
        </div>
        <div className="line">
          <Town rows={town} couriers={couriers} address={address} onChoose={setAddress} />
          <div>
            <p>{address ? 'The address is on the map.' : 'Choose the address on the map.'}</p>
            <ul>
              {couriers.map((courier) => (
                <li key={courier.id}>
                  {courier.name}, {courier.busy ? 'busy' : 'free'}
                </li>
              ))}
            </ul>
            <button disabled={!address}>Order</button>
          </div>
        </div>
      </form>
    </section>
  )
}
