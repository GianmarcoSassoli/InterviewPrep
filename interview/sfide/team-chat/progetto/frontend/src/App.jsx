import { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { ChatList } from './ChatList'
import { Conversation } from './Conversation'
import { Search } from './Search'

export function App() {
  const [people, setPeople] = useState([])
  const [me, setMe] = useState(null)
  const [error, setError] = useState('')

  const loadPeople = useCallback(async () => {
    try {
      const everybody = await api.people()
      setPeople(everybody)
      setMe((current) => current ?? everybody.find((person) => person.name === 'Nina')?.id)
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [])

  useEffect(() => {
    void loadPeople()
  }, [loadPeople])

  return (
    <>
      <header>
        <h1>Team Chat</h1>
        {me && (
          <label>
            You are
            <select value={me} onChange={(e) => setMe(Number(e.target.value))}>
              {people.map((person) => (
                <option key={person.id} value={person.id}>
                  {person.name}
                </option>
              ))}
            </select>
          </label>
        )}
      </header>

      {error && (
        <p className="error" role="alert">
          {error}{' '}
          <button className="link" onClick={() => void loadPeople()}>
            Reload
          </button>
        </p>
      )}

      {me && <Chats key={me} me={me} others={people.filter((p) => p.id !== me)} onError={setError} />}
    </>
  )
}

/** Everything one person sees. It starts again from scratch when the person changes. */
function Chats({ me, others, onError }) {
  const [chats, setChats] = useState([])
  const [open, setOpen] = useState(null)
  const [messages, setMessages] = useState([])

  /** Runs an action and shows its error, if there is one. */
  const run = useCallback(
    async (action) => {
      try {
        await action()
        onError('')
      } catch (e) {
        onError(e.message)
      }
    },
    [onError],
  )
  const loadChats = useCallback(async () => setChats(await api.chats(me)), [me])

  useEffect(() => {
    void run(loadChats)
  }, [run, loadChats])

  const openChat = (chatId) =>
    run(async () => {
      setMessages(await api.conversation(me, chatId))
      setOpen(chatId)
      await api.markAsRead(me, chatId)
      await loadChats()
    })
  const writeTo = (personId) =>
    run(async () => {
      const chat = await api.writeTo(me, personId)
      await openChat(chat.id)
    })
  const send = (text) =>
    run(async () => {
      await api.send(me, open, text)
      await openChat(open)
    })

  return (
    <main>
      <div>
        <ChatList chats={chats} others={others} open={open} onOpen={openChat} onWriteTo={writeTo} />
        <Search me={me} chats={chats} run={run} onOpen={openChat} />
      </div>
      <Conversation
        key={open}
        me={me}
        chat={chats.find((chat) => chat.id === open)}
        messages={messages}
        onSend={send}
      />
    </main>
  )
}
