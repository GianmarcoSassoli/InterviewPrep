import { useState } from 'react'
import { word } from './format'

const EMPTY = { title: '', organiser: '', people: 2, from: '10:00', to: '11:00' }

export function NewMeeting({ rooms, onBook, onAsk }) {
  const [meeting, setMeeting] = useState(EMPTY)
  const [roomId, setRoomId] = useState(rooms[0].id)
  const [weeks, setWeeks] = useState(1)
  const [priority, setPriority] = useState('NORMAL')
  const field = (name) => ({
    value: meeting[name],
    onChange: (e) => setMeeting({ ...meeting, [name]: e.target.value }),
    required: true,
  })

  async function submit(e) {
    e.preventDefault()
    const waiting = e.nativeEvent.submitter?.value === 'wait'
    const done = waiting
      ? await onAsk({ ...meeting, priority })
      : await onBook({ ...meeting, roomId, weeks })
    if (done) setMeeting(EMPTY)
  }

  return (
    <section>
      <h2>New meeting on this day</h2>
      <form onSubmit={(e) => void submit(e)}>
        <label>
          Title
          <input {...field('title')} />
        </label>
        <label>
          Organiser
          <input {...field('organiser')} />
        </label>
        <label>
          People
          <input type="number" min="1" {...field('people')} />
        </label>
        <label>
          From
          <input type="time" {...field('from')} />
        </label>
        <label>
          To
          <input type="time" {...field('to')} />
        </label>
        <div className="line">
          <label>
            Room
            <select value={roomId} onChange={(e) => setRoomId(Number(e.target.value))}>
              {rooms.map((room) => (
                <option key={room.id} value={room.id}>
                  {room.name}
                </option>
              ))}
            </select>
          </label>
          <label>
            Weeks in a row
            <input
              type="number"
              min="1"
              max="60"
              value={weeks}
              onChange={(e) => setWeeks(e.target.value)}
              required
            />
          </label>
          <button value="book">Book</button>
        </div>
        <div className="line">
          <label>
            No room is free? Priority
            <select value={priority} onChange={(e) => setPriority(e.target.value)}>
              {['HIGH', 'NORMAL', 'LOW'].map((name) => (
                <option key={name} value={name}>
                  {word(name)}
                </option>
              ))}
            </select>
          </label>
          <button value="wait">Join the waiting list</button>
        </div>
      </form>
    </section>
  )
}
