import { leggiRisultati } from '../logica/risultati'
import type { Bozza, Dati, Stato, Tentativo } from '../tipi'
import type { Risultato } from '../tipiInterview'
import { controlla, dataOra } from './schema'

export interface Backup {
  app: Dati['app']
  versioneSchema: number
  esportatoIl: string
  stati: Stato[]
  tentativi: Tentativo[]
  bozze: Bozza[]
  interview?: Risultato[] // manca nei backup di prima della sezione Interview
}

export function creaBackup(dati: Dati, interview: Risultato[]): Backup {
  const { app, versioneSchema, stati, tentativi, bozze } = dati
  const esportatoIl = new Date().toISOString()
  return { app, versioneSchema, esportatoIl, stati, tentativi, bozze, interview }
}

/** Legge un backup esportato, oppure una copia di dati/progressi.json. */
export function leggiBackup(contenuto: string): Backup {
  const dati = controlla(contenuto)
  const esportatoIl = dati.esportatoIl ?? dati.salvatoIl
  if (!dataOra(esportatoIl)) throw new Error('Nel file manca la data di esportazione.')
  if (dati.interview !== undefined) leggiRisultati(dati.interview)
  return { ...dati, esportatoIl } as unknown as Backup
}

/** Sostituisce tutti i progressi con quelli del backup. */
export function ripristina(dati: Dati, backup: Backup): Dati {
  const { stati, bozze, esportatoIl } = backup
  const tentativi = backup.tentativi.toSorted((a, b) => a.creatoIl - b.creatoIl)
  return { ...dati, stati, tentativi, bozze, ultimoBackup: esportatoIl }
}
