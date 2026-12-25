import { useId } from 'react'

interface Props {
  etichetta: string
  className?: string
  children: (id: string) => React.ReactNode
}

/** Un'etichetta collegata al suo campo. */
export function Campo({ etichetta, className, children }: Props) {
  const id = useId()
  return (
    <div className={className}>
      <label htmlFor={id} className="mb-1.5 block">
        {etichetta}
      </label>
      {children(id)}
    </div>
  )
}
