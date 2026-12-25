import { useState } from 'react'

/** What only the people who work here can do. */
export function Office({ products, stocks, onDeliver, onChangePrice }) {
  const [stockId, setStockId] = useState(stocks[0].id)
  const [pieces, setPieces] = useState(10)
  const [productId, setProductId] = useState(products[0].id)
  const [price, setPrice] = useState('')

  return (
    <section>
      <h2>Office</h2>
      <div className="pay">
        <form
          onSubmit={(e) => {
            e.preventDefault()
            void onDeliver(stockId, pieces)
          }}
        >
          <label>
            Delivery of
            <select value={stockId} onChange={(e) => setStockId(Number(e.target.value))}>
              {stocks.map((stock) => (
                <option key={stock.id} value={stock.id}>
                  {stock.product} in {stock.warehouse} ({stock.quantity})
                </option>
              ))}
            </select>
          </label>
          <label>
            Pieces
            <input
              type="number"
              min="1"
              value={pieces}
              onChange={(e) => setPieces(e.target.value)}
              required
            />
          </label>
          <button>Add pieces</button>
        </form>
        <form
          onSubmit={(e) => {
            e.preventDefault()
            void onChangePrice(productId, Math.round(price * 100))
          }}
        >
          <label>
            New price of
            <select value={productId} onChange={(e) => setProductId(Number(e.target.value))}>
              {products.map((product) => (
                <option key={product.id} value={product.id}>
                  {product.name}
                </option>
              ))}
            </select>
          </label>
          <label>
            Euros
            <input
              type="number"
              min="0.01"
              step="0.01"
              value={price}
              onChange={(e) => setPrice(e.target.value)}
              required
            />
          </label>
          <button>Change price</button>
        </form>
      </div>
    </section>
  )
}
