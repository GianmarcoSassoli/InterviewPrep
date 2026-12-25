import { describe, expect, it } from 'vitest'
import { PROBLEMI } from '../src/data/catalogo'
import { PATTERN } from '../src/data/pattern'
import { creaBackup, leggiBackup, ripristina } from '../src/db/backup'
import { datiIniziali, leggiDati } from '../src/db/schema'
import {
  aggiornaModulo,
  annullaTentativo,
  confermaIpotesi,
  salvaTentativo,
  type CampiTentativo,
} from '../src/db/tentativi'
import { calcolaStatistiche } from '../src/logica/statistiche'
import type { Dati } from '../src/tipi'
import { datiProva } from './datiProva'

const IPOTESI = { pattern: 'two-pointers', tempo: 'O(n²)', spazio: 'O(1)' }
const OGGI = '2026-12-24'
const campi = (altri: Partial<CampiTentativo> = {}): CampiTentativo => ({
  id: crypto.randomUUID(),
  esito: 'solo',
  minuti: 18,
  errore: null,
  nota: '',
  ...altri,
})
const fai = (dati: Dati, problema: string, altri: Partial<CampiTentativo> = {}) =>
  salvaTentativo(confermaIpotesi(dati, problema, IPOTESI), problema, campi(altri), OGGI)

const ordinati = (dati: Dati) => ({
  ...dati,
  stati: dati.stati.toSorted((a, b) => a.problemaId.localeCompare(b.problemaId)),
})

describe('tentativi', () => {
  it('si parte senza problemi fatti', () => {
    expect(datiIniziali()).toMatchObject({ stati: [], tentativi: [], bozze: [] })
  })
  it('salvare aggiorna lo stato e chiude la bozza, senza toccare i dati di partenza', () => {
    const prima = datiProva()
    const copia = structuredClone(prima)
    const dopo = fai(prima, '3sum')
    expect(prima).toEqual(copia)
    expect(dopo.tentativi[0].tipo).toBe('revisione')
    expect(dopo.stati.find((s) => s.problemaId === '3sum')).toMatchObject({
      livello: 3,
      scadenza: '2027-01-14',
    })
    expect(dopo.stati).toHaveLength(18)
    expect(dopo.bozze).toHaveLength(0)
  })
  it('senza ipotesi non si salva', () => {
    expect(() => salvaTentativo(datiProva(), '3sum', campi(), OGGI)).toThrow('ipotesi')
  })
  it('le ipotesi confermate non si cambiano', () => {
    const dati = confermaIpotesi(datiProva(), '3sum', IPOTESI)
    expect(() => confermaIpotesi(dati, '3sum', { ...IPOTESI, pattern: 'stack' })).toThrow()
  })
  it('annullare riporta tutto com’era, modulo compreso', () => {
    for (const problema of ['3sum', 'minimum-window-substring']) {
      const modulo = { esito: 'solo', minuti: '18', errore: null, nota: 'x' } as const
      const prima = aggiornaModulo(
        confermaIpotesi(datiProva(), problema, IPOTESI),
        problema,
        modulo,
      )
      const salvati = salvaTentativo(prima, problema, campi({ id: 'a', nota: 'x' }), OGGI)
      expect(ordinati(annullaTentativo(salvati, 'a'))).toEqual(ordinati(prima))
    }
  })
  it('si annulla solo l’ultimo', () => {
    const dati = fai(fai(datiProva(), '3sum', { id: 'primo' }), 'two-sum')
    expect(() => annullaTentativo(dati, 'primo')).toThrow('ultimo')
  })
})

describe('backup', () => {
  it('esporta e importa: progressi identici', () => {
    let dati = fai(datiProva(), '3sum', { nota: 'Duplicati\n"salta"' })
    dati = confermaIpotesi(dati, 'two-sum', IPOTESI)
    const file = JSON.stringify(creaBackup(dati, []))
    const { stati, tentativi, bozze } = ripristina(datiProva(), leggiBackup(file))
    expect({ stati, tentativi, bozze }).toEqual({
      stati: dati.stati,
      tentativi: dati.tentativi,
      bozze: dati.bozze,
    })
  })
  it('accetta anche una copia di progressi.json', () => {
    const dati = fai(datiProva(), '3sum')
    expect(leggiBackup(JSON.stringify(dati)).tentativi).toEqual(dati.tentativi)
  })
  it('rifiuta i file sbagliati con un messaggio chiaro', () => {
    const buono = creaBackup(datiProva(), [])
    const con = (modifica: object) => () => leggiBackup(JSON.stringify({ ...buono, ...modifica }))
    expect(() => leggiBackup('ciao')).toThrow('JSON')
    expect(con({ app: 'altro' })).toThrow('non è un backup')
    expect(con({ versioneSchema: 9 })).toThrow('versione 9')
    expect(con({ tentativi: undefined })).toThrow('tentativi')
    expect(con({ stati: [{ ...buono.stati[0], livello: 7 }] })).toThrow('Riga 1')
    expect(con({ stati: [{ ...buono.stati[0], scadenza: '2026-02-31' }] })).toThrow('Riga 1')
    expect(con({ stati: [buono.stati[0], buono.stati[0]] })).toThrow('doppie')
    expect(con({ esportatoIl: undefined })).toThrow('data')
    expect(() => leggiDati(JSON.stringify(buono))).toThrow('revisione')
  })
})

describe('statistiche', () => {
  it('conta esiti, ipotesi ed errori', () => {
    const dati = fai(fai(datiProva(), '3sum'), 'two-sum', { esito: 'aiuto', errore: 'pattern' })
    const s = calcolaStatistiche(PROBLEMI, PATTERN, dati.stati, dati.tentativi)
    expect(s).toMatchObject({
      fatti: 18,
      solidi: 11, // 3Sum sale a 3, Two Sum scende a 0
      tentativi: 2,
      patternIndovinati: 1,
      complessitaIndovinate: 1,
      errori: [{ errore: 'pattern', quante: 1 }],
    })
    expect(s.perPattern[0]).toMatchObject({ problemi: 9, fatti: 9, tentativi: 1, daSolo: 0 })
  })
})
