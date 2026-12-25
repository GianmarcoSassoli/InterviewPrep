interface Props {
  attiva: boolean
  onClick: () => void
  children: React.ReactNode
}

/** Una scheda in cima a un riquadro, come le voci del menu. */
export function Linguetta({ attiva, onClick, children }: Props) {
  return (
    <button
      type="button"
      aria-current={attiva || undefined}
      onClick={onClick}
      className={`-mb-px border-b-2 py-1.5 whitespace-nowrap ${
        attiva
          ? 'border-accento font-semibold'
          : 'border-transparent text-tenue hover:text-inchiostro'
      }`}
    >
      {children}
    </button>
  )
}
