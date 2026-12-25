import { useEffect, useState } from 'react'
import { giornoDi } from '../logica/date'

/** Il giorno locale. Si aggiorna da solo a mezzanotte e quando torni sulla scheda. */
export function useOggi() {
  const [oggi, setOggi] = useState(() => giornoDi(new Date()))
  useEffect(() => {
    const aggiorna = () => setOggi(giornoDi(new Date()))
    const timer = setInterval(aggiorna, 30_000)
    window.addEventListener('focus', aggiorna)
    document.addEventListener('visibilitychange', aggiorna)
    return () => {
      clearInterval(timer)
      window.removeEventListener('focus', aggiorna)
      document.removeEventListener('visibilitychange', aggiorna)
    }
  }, [])
  return oggi
}
