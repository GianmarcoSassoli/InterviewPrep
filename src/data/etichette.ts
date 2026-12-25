import type { Difficolta, Errore, Esito } from '../tipi'

export const NON_SO = 'non-so'

export const DIFFICOLTA: Record<Difficolta, string> = { E: 'Easy', M: 'Medium', H: 'Hard' }

export const ESITI: Record<Esito, string> = {
  solo: 'Da solo',
  aiuto: 'Con aiuto',
  soluzione: 'Soluzione letta',
}

export const ERRORI: Record<Errore, string> = {
  pattern: 'Non ho riconosciuto il pattern',
  edge: 'Casi limite mancati',
  offbyone: 'Errori di indice (off-by-one)',
  complexity: 'Troppo lento, complessità sbagliata',
  impl: 'Idea giusta, non sono riuscito a scriverla',
  ds: 'Non conoscevo la struttura dati',
  time: 'Tempo finito',
}

/** Elenco uguale per ogni problema, così non suggerisce la risposta. */
export const COMPLESSITA: { gruppo: string; valori: string[] }[] = [
  {
    gruppo: 'Una dimensione',
    valori: ['O(1)', 'O(log n)', 'O(n)', 'O(n log n)', 'O(n²)', 'O(n² log n)', 'O(n³)'],
  },
  {
    gruppo: 'Più dimensioni',
    valori: ['O(k)', 'O(log k)', 'O(h)', 'O(m + n)', 'O(n log k)', 'O(n·k)', 'O(n·k²)', 'O(m·n)'],
  },
  { gruppo: 'Grafi', valori: ['O(V)', 'O(V + E)', 'O(E log V)', 'O(k·E)'] },
  {
    gruppo: 'Esponenziali',
    valori: ['O(2ⁿ)', 'O(n·2ⁿ)', 'O(4ⁿ)', 'O(m·n·4ᵏ)', 'O(n!)', 'O(n·n!)'],
  },
]
