import type { Giorno } from '../tipi'

// I giorni sono testo 'AAAA-MM-GG' in ora locale: si confrontano come stringhe.
// I calcoli passano da mezzogiorno UTC, così il cambio dell'ora non sposta mai la data.

const due = (n: number) => String(n).padStart(2, '0')

export function giornoDi(data: Date): Giorno {
  return `${data.getFullYear()}-${due(data.getMonth() + 1)}-${due(data.getDate())}`
}

function inUtc(giorno: Giorno): Date {
  return new Date(`${giorno}T12:00:00Z`)
}

export function giornoValido(testo: unknown): testo is Giorno {
  if (typeof testo !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(testo)) return false
  const data = inUtc(testo)
  return !Number.isNaN(data.getTime()) && data.toISOString().slice(0, 10) === testo
}

export function aggiungiGiorni(giorno: Giorno, quanti: number): Giorno {
  const data = inUtc(giorno)
  data.setUTCDate(data.getUTCDate() + quanti)
  return data.toISOString().slice(0, 10)
}

/** Giorni da `da` ad `a`: positivo se `a` viene dopo. */
export function giorniTra(da: Giorno, a: Giorno): number {
  return Math.round((inUtc(a).getTime() - inUtc(da).getTime()) / 86_400_000)
}

const formato = (opzioni: Intl.DateTimeFormatOptions) =>
  new Intl.DateTimeFormat('it-IT', { timeZone: 'UTC', ...opzioni })

const LUNGA = formato({ weekday: 'long', day: 'numeric', month: 'long' })
const MEDIA = formato({ day: 'numeric', month: 'long' })
const MEDIA_ANNO = formato({ day: 'numeric', month: 'long', year: 'numeric' })
const BREVE = formato({ day: 'numeric', month: 'short', year: 'numeric' })

/** "mercoledì 23 dicembre" */
export const dataLunga = (g: Giorno) => LUNGA.format(inUtc(g))
/** "23 dicembre", con l'anno se è diverso da quello di riferimento */
export const dataMedia = (g: Giorno, oggi: Giorno) =>
  (g.slice(0, 4) === oggi.slice(0, 4) ? MEDIA : MEDIA_ANNO).format(inUtc(g))
/** "23 dic 2026" */
export const dataBreve = (g: Giorno) => BREVE.format(inUtc(g))
