import { useEffect, useRef } from 'react'
import type { Banco, StatoBanco } from './banco'
import { Linguetta } from './Linguetta'

interface Props {
  banco: Banco
  stato: StatoBanco
  className: string
}

export function Terminali({ banco, stato, className }: Props) {
  const { terminali, terminale } = stato
  return (
    <section aria-label="Terminali" className={`flex min-h-0 flex-col ${className}`}>
      <div className="flex gap-4 overflow-x-auto overflow-y-hidden border-b border-linea px-3">
        {terminali.map(({ id, nome, occupato }) => (
          <span key={id} className="flex items-baseline gap-1">
            <Linguetta attiva={id === terminale} onClick={() => banco.mostraTerminale(id)}>
              {nome}
              {occupato && (
                <>
                  <span aria-hidden="true" className="ml-1.5 inline-block size-1.5 rounded-full bg-accento align-middle" />
                  <span className="sr-only"> (comando in corso)</span>
                </>
              )}
            </Linguetta>
            <button
              type="button"
              aria-label={`Chiudi il terminale ${nome}`}
              className="px-1 text-tenue hover:text-inchiostro"
              onClick={() => banco.manda({ t: 'chiudi', id })}
            >
              ×
            </button>
          </span>
        ))}
        <button
          type="button"
          aria-label="Apri un terminale"
          title="Apri un terminale"
          className="px-1.5 text-lg leading-none text-tenue hover:text-inchiostro"
          onClick={() => banco.apriTerminale()}
        >
          +
        </button>
      </div>
      {terminale ? (
        <Riquadro key={terminale} banco={banco} id={terminale} />
      ) : (
        <p className="p-4 text-tenue">Apri un terminale con +.</p>
      )}
    </section>
  )
}

function Riquadro({ banco, id }: { banco: Banco; id: string }) {
  const posto = useRef<HTMLDivElement>(null)
  useEffect(() => banco.schermo(id)?.mostra(posto.current!), [banco, id])
  return (
    <div className="min-h-0 flex-1 overflow-hidden py-1.5 pl-3">
      <div ref={posto} className="h-full" onClick={() => banco.schermo(id)?.fuoco()} />
    </div>
  )
}
