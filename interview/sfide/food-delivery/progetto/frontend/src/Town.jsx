const RESTAURANT = { x: 5, y: 2 }
const same = (a, b) => a?.x === b.x && a?.y === b.y

/** The map of the town. Every street crossing is a button to choose the address. */
export function Town({ rows, couriers, address, onChoose }) {
  function sign(place) {
    if (same(address, place)) return 'X'
    if (same(RESTAURANT, place)) return 'R'
    return couriers.find((courier) => same(courier.position, place))?.name[0] ?? ''
  }

  return (
    <div className="town" style={{ gridTemplateColumns: `repeat(${rows[0].length}, 2rem)` }}>
      {rows.flatMap((row, y) =>
        [...row].map((kind, x) =>
          kind === '.' ? (
            <button
              key={`${x},${y}`}
              type="button"
              aria-label={`Street ${x + 1}, ${y + 1}`}
              onClick={() => onChoose({ x, y })}
            >
              {sign({ x, y })}
            </button>
          ) : (
            <span key={`${x},${y}`} className={kind === '~' ? 'river' : 'building'} />
          ),
        ),
      )}
    </div>
  )
}
