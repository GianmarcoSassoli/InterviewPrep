export function Problem({ error, onReload }) {
  if (!error) return null
  return (
    <p className="error" role="alert">
      {error}{' '}
      <button className="link" onClick={() => void onReload()}>
        Reload
      </button>
    </p>
  )
}
