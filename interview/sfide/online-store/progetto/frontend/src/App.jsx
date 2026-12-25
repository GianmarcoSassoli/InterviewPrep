import { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { Cart } from './Cart'
import { Office } from './Office'
import { Orders } from './Orders'
import { Products } from './Products'

const CUSTOMERS = ['Nina', 'Omar', 'Sara', 'Leo']

export function App() {
  const [customer, setCustomer] = useState(CUSTOMERS[0])
  const [coupon, setCoupon] = useState('')
  const [data, setData] = useState(null)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const refresh = useCallback(async () => {
    try {
      const [products, bestSellers, cart, orders, stocks] = await Promise.all([
        api.products(),
        api.bestSellers(),
        api.cart(customer, coupon),
        api.orders(),
        api.stocks(),
      ])
      setData({ products, bestSellers, cart, orders, stocks })
      setError('')
    } catch (e) {
      setCoupon('')
      setError(e.message)
    }
  }, [customer, coupon])

  useEffect(() => {
    void refresh()
  }, [refresh])

  /** Runs an action, reloads everything from the backend and tells what happened. */
  async function run(action, describe) {
    setMessage('')
    let problem = ''
    try {
      const result = await action()
      if (describe) setMessage(describe(result))
    } catch (e) {
      problem = e.message
    }
    await refresh()
    if (problem) setError(problem)
  }

  function changeCustomer(name) {
    setCoupon('')
    setMessage('')
    setCustomer(name)
  }

  return (
    <>
      <header>
        <h1>Online Store</h1>
        <label className="check">
          You are
          <select value={customer} onChange={(e) => changeCustomer(e.target.value)}>
            {CUSTOMERS.map((name) => (
              <option key={name}>{name}</option>
            ))}
          </select>
        </label>
      </header>

      {error && (
        <p className="error" role="alert">
          {error}{' '}
          <button className="link" onClick={() => void refresh()}>
            Reload
          </button>
        </p>
      )}

      {data && (
        <main>
          <Products
            products={data.products}
            bestSellers={data.bestSellers}
            onAdd={(id) => run(() => api.addToCart(customer, id))}
          />
          <Cart
            key={customer}
            cart={data.cart}
            coupon={coupon}
            onCoupon={setCoupon}
            onRemove={(id) => run(() => api.removeFromCart(customer, id))}
            onPay={(card) =>
              run(
                () => api.pay(customer, coupon, card),
                (order) => `Thank you! Order ${order.id} is on its way.`,
              )
            }
          />
          <p className="message" role="status">
            {message}
          </p>
          <Orders orders={data.orders} />
          <Office
            products={data.products}
            stocks={data.stocks}
            onDeliver={(id, pieces) =>
              run(
                () => api.deliver(id, pieces),
                (stock) => `${stock.product} in ${stock.warehouse}: now ${stock.quantity}.`,
              )
            }
            onChangePrice={(id, price) => run(() => api.changePrice(id, price))}
          />
        </main>
      )}
    </>
  )
}
