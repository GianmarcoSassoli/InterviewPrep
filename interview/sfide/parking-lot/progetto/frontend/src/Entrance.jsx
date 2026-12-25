import { useState } from 'react'

export function Entrance({ onEnter }) {
  const [plate, setPlate] = useState('')
  const [kind, setKind] = useState('CAR')
  const [resident, setResident] = useState(false)

  async function submit(e) {
    e.preventDefault()
    if (await onEnter(plate, kind, resident)) {
      setPlate('')
      setResident(false)
    }
  }

  return (
    <form onSubmit={(e) => void submit(e)}>
      <label>
        Plate
        <input value={plate} onChange={(e) => setPlate(e.target.value)} pattern=".*\S.*" required />
      </label>
      <label>
        Vehicle
        <select value={kind} onChange={(e) => setKind(e.target.value)}>
          <option value="MOTORBIKE">Motorbike</option>
          <option value="CAR">Car</option>
          <option value="VAN">Van</option>
        </select>
      </label>
      <label className="check">
        <input type="checkbox" checked={resident} onChange={(e) => setResident(e.target.checked)} />
        Resident
      </label>
      <button>Let in</button>
    </form>
  )
}
