import { useCallback, useState } from 'react'
import { api } from './api'
import { Ads } from './Ads'
import { Candidates } from './Candidates'
import { NewAd } from './NewAd'
import { Problem } from './Problem'
import { Search } from './Search'
import { useBackend } from './useBackend'

export function App() {
  const [search, setSearch] = useState({ text: '', salary: 0, page: 1 })
  const [chosen, setChosen] = useState(null)
  const load = useCallback(() => api.ads(search.text, search.salary, search.page), [search])
  const { data, error, reload, run } = useBackend(load)

  async function close(ad) {
    if (await run(() => api.close(ad.id))) setChosen({ ...ad, closed: true })
  }

  return (
    <>
      <header>
        <h1>Job Board</h1>
      </header>
      <Problem error={error} onReload={reload} />

      <main>
        <Search onSearch={(text, salary) => setSearch({ text, salary, page: 1 })} />
        {data && (
          <Ads
            found={data}
            onPage={(page) => setSearch({ ...search, page })}
            onChoose={setChosen}
            onClose={close}
          />
        )}
        {chosen && <Candidates key={`${chosen.id} ${chosen.closed}`} ad={chosen} />}
        <NewAd onPublish={(ad) => run(() => api.publish(ad))} />
      </main>
    </>
  )
}
