import { useState } from 'react'
import { api } from './api'
import { size } from './format'

export function File({ file, canEdit, onSaveAgain }) {
  const [versions, setVersions] = useState(null)

  async function show() {
    setVersions(versions ? null : await api.versions(file.id).catch(() => null))
  }

  return (
    <tr>
      <td>{file.name}</td>
      <td>
        version {file.version}
        {versions && (
          <ul>
            {versions.map(({ number, bytes }, place) => (
              <li key={place}>
                version {number}, {size(bytes)}
              </li>
            ))}
          </ul>
        )}
      </td>
      <td>{size(file.bytes)}</td>
      <td className="actions">
        <button onClick={() => void show()}>{versions ? 'Hide' : 'All versions'}</button>{' '}
        {canEdit && <button onClick={() => void onSaveAgain(file.id, file.bytes)}>Save again</button>}
      </td>
    </tr>
  )
}
