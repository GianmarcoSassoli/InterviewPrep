import { useCallback, useState } from 'react'
import { api } from './api'
import { Delays } from './Delays'
import { DirectTrains } from './DirectTrains'
import { tomorrow } from './format'
import { Problem } from './Problem'
import { Tickets } from './Tickets'
import { Trip } from './Trip'
import { useBackend } from './useBackend'

export function App() {
  const [search, setSearch] = useState({ from: 'Northport', to: 'Southgate', at: `${tomorrow()}T08:00` })
  const load = useCallback(async () => {
    const { from, to, at } = search
    const [trains, trip, direct, tickets] = await Promise.all([
      api.trains(),
      api.trip(from, to, at),
      api.directTrains(from, to, at.slice(0, 10)),
      api.tickets(),
    ])
    return { trains, trip, direct, tickets }
  }, [search])
  const { data, error, reload, run } = useBackend(load)

  return (
    <>
      <header>
        <h1>Train Trips</h1>
      </header>
      <Problem error={error} onReload={reload} />

      {data && (
        <main>
          <Trip trains={data.trains} trip={data.trip} search={search} onSearch={setSearch} />
          <DirectTrains
            trains={data.direct}
            search={search}
            onBuy={(ticket) => run(() => api.buy(ticket))}
          />
          <Tickets
            tickets={data.tickets}
            onGiveBack={(ticketId) => run(() => api.giveBack(ticketId))}
          />
          <Delays trains={data.trains} onReport={(delay) => run(() => api.reportDelay(delay))} />
        </main>
      )}
    </>
  )
}
