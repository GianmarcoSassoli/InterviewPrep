import { useState } from 'react'

export function Menu({ menu, onPrice }) {
  return (
    <section>
      <h2>Menu</h2>
      <table>
        <tbody>
          {menu.map((dish) => (
            <Dish key={dish.id} dish={dish} onPrice={onPrice} />
          ))}
        </tbody>
      </table>
    </section>
  )
}

function Dish({ dish, onPrice }) {
  const [price, setPrice] = useState(dish.price)

  return (
    <tr>
      <td>{dish.name}</td>
      <td>{dish.minutes} minutes to cook</td>
      <td className="actions">
        <input
          type="number"
          min="0.5"
          step="0.5"
          aria-label={`Price of ${dish.name}`}
          value={price}
          onChange={(e) => setPrice(e.target.value)}
        />{' '}
        <button onClick={() => void onPrice(dish.id, price)}>Change the price</button>
      </td>
    </tr>
  )
}
