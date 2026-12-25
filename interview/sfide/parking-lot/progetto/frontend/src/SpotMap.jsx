const ZONES = [
  ['MOTORBIKE', 'Motorbikes'],
  ['CAR', 'Cars'],
  ['VAN', 'Vans'],
]

export function SpotMap({ spots }) {
  return (
    <section>
      <h2>Spots</h2>
      <p className="hint">The entrance is on the left. Grey spots are taken.</p>
      {ZONES.map(([kind, name]) => (
        <div className="zone" key={kind}>
          <h3>{name}</h3>
          <ul>
            {spots
              .filter((spot) => spot.kind === kind)
              .map((spot) => (
                <li key={spot.code} className={spot.taken ? 'taken' : ''}>
                  {spot.code}
                  {spot.taken && <span className="hidden"> taken</span>}
                </li>
              ))}
          </ul>
        </div>
      ))}
    </section>
  )
}
