import type { Difficolta } from './tipi'

/** chatbot: trovi i bug con un assistente. agent: ticket in fila, test scritti da te e un agente. */
export type Modalita = 'chatbot' | 'agent'

/** finita: solo per le sfide agent, quando hai chiuso o saltato l'ultimo ticket. */
export type StatoSfida = 'nuova' | 'in-corso' | 'risolta' | 'arresa' | 'finita'

/** Una sfida nell'elenco della pagina Interview. */
export interface SchedaSfida {
  id: string
  modalita: Modalita
  titolo: string
  livello: Difficolta
  descrizione: string
  tecnologie: string[]
  stato: StatoSfida
  secondi: number
  ticket: ConteggioTicket | null // null: sfida chatbot
}

export interface ConteggioTicket {
  chiusi: number
  totali: number
}

/** Una consegna riuscita, o una prova agent finita. Stanno tutte in dati/interview.json. */
export interface Risultato {
  id: string
  sfida: string
  consegnataIl: string // data e ora ISO
  secondi: number
  messaggi: number // quante volte hai scritto all'AI
  ticket?: ConteggioTicket // solo prove agent
  recap?: Recap | null // null: non ancora scritto
}

export interface MessaggioChat {
  da: 'tu' | 'ai'
  testo: string
  ticket?: number // solo nelle sfide agent
  modo?: Modo // la modalità scelta quando hai scritto
  passi?: string[] // cosa ha fatto l'agente prima di rispondere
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

// ---------- Sfide agent ----------

export type Modo = 'ask' | 'plan' | 'agent'

export interface Ticket {
  numero: number
  testo: string
  stato: 'aperto' | 'chiuso' | 'saltato'
}

/** Una modifica dell'agente: resta in attesa finché non decidi. */
export interface Proposta {
  id: string
  ticket: number
  percorso: string
  prima: string | null // null: file nuovo
  dopo: string
  stato: 'attesa' | 'accettata' | 'rifiutata' | 'annullata'
  motivo: string // perché l'hai rifiutata
}

/** Ciò che la pagina di lavoro sa di una sfida agent. */
export interface VistaAgent {
  ticket: Ticket[] // solo quelli già arrivati
  totali: number
  pm: MessaggioChat[]
  pmScrive: boolean
  passi: string[] // cosa sta facendo l'agente adesso
  proposta: Proposta | null // quella che aspetta la tua decisione
}

export interface Controllo {
  passato: boolean | null // null: non si è potuto fare
  testo: string
  prove: Prova[] // i test che falliscono, se si possono vedere
}

/** La consegna di un ticket: quattro controlli, devono passare tutti. */
export interface EsitoTicket {
  chiuso: boolean
  finita: boolean // era l'ultimo ticket
  controlli: { nome: string; esito: Controllo }[]
  errore: string // perché il codice non compila
}

/** Quanto valgono i test che hai scritto, misurato lanciandoli. */
export interface Misura {
  scritti: number // test nuovi o cambiati
  sbagliati: string[] // falliscono sulla soluzione di riferimento
  nonProvabili: string[] // file che usano metodi creati da te
  casi: { ticket: number; caso: string; coperto: boolean }[]
}

export interface Numeri {
  secondi: number
  ticket: ConteggioTicket
  casi: { coperti: number; totali: number }
  modifiche: { accettate: number; rifiutate: number }
  righe: { tue: number; agente: number }
  messaggi: { agente: number; pm: number }
}

export type Giudizio = 'bene' | 'migliorare' | 'manca' | 'nv'

export interface Recap {
  numeri: Numeri
  casi: Misura['casi']
  criteri: { criterio: string; giudizio: Giudizio; perche: string; prova: string }[]
  migliorare: string[]
  richiesta: { originale: string; riscritta: string } | null
}

/** La pagina dopo l'ultimo ticket. Le domande arrivano prima del recap. */
export interface VistaFinale {
  titolo: string
  fase: 'domande' | 'recap' | 'pronto'
  domande: { domanda: string; risposta: string }[] | null // null: non ancora scritte
  inCorso: boolean // l'Interviewer sta scrivendo
  problema: string // perché non ha risposto
  recap: Recap | null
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
      agent: VistaAgent | null // null: sfida chatbot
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
  | { t: 'senza-risposta'; motivo: string; pm?: boolean } // la domanda non è entrata nella chat
  | { t: 'avviso'; testo: string }
  | { t: 'agent'; agent: VistaAgent }

/** Dalla pagina al server. */
export type Ordine =
  | { t: 'apri' }
  | { t: 'chiudi'; id: string }
  | { t: 'scrivi'; id: string; dati: string }
  | { t: 'misura'; id: string; colonne: number; righe: number }
  | { t: 'test' }
  | { t: 'chiedi'; testo: string; contesto: Contesto; modo?: Modo }
  | { t: 'chiedi-pm'; testo: string }
  | { t: 'decidi'; id: string; accetta: boolean; motivo: string }
  | { t: 'ferma' }

export interface Bug {
  ticket?: number // solo nelle sfide agent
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
  ticket: string[] // vuoto: sfida chatbot
  bug: Bug[]
  confronti: Confronto[]
}
