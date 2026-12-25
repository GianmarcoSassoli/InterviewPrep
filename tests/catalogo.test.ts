import { describe, expect, it } from 'vitest'
import { PATTERN_PER_ID, PROBLEMA_PER_ID, PROBLEMI } from '../src/data/catalogo'
import { COMPLESSITA } from '../src/data/etichette'
import { PATTERN } from '../src/data/pattern'

describe('catalogo NeetCode 150', () => {
  it('ha i conteggi attesi per pattern', () => {
    const conteggi = PATTERN.map((p) => PROBLEMI.filter((x) => x.patternId === p.id).length)
    expect(conteggi).toEqual([9, 5, 6, 7, 7, 11, 15, 7, 6, 9, 3, 13, 6, 12, 11, 8, 8, 7])
    expect(PROBLEMI).toHaveLength(150)
  })
  it('è in ordine, senza doppioni e con i link giusti', () => {
    expect(PROBLEMI.map((p) => p.ordine)).toEqual(PROBLEMI.map((_, i) => i + 1))
    expect(PROBLEMA_PER_ID.size).toBe(150)
    for (const p of PROBLEMI) expect(p.url).toBe(`https://leetcode.com/problems/${p.id}/`)
    expect(PROBLEMI.filter((p) => p.urlAlternativo)).toHaveLength(7)
  })
  it('ogni problema ha il suo video, diverso dagli altri', () => {
    for (const p of PROBLEMI) {
      expect(p.video).toMatch(/^https:\/\/www\.youtube\.com\/watch\?v=[\w-]{11}$/)
    }
    expect(new Set(PROBLEMI.map((p) => p.video)).size).toBe(150)
  })
  it('ogni complessità e ogni pattern si possono scegliere dagli elenchi', () => {
    const scelte = new Set(COMPLESSITA.flatMap((g) => g.valori))
    for (const p of PROBLEMI) {
      expect(PATTERN_PER_ID.has(p.patternId)).toBe(true)
      for (const a of p.patternAccettati) expect(PATTERN_PER_ID.has(a)).toBe(true)
      expect(p.soluzioni.length).toBeGreaterThan(0)
      expect(p.approccio).not.toBe('')
      for (const s of p.soluzioni) {
        expect(s.tempo.length * s.spazio.length).toBeGreaterThan(0)
        for (const c of [...s.tempo, ...s.spazio]) expect(scelte, `${p.id}: ${c}`).toContain(c)
      }
    }
  })
  it('non c’è un’opzione che non serva a nessun problema', () => {
    const usate = new Set(
      PROBLEMI.flatMap((p) => p.soluzioni.flatMap((s) => [...s.tempo, ...s.spazio])),
    )
    expect(COMPLESSITA.flatMap((g) => g.valori).filter((c) => !usate.has(c))).toEqual([])
  })
})

describe('schede pattern', () => {
  it('sono 18, complete e in ordine', () => {
    expect(PATTERN.map((p) => p.ordine)).toEqual(PATTERN.map((_, i) => i + 1))
    expect(PATTERN).toHaveLength(18)
    for (const p of PATTERN) {
      expect(p.segnali.length).toBeGreaterThan(1)
      expect(p.template.length).toBeGreaterThan(1)
      expect(p.consigliJava.length).toBeGreaterThan(2)
    }
  })
  it('non citano i problemi che usano il pattern', () => {
    // Nomi troppo generici per essere un indizio: coincidono con il pattern o la tecnica.
    const generici = ['Binary Search']
    for (const scheda of PATTERN) {
      const testo = JSON.stringify(scheda)
      for (const p of PROBLEMI.filter((x) => !generici.includes(x.titolo))) {
        expect(testo.includes(p.titolo), `${scheda.id} cita ${p.titolo}`).toBe(false)
      }
    }
  })
})
