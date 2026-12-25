// ---------- Contenuti di sola lettura (src/data) ----------

export type Difficolta = 'E' | 'M' | 'H'

export interface Pattern {
  id: string
  nome: string
  ordine: number
  segnali: string[]
  idea: string
  template: { titolo: string; codiceJava: string }[]
  consigliJava: string[]
}

/** Una soluzione accettata. Ogni elenco contiene forme equivalenti: la prima è quella mostrata. */
export interface Soluzione {
  tempo: string[]
  spazio: string[]
}

export interface Problema {
  id: string // slug LeetCode
  titolo: string
  difficolta: Difficolta
  ordine: number // 1..150, ordine NeetCode
  url: string
  urlAlternativo?: string // per i problemi Premium
  video: string // spiegazione di NeetCode su YouTube
  patternId: string // mai mostrato prima del salvataggio
  patternAccettati: string[]
  soluzioni: Soluzione[] // la prima è la più efficiente
  approccio: string
}

// ---------- Dati prodotti da te (dati/progressi.json) ----------

export type Livello = 0 | 1 | 2 | 3 | 4
export type Esito = 'solo' | 'aiuto' | 'soluzione'
export type Tipo = 'nuovo' | 'revisione' | 'anticipo'
export type Errore = 'pattern' | 'edge' | 'offbyone' | 'complexity' | 'impl' | 'ds' | 'time'

/** Le date sono sempre giorni locali nel formato 'AAAA-MM-GG'. */
export type Giorno = string

export interface Stato {
  problemaId: string
  livello: Livello
  scadenza: Giorno
  ultimoTentativo: Giorno
}

export interface Ipotesi {
  pattern: string // id del pattern oppure NON_SO
  tempo: string
  spazio: string
}

export interface Modulo {
  esito: Esito | null
  minuti: string // testo del campo, così come lo scrivi
  errore: Errore | null
  nota: string
}

/** Ipotesi confermate, tentativo non ancora salvato. */
export interface Bozza {
  problemaId: string
  ipotesi: Ipotesi
  modulo: Modulo
}

export interface Tentativo {
  id: string
  problemaId: string
  data: Giorno
  creatoIl: number // ordina i tentativi dello stesso giorno
  tipo: Tipo
  ipotesi: Ipotesi
  esito: Esito
  minuti: number
  errore: Errore | null // null = nessun errore
  nota: string
  statoPrima: Stato | null // serve per annullare
}

/** Il contenuto di dati/progressi.json. */
export interface Dati {
  app: 'interview-prep'
  versioneSchema: number
  revisione: number // cresce di 1 a ogni salvataggio
  salvatoIl: string // data e ora ISO
  ultimoBackup: string | null
  stati: Stato[]
  tentativi: Tentativo[] // dal più vecchio al più recente
  bozze: Bozza[]
}
