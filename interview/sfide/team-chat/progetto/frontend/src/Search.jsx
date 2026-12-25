import { useState } from 'react'
import { api } from './api'
import { when } from './format'

export function Search({ me, chats, run, onOpen }) {
  const [text, setText] = useState('')
  const [found, setFound] = useState(null)

  function submit(e) {
    e.preventDefault()
    void run(async () => setFound(await api.search(me, text)))
  }

  return (
    <section>
      <h2>Search</h2>
      <form onSubmit={submit}>
        <input
          aria-label="Words to search"
          value={text}
          onChange={(e) => {
            setText(e.target.value)
            setFound(null)
          }}
          pattern=".*\S.*"
          required
        />
        <button>Search</button>
      </form>
      {found?.length === 0 && <p>No messages found.</p>}
      <ul className="chats">
        {found?.map((message) => (
          <li key={message.id}>
            <button onClick={() => void onOpen(message.chatId)}>
              <span className="hint">
                {message.sender} in {chats.find((chat) => chat.id === message.chatId)?.name},{' '}
                {when(message.sentAt)}
              </span>
              <span className="found">{message.text}</span>
            </button>
          </li>
        ))}
      </ul>
    </section>
  )
}
