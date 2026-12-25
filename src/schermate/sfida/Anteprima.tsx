import { useEffect, useState } from 'react'
import { chiama } from '../../db/interview'

interface Props {
  sfida: string
  indirizzo: string
  visibile: boolean
}

/** L'interfaccia dell'applicazione, appena il suo frontend risponde. */
export function Anteprima({ sfida, indirizzo, visibile }: Props) {
  const [attiva, setAttiva] = useState(false)
  const [giro, setGiro] = useState(0) // cambia per ricaricare

  useEffect(() => {
    if (!visibile) return
    let fermo = false
    const guarda = async () => {
      const risponde = await chiama<boolean>('GET', `sfide/${sfida}/anteprima`).catch(() => false)
      if (!fermo) setAttiva(risponde)
    }
    void guarda()
    const battito = setInterval(() => void guarda(), 2000)
    return () => {
      fermo = true
      clearInterval(battito)
    }
  }, [sfida, visibile])

  return (
    <div className={`min-h-0 flex-1 flex-col ${visibile ? 'flex' : 'hidden'}`}>
      {attiva ? (
        <>
          <div className="flex gap-4 border-b border-linea px-4 py-1.5">
            <span className="flex-1 text-tenue">{indirizzo}</span>
            <button type="button" className="collegamento" onClick={() => setGiro(giro + 1)}>
              Ricarica
            </button>
            <a href={indirizzo} target="_blank" rel="noreferrer" className="collegamento">
              Apri in una finestra
            </a>
          </div>
          <iframe key={giro} src={indirizzo} title="Anteprima" className="min-h-0 flex-1 bg-white" />
        </>
      ) : (
        <p className="p-4 text-tenue">
          L'applicazione non è avviata. Avvia backend e frontend nei terminali, con i comandi del
          README: qui compare da sola.
        </p>
      )}
    </div>
  )
}
