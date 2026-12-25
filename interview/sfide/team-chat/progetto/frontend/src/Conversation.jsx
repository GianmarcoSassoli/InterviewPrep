import { useState } from 'react'
import { when } from './format'

export function Conversation({ me, chat, messages, onSend }) {
  const [text, setText] = useState('')

  if (!chat) return <p className="hint">Open a chat to read it.</p>

  function submit(e) {
    e.preventDefault()
    void onSend(text)
    setText('')
  }

  return (
    <section>
      <h2>{chat.name}</h2>
      <ol className="messages">
        {messages.map((message) => (
          <li key={message.id} className={message.senderId === me ? 'mine' : ''}>
            <span className="hint">
              {message.senderId === me ? 'You' : message.sender}, {when(message.sentAt)}
            </span>
            <p>{message.text}</p>
          </li>
        ))}
      </ol>
      <form onSubmit={submit}>
        <input
          aria-label="Message"
          value={text}
          onChange={(e) => setText(e.target.value)}
          maxLength={200}
          pattern=".*\S.*"
          required
        />
        <button>Send</button>
      </form>
    </section>
  )
}
