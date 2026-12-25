import { api } from './api'
import { Menu } from './Menu'
import { NewOrder } from './NewOrder'
import { Orders } from './Orders'
import { Problem } from './Problem'
import { useBackend } from './useBackend'

async function load() {
  const [menu, couriers, town, orders] = await Promise.all([
    api.menu(),
    api.couriers(),
    api.town(),
    api.orders(),
  ])
  return { menu, couriers, town, orders }
}

export function App() {
  const { data, error, reload, run } = useBackend(load)

  return (
    <>
      <header>
        <h1>Food Delivery</h1>
      </header>
      <Problem error={error} onReload={reload} />

      {data && (
        <main>
          <Orders
            orders={data.orders}
            onDeliver={(id) => run(() => api.deliver(id))}
            onCancel={(id) => run(() => api.cancel(id))}
          />
          <NewOrder
            menu={data.menu}
            town={data.town}
            couriers={data.couriers}
            onOrder={(order) => run(() => api.order(order))}
          />
          <Menu menu={data.menu} onPrice={(id, price) => run(() => api.changePrice(id, price))} />
        </main>
      )}
    </>
  )
}
