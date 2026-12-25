import { Fragment, useState } from 'react'
import { File } from './File'
import { MEGABYTE, size } from './format'

export function Folder({
  folder,
  folders,
  onOpen,
  onMove,
  onTrash,
  onCreate,
  onUpload,
  onSaveAgain,
}) {
  const canEdit = folder.level === 'EDITOR'
  const empty = folder.folders.length === 0 && folder.files.length === 0

  return (
    <section>
      <h2>
        {folder.path.map(({ id, name }, place) => (
          <Fragment key={id}>
            {place > 0 && ' / '}
            <button className="link" onClick={() => onOpen(id)}>
              {name}
            </button>
          </Fragment>
        ))}
      </h2>
      {empty && <p>This folder is empty.</p>}
      <table>
        <tbody>
          {folder.folders.map(({ id, name, bytes }) => (
            <tr key={`folder ${id}`}>
              <td>
                <button className="link" onClick={() => onOpen(id)}>
                  <strong>{name}</strong>
                </button>
              </td>
              <td>folder</td>
              <td>{size(bytes)}</td>
              <td className="actions">
                {canEdit && (
                  <>
                    <Move
                      name={name}
                      folders={folders}
                      onMove={(parentId) => void onMove(id, parentId)}
                    />{' '}
                    <button onClick={() => void onTrash(id)}>Trash</button>
                  </>
                )}
              </td>
            </tr>
          ))}
          {folder.files.map((file) => (
            <File
              key={`file ${file.id} ${file.version}`}
              file={file}
              canEdit={canEdit}
              onSaveAgain={onSaveAgain}
            />
          ))}
        </tbody>
      </table>
      {canEdit && (
        <div className="line">
          <NewFolder onCreate={(name) => onCreate({ parentId: folder.id, name })} />
          <Upload onUpload={(file) => onUpload({ folderId: folder.id, ...file })} />
        </div>
      )}
    </section>
  )
}

function Move({ name, folders, onMove }) {
  return (
    <select
      aria-label={`Move ${name}`}
      value=""
      onChange={(e) => onMove(Number(e.target.value))}
    >
      <option value="">Move into</option>
      {folders.map((folder) => (
        <option key={folder.id} value={folder.id}>
          {folder.name}
        </option>
      ))}
    </select>
  )
}

function NewFolder({ onCreate }) {
  const [name, setName] = useState('')

  async function submit(e) {
    e.preventDefault()
    if (await onCreate(name)) setName('')
  }

  return (
    <form onSubmit={(e) => void submit(e)}>
      <label>
        New folder
        <input value={name} onChange={(e) => setName(e.target.value)} required />
      </label>
      <button>Create</button>
    </form>
  )
}

/** There are no real files here: a name and a size are enough. */
function Upload({ onUpload }) {
  const [name, setName] = useState('')
  const [megabytes, setMegabytes] = useState(10)

  async function submit(e) {
    e.preventDefault()
    if (await onUpload({ name, bytes: megabytes * MEGABYTE })) setName('')
  }

  return (
    <form onSubmit={(e) => void submit(e)}>
      <label>
        New file
        <input value={name} onChange={(e) => setName(e.target.value)} required />
      </label>
      <label>
        MB
        <input
          type="number"
          min="1"
          value={megabytes}
          onChange={(e) => setMegabytes(e.target.value)}
          required
        />
      </label>
      <button>Upload</button>
    </form>
  )
}
