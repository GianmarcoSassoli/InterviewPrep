import type { Risultato, SchedaSfida, Soluzione, VistaFinale } from '../tipiInterview'

/** Un rifiuto del server, con il suo codice HTTP (0: il server non risponde). */
export class ErroreServer extends Error {
  constructor(
    public codice: number,
    messaggio: string,
  ) {
    super(messaggio)
  }
}

export async function chiama<T>(
  metodo: 'GET' | 'POST' | 'PUT',
  percorso: string,
  dati?: unknown,
  opzioni?: RequestInit,
): Promise<T> {
  let risposta: Response
  try {
    risposta = await fetch(`/api/interview/${percorso}`, {
      method: metodo,
      body: dati === undefined ? undefined : JSON.stringify(dati),
      cache: 'no-store',
      ...opzioni,
    })
  } catch {
    throw new ErroreServer(0, "L'app non risponde. Controlla che npm run dev sia attivo.")
  }
  const corpo = await risposta.json().catch(() => null)
  if (!risposta.ok) throw new ErroreServer(risposta.status, corpo?.errore ?? 'Errore del server.')
  return corpo as T
}

export const leggiSfide = () => chiama<SchedaSfida[]>('GET', 'sfide')
export const leggiRisultati = () => chiama<Risultato[]>('GET', 'risultati')
export const leggiFinale = (id: string) => chiama<VistaFinale>('GET', `sfide/${id}/finale`)
export const leggiSoluzione = (id: string) => chiama<Soluzione>('GET', `sfide/${id}/soluzione`)
