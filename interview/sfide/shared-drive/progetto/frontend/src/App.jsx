import { useCallback, useState } from 'react'
import { api } from './api'
import { Folder } from './Folder'
import { size } from './format'
import { Problem } from './Problem'
import { Search } from './Search'
import { useBackend } from './useBackend'

export function App() {
  const [me, setMe] = useState(null)
  const [folderId, setFolderId] = useState(null)
  const load = useCallback(async () => {
    const people = await api.people()
    const person = people.find(({ id }) => id === me) ?? people.find(({ name }) => name === 'Paola')
    const [space, folder, folders, trash] = await Promise.all([
      api.space(),
      api.open(person.id, folderId),
      api.folders(),
      api.trash(),
    ])
    return { people, person, space, folder, folders, trash }
  }, [me, folderId])
  const { data, error, reload, run } = useBackend(load)
  const person = data?.person

  function choose(id) {
    setFolderId(null)
    setMe(id)
  }

  return (
    <>
      <header>
        <h1>Shared Drive</h1>
        {data && (
          <span>
            {size(data.space.usedBytes)} of {size(data.space.totalBytes)} used
          </span>
        )}
        {data && (
          <label className="check">
            You are
            <select value={person.id} onChange={(e) => choose(Number(e.target.value))}>
              {data.people.map(({ id, name }) => (
                <option key={id} value={id}>
                  {name}
                </option>
              ))}
            </select>
          </label>
        )}
      </header>
      <Problem
        error={error}
        onReload={() => {
          setFolderId(null)
          return reload()
        }}
      />

      {data && (
        <main>
          <Folder
            key={data.folder.id}
            folder={data.folder}
            folders={data.folders}
            onOpen={setFolderId}
            onMove={(id, parentId) => run(() => api.moveFolder(person.id, id, parentId))}
            onTrash={(id) => run(() => api.moveToTrash(person.id, id))}
            onCreate={(folder) => run(() => api.createFolder(person.id, folder))}
            onUpload={(file) => run(() => api.upload(person.id, file))}
            onSaveAgain={(id, bytes) => run(() => api.saveAgain(person.id, id, bytes))}
          />
          <Search />
          <section>
            <h2>Trash</h2>
            {data.trash.length === 0 && <p>It is empty.</p>}
            <ul>
              {data.trash.map((folder) => (
                <li key={folder.id}>
                  {folder.name}{' '}
                  <button
                    className="link"
                    onClick={() => void run(() => api.restore(person.id, folder.id))}
                  >
                    take it back
                  </button>
                </li>
              ))}
            </ul>
          </section>
        </main>
      )}
    </>
  )
}
