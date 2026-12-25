import { quantity } from './format'

export function Week({ meals, shopping, onRemove }) {
  return (
    <section>
      <h2>This week</h2>
      {meals.length === 0 && <p>No meals yet. Open a recipe to add one.</p>}
      <table>
        <tbody>
          {meals.map((meal) => (
            <tr key={meal.id}>
              <td>{meal.recipe}</td>
              <td>{meal.people} people</td>
              <td className="actions">
                <button onClick={() => void onRemove(meal.id)}>Remove</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <h3>Shopping list</h3>
      {shopping.length === 0 && <p>Nothing to buy.</p>}
      <ul>
        {shopping.map((item) => (
          <li key={item.name}>
            {item.name}, {quantity(item.quantity, item.unit)}
          </li>
        ))}
      </ul>
    </section>
  )
}
