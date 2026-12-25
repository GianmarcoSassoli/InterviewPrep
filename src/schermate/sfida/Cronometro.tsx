import { useEffect, useState } from 'react'
import { tempo as scritto } from '../../logica/risultati'
import type { StatoBanco } from './banco'

/** Il tempo lo tiene il server; tra una sua notizia e l'altra la pagina lo fa avanzare. */
export function Cronometro({ tempo }: { tempo: StatoBanco['tempo'] }) {
  const [ora, setOra] = useState(() => performance.now())
  useEffect(() => {
    setOra(performance.now())
    if (!tempo.scorre) return
    const battito = setInterval(() => setOra(performance.now()), 250)
    return () => clearInterval(battito)
  }, [tempo])
  const ms = tempo.ms + (tempo.scorre ? Math.max(0, ora - tempo.ricevuto) : 0)
  return (
    <p role="timer" aria-label="Tempo trascorso" className="text-lg font-semibold tabular-nums">
      {scritto(ms / 1000)}
    </p>
  )
}
