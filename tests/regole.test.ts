import { describe, expect, it } from 'vitest'
import { PROBLEMA_PER_ID, PROBLEMI } from '../src/data/catalogo'
import { applicaEsito } from '../src/logica/applicaEsito'
import { confrontaIpotesi } from '../src/logica/confrontaIpotesi'
import { aggiungiGiorni, giorniTra, giornoDi, giornoValido } from '../src/logica/date'
import { listaDiOggi, type Voce } from '../src/logica/listaDiOggi'
import type { Esito, Livello, Stato } from '../src/tipi'
import { STATI_PROVA } from './datiProva'

const stato = (livello: Livello, scadenza: string, problemaId = 'p'): Stato => ({
  problemaId,
  livello,
  scadenza,
  ultimoTentativo: '2026-12-01',
})
const dopo = (s: Stato | null, esito: Esito, oggi: string) => {
  const { stato: n } = applicaEsito('p', s, esito, oggi)
  return [n.livello, n.scadenza]
}

describe('livelli di revisione: casi del documento', () => {
  it('nuovo, da solo: dopo 3 giorni', () => {
    expect(dopo(null, 'solo', '2026-12-23')).toEqual([1, '2026-12-26'])
  })
  it('nuovo, con aiuto o soluzione letta: il giorno dopo', () => {
    expect(dopo(null, 'aiuto', '2026-12-23')).toEqual([0, '2026-12-24'])
    expect(dopo(null, 'soluzione', '2026-12-23')).toEqual([0, '2026-12-24'])
  })
  it('livello 2, da solo: 21 giorni', () => {
    expect(dopo(stato(2, '2026-12-24'), 'solo', '2026-12-24')).toEqual([3, '2027-01-14'])
  })
  it('in ritardo di 4 giorni: conta il giorno in cui la fai davvero', () => {
    expect(dopo(stato(1, '2026-12-26'), 'solo', '2026-12-30')).toEqual([2, '2027-01-06'])
  })
  it('livello 3, da solo: 45 giorni', () => {
    expect(dopo(stato(3, '2027-01-04'), 'solo', '2027-01-04')).toEqual([4, '2027-02-18'])
  })
  it('livello 3, con aiuto: ricomincia da 0', () => {
    expect(dopo(stato(3, '2027-01-04'), 'aiuto', '2027-01-04')).toEqual([0, '2027-01-05'])
  })
  it('livello 4, da solo: torna sempre ogni 45 giorni', () => {
    expect(dopo(stato(4, '2027-02-18'), 'solo', '2027-02-18')).toEqual([4, '2027-04-04'])
  })
  it('qualunque livello, soluzione letta: ricomincia da 0', () => {
    for (const l of [0, 1, 2, 3, 4] as Livello[]) {
      expect(dopo(stato(l, '2027-02-18'), 'soluzione', '2027-02-18')).toEqual([0, '2027-02-19'])
    }
  })
  it('prima della scadenza, da solo: non cambia nulla', () => {
    expect(dopo(stato(3, '2027-01-04'), 'solo', '2026-12-28')).toEqual([3, '2027-01-04'])
  })
  it('prima della scadenza, con aiuto: ricomincia da 0', () => {
    expect(dopo(stato(3, '2027-01-04'), 'aiuto', '2026-12-28')).toEqual([0, '2026-12-29'])
  })
})

const breve = (voci: Voce[]) =>
  voci.map((v) => [v.problema.titolo, v.motivo === 'ritardo' ? v.giorni : v.motivo])

describe('lista di oggi: casi del documento', () => {
  const iniziali = STATI_PROVA
  const conEsito = (stati: Stato[], id: string, oggi: string) => {
    const vecchio = stati.find((s) => s.problemaId === id) ?? null
    return [
      ...stati.filter((s) => s.problemaId !== id),
      applicaEsito(id, vecchio, 'solo', oggi).stato,
    ]
  }

  it('24 dicembre con i dati di prova', () => {
    expect(breve(listaDiOggi(PROBLEMI, iniziali, false, '2026-12-24'))).toEqual([
      ['3Sum', 'oggi'],
      ['Best Time to Buy and Sell Stock', 'oggi'],
      ['Minimum Window Substring', 'nuovo'],
    ])
  })
  it('fatto il nuovo per primo, il successivo aspetta la fine delle revisioni', () => {
    const stati = conEsito(iniziali, 'minimum-window-substring', '2026-12-24')
    expect(breve(listaDiOggi(PROBLEMI, stati, true, '2026-12-24'))).toEqual([
      ['3Sum', 'oggi'],
      ['Best Time to Buy and Sell Stock', 'oggi'],
    ])
  })
  it('finito tutto, compare il prossimo nuovo', () => {
    let stati = conEsito(iniziali, 'minimum-window-substring', '2026-12-24')
    stati = conEsito(stati, '3sum', '2026-12-24')
    stati = conEsito(stati, 'best-time-to-buy-and-sell-stock', '2026-12-24')
    expect(breve(listaDiOggi(PROBLEMI, stati, true, '2026-12-24'))).toEqual([
      ['Sliding Window Maximum', 'nuovo'],
    ])
  })
  it('25 dicembre, se il 24 hai fatto solo 3Sum: il nuovo è sempre lo stesso', () => {
    const stati = conEsito(iniziali, '3sum', '2026-12-24')
    expect(breve(listaDiOggi(PROBLEMI, stati, false, '2026-12-25'))).toEqual([
      ['Best Time to Buy and Sell Stock', 1],
      ['Longest Repeating Character Replacement', 'oggi'],
      ['Minimum Window Substring', 'nuovo'],
    ])
  })
  it('le arretrate vanno dalla più vecchia, senza un tetto', () => {
    const voci = listaDiOggi(PROBLEMI, iniziali, false, '2027-02-01')
    expect(voci).toHaveLength(19)
    const ritardi = voci.flatMap((v) => (v.motivo === 'ritardo' ? [v.giorni] : []))
    expect(ritardi).toEqual([...ritardi].sort((a, b) => b - a))
    expect(voci.at(-1)?.motivo).toBe('nuovo')
  })
  it('tutti i 150 iniziati e nessuna revisione: lista vuota', () => {
    const stati = PROBLEMI.map((p) => stato(4, '2027-06-01', p.id))
    expect(listaDiOggi(PROBLEMI, stati, false, '2027-05-01')).toEqual([])
  })
})

describe('ipotesi', () => {
  const confronta = (id: string, pattern: string, tempo: string, spazio: string) =>
    confrontaIpotesi(PROBLEMA_PER_ID.get(id)!, { pattern, tempo, spazio })

  it('giuste solo se tempo e spazio sono entrambi giusti', () => {
    expect(confronta('3sum', 'two-pointers', 'O(n²)', 'O(1)')).toMatchObject({
      pattern: true,
      complessita: true,
    })
    expect(confronta('3sum', 'stack', 'O(n²)', 'O(n)')).toMatchObject({
      pattern: false,
      tempo: true,
      spazio: false,
      complessita: false,
    })
  })
  it('non mescola tempo e spazio di due soluzioni diverse', () => {
    const id = 'longest-palindromic-substring'
    expect(confronta(id, 'dp-1d', 'O(n)', 'O(n)').complessita).toBe(true)
    expect(confronta(id, 'dp-1d', 'O(n²)', 'O(1)').complessita).toBe(true)
    expect(confronta(id, 'dp-1d', 'O(n)', 'O(1)').complessita).toBe(false)
  })
  it('"non lo so" vale come sbagliato', () => {
    expect(confronta('two-sum', 'non-so', 'non-so', 'non-so')).toMatchObject({
      pattern: false,
      complessita: false,
      corretta: { tempo: 'O(n)', spazio: 'O(n)' },
    })
  })
})

describe('date', () => {
  it('passa indenne dal cambio dell’ora, dai mesi e dagli anni', () => {
    expect(aggiungiGiorni('2027-03-27', 1)).toBe('2027-03-28')
    expect(aggiungiGiorni('2027-03-28', 1)).toBe('2027-03-29')
    expect(aggiungiGiorni('2028-02-28', 1)).toBe('2028-02-29')
    expect(giorniTra('2026-12-24', '2027-01-04')).toBe(11)
    expect(giorniTra('2027-10-30', '2027-11-01')).toBe(2)
  })
  it('usa il giorno locale, anche subito dopo mezzanotte', () => {
    expect(giornoDi(new Date(2026, 11, 24, 0, 5))).toBe('2026-12-24')
    expect(giornoDi(new Date(2026, 11, 24, 23, 55))).toBe('2026-12-24')
  })
  it('riconosce le date non valide', () => {
    expect(giornoValido('2026-02-30')).toBe(false)
    expect(giornoValido('24/12/2026')).toBe(false)
    expect(giornoValido('2026-12-24')).toBe(true)
  })
})
