export function ChatList({ chats, others, open, onOpen, onWriteTo }) {
  return (
    <section>
      <h2>Chats</h2>
      <ul className="chats">
        {chats.map((chat) => (
          <li key={chat.id}>
            <button aria-pressed={chat.id === open} onClick={() => void onOpen(chat.id)}>
              <strong>{chat.name}</strong>
              {chat.unread > 0 && (
                <span className="unread">
                  {chat.mentioned && '@ '}
                  {chat.unread}
                  <span className="hidden"> unread</span>
                </span>
              )}
              <span className="last">{chat.lastMessage || 'No messages yet'}</span>
            </button>
          </li>
        ))}
      </ul>
      <label>
        Write to
        <select value="" onChange={(e) => void onWriteTo(Number(e.target.value))}>
          <option value="">Choose a person</option>
          {others.map((person) => (
            <option key={person.id} value={person.id}>
              {person.name}
            </option>
          ))}
        </select>
      </label>
    </section>
  )
}
