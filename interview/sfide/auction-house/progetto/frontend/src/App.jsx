import { useState } from 'react'
import { Activity } from './Activity'
import { api } from './api'
import { money } from './format'
import { Lots } from './Lots'
import { NewLot } from './NewLot'
import { Problem } from './Problem'
import { useBackend } from './useBackend'

async function load() {
  const [members, lots, activity] = await Promise.all([api.members(), api.lots(), api.activity()])
  return { members, lots, activity }
}

export function App() {
  const { data, error, reload, run } = useBackend(load)
  const [chosen, setChosen] = useState(null)
  const me = data?.members.find(({ id }) => id === chosen) ?? data?.members[0]

  return (
    <>
      <header>
        <h1>Auction House</h1>
        {me && (
          <label className="check">
            You are
            <select value={me.id} onChange={(e) => setChosen(Number(e.target.value))}>
              {data.members.map((member) => (
                <option key={member.id} value={member.id}>
                  {member.name}
                </option>
              ))}
            </select>
          </label>
        )}
      </header>
      <Problem error={error} onReload={reload} />

      {me && (
        <main>
          <p>
            You can still offer <strong>{money(me.money)}</strong>
          </p>
          <Lots
            lots={data.lots}
            me={me}
            onBid={(lotId, max) => run(() => api.bid(lotId, me.id, max))}
            onClose={() => run(api.close)}
          />
          <Activity activity={data.activity} />
          <NewLot onAdd={(lot) => run(() => api.addLot(lot))} />
        </main>
      )}
    </>
  )
}
