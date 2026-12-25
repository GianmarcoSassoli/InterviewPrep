import { euros } from './format'

export function Products({ products, bestSellers, onAdd }) {
  return (
    <section>
      <h2>Products</h2>
      <p>
        Best sellers: <strong>{bestSellers.map((product) => product.name).join(', ')}</strong>
      </p>
      <table>
        <tbody>
          {products.map((product) => (
            <tr key={product.id}>
              <td>{product.name}</td>
              <td>{euros(product.price)}</td>
              <td>{product.available > 0 ? `${product.available} available` : 'Sold out'}</td>
              <td className="actions">
                <button disabled={product.available <= 0} onClick={() => void onAdd(product.id)}>
                  Add {product.name}
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
