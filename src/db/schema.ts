import { PROBLEMA_PER_ID } from '../data/catalogo'
import { ERRORI, ESITI } from '../data/etichette'
import { giornoValido } from '../logica/date'
import type { Dati } from '../tipi'

export const APP = 'interview-prep'
export const VERSIONE_SCHEMA = 1

/** Il punto di partenza: nessun problema fatto. */
export function datiIniziali(): Dati {
  return {
    app: APP,
    versioneSchema: VERSIONE_SCHEMA,
    revisione: 0,
    salvatoIl: new Date().toISOString(),
    ultimoBackup: null,
    stati: [],
    tentativi: [],
    bozze: [],
  }
}

// ---------- Controlli su ciò che arriva da un file ----------

type Oggetto = Record<string, unknown>
const oggetto = (x: unknown): x is Oggetto =>
  typeof x === 'object' && x !== null && !Array.isArray(x)
const testo = (x: unknown): x is string => typeof x === 'string'
const problemaNoto = (x: unknown) => testo(x) && PROBLEMA_PER_ID.has(x)
export const dataOra = (x: unknown): x is string => testo(x) && !Number.isNaN(Date.parse(x))

const statoOk = (x: unknown) =>
  oggetto(x) &&
  problemaNoto(x.problemaId) &&
  [0, 1, 2, 3, 4].includes(x.livello as number) &&
  giornoValido(x.scadenza) &&
  giornoValido(x.ultimoTentativo)

const ipotesiOk = (x: unknown) =>
  oggetto(x) && testo(x.pattern) && testo(x.tempo) && testo(x.spazio)
const esitoOk = (x: unknown) => testo(x) && x in ESITI
const erroreOk = (x: unknown) => x === null || (testo(x) && x in ERRORI)

const tentativoOk = (x: unknown) =>
  oggetto(x) &&
  testo(x.id) &&
  problemaNoto(x.problemaId) &&
  giornoValido(x.data) &&
  Number.isFinite(x.creatoIl) &&
  ['nuovo', 'revisione', 'anticipo'].includes(x.tipo as string) &&
  ipotesiOk(x.ipotesi) &&
  esitoOk(x.esito) &&
  Number.isInteger(x.minuti) &&
  (x.minuti as number) > 0 &&
  erroreOk(x.errore) &&
  testo(x.nota) &&
  (x.statoPrima === null || statoOk(x.statoPrima))

const bozzaOk = (x: unknown) =>
  oggetto(x) &&
  problemaNoto(x.problemaId) &&
  ipotesiOk(x.ipotesi) &&
  oggetto(x.modulo) &&
  (x.modulo.esito === null || esitoOk(x.modulo.esito)) &&
  testo(x.modulo.minuti) &&
  erroreOk(x.modulo.errore) &&
  testo(x.modulo.nota)

/** Controlla le parti comuni a progressi e backup. Lancia un errore leggibile se qualcosa non torna. */
export function controlla(contenuto: string): Oggetto {
  let dati: unknown
  try {
    dati = JSON.parse(contenuto)
  } catch {
    throw new Error('Il file non è un JSON valido.')
  }
  if (!oggetto(dati) || dati.app !== APP) {
    throw new Error('Il file non è un backup di InterviewPrep.')
  }
  if (dati.versioneSchema !== VERSIONE_SCHEMA) {
    throw new Error(
      `Il file ha la versione ${String(dati.versioneSchema)}, l'app legge la ${VERSIONE_SCHEMA}.`,
    )
  }
  const sezioni = [
    ['stati', statoOk, 'problemaId'],
    ['tentativi', tentativoOk, 'id'],
    ['bozze', bozzaOk, 'problemaId'],
  ] as const
  for (const [nome, valida, chiave] of sezioni) {
    const righe = dati[nome]
    if (!Array.isArray(righe)) throw new Error(`Nel file manca la sezione "${nome}".`)
    const sbagliata = righe.findIndex((r) => !valida(r))
    if (sbagliata >= 0) throw new Error(`Riga ${sbagliata + 1} non valida nella sezione "${nome}".`)
    if (new Set(righe.map((r) => r[chiave])).size !== righe.length) {
      throw new Error(`Righe doppie nella sezione "${nome}".`)
    }
  }
  return dati
}

export function leggiDati(contenuto: string): Dati {
  const dati = controlla(contenuto)
  if (!Number.isInteger(dati.revisione)) throw new Error('Nel file manca la revisione.')
  return { ultimoBackup: null, ...dati } as unknown as Dati
}
