import type { Difficolta } from './tipi'

export type StatoSfida = 'nuova' | 'in-corso' | 'risolta' | 'arresa'

/** Una sfida nell'elenco della pagina Interview. */
export interface SchedaSfida {
  id: string
  titolo: string
  livello: Difficolta
  descrizione: string
  tecnologie: string[]
  stato: StatoSfida
  secondi: number
}

/** Una consegna riuscita. Stanno tutte in dati/interview.json. */
export interface Risultato {
  id: string
  sfida: string
  consegnataIl: string // data e ora ISO
  secondi: number
  messaggi: number // quante volte hai scritto all'AI
}

export interface MessaggioChat {
  da: 'tu' | 'ai'
  testo: string
}

export interface Prova {
  classe: string
  nome: string
  passata: boolean
  messaggio: string
}

export interface StatoTest {
  inCorso: boolean
  quando: number | null // ora dell'ultimo risultato
  nonPartiti: boolean // Maven è finito senza risultati: di solito il codice non compila
  prove: Prova[]
}

export interface EsitoConsegna {
  riuscita: boolean
  secondi: number
  prove: Prova[]
  errore: string // perché i test non sono partiti
}

export interface InfoTerminale {
  id: string
  nome: string
  occupato: boolean // c'è un comando in corso
}

/** Quanti file aperti legge l'AI, oltre a quello davanti: gli ultimi. */
export const ALTRI_APERTI = 6

/** Ciò che hai aperto quando scrivi all'AI. */
export interface Contesto {
  file: { percorso: string; riga: number; selezione: string } | null // quello davanti
  altri: string[] // gli altri file aperti
  terminale: { nome: string; testo: string } | null
}

export interface FileCambiato {
  percorso: string
  versione: string | null // null: il file non c'è più
}

/** Dal server alla pagina. */
export type Notizia =
  | {
      t: 'inizio'
      titolo: string
      anteprima: string | null
      readme: string
      stato: StatoSfida
      ms: number
      elenco: string[]
      terminali: InfoTerminale[]
      test: StatoTest
      chat: MessaggioChat[]
      inArrivo: string | null // la risposta che l'AI sta scrivendo
    }
  | { t: 'tempo'; ms: number; scorre: boolean }
  | { t: 'stato'; stato: StatoSfida }
  | { t: 'elenco'; elenco: string[] }
  | { t: 'cambiati'; file: FileCambiato[] }
  | { t: 'terminali'; terminali: InfoTerminale[] }
  | { t: 'uscita'; id: string; dati: string; daCapo?: boolean }
  | { t: 'test'; test: StatoTest }
  | { t: 'chat'; chat: MessaggioChat[]; inArrivo: string | null }
  | { t: 'pezzo'; testo: string }
  | { t: 'senza-risposta'; motivo: string } // la domanda non è entrata nella chat
  | { t: 'avviso'; testo: string }

/** Dalla pagina al server. */
export type Ordine =
  | { t: 'apri' }
  | { t: 'chiudi'; id: string }
  | { t: 'scrivi'; id: string; dati: string }
  | { t: 'misura'; id: string; colonne: number; righe: number }
  | { t: 'test' }
  | { t: 'chiedi'; testo: string; contesto: Contesto }
  | { t: 'ferma' }

export interface Bug {
  titolo: string
  file: string
  spiegazione: string
}

/** Un file com'era all'inizio, come l'hai lasciato tu e nella correzione di riferimento. */
export interface Confronto {
  percorso: string
  prima: string
  tuo: string
  riferimento: string | null // null: lì non c'era nulla da correggere
}

export interface Soluzione {
  titolo: string
  bug: Bug[]
  confronti: Confronto[]
}
