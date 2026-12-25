import 'fake-indexeddb/auto'
import { mkdtemp, readdir, readFile, rm, writeFile } from 'node:fs/promises'
import { createServer, type Server } from 'node:http'
import type { AddressInfo } from 'node:net'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { gestisci } from '../server/salvaSuFile'
import { Archivio, type Rete } from '../src/db/archivio'
import { leggiDati } from '../src/db/schema'
import {
  aggiornaModulo,
  annullaTentativo,
  confermaIpotesi,
  salvaTentativo,
} from '../src/db/tentativi'
import { leggiVecchio, unisci, type VecchiDati } from '../src/db/vecchioDatabase'
import type { Dati } from '../src/tipi'
import { datiProva } from './datiProva'

const IPOTESI = { pattern: 'two-pointers', tempo: 'O(n²)', spazio: 'O(1)' }
const OGGI = '2026-12-24'
const tentativo = (problema: string, id = problema) => (dati: Dati) =>
  salvaTentativo(
    confermaIpotesi(dati, problema, IPOTESI),
    problema,
    { id, esito: 'solo', minuti: 10, errore: null, nota: '' },
    OGGI,
  )

let cartella: string
let percorso: string
let server: Server
let indirizzo: string

beforeEach(async () => {
  cartella = await mkdtemp(join(tmpdir(), 'prep-'))
  percorso = join(cartella, 'dati', 'progressi.json')
  const gestore = gestisci(percorso)
  server = createServer((rq, rs) => void gestore(rq, rs))
  await new Promise<void>((ok) => server.listen(0, '127.0.0.1', ok))
  indirizzo = `http://127.0.0.1:${(server.address() as AddressInfo).port}`
})
afterEach(async () => {
  vi.useRealTimers()
  server.closeAllConnections()
  server.close()
  await rm(cartella, { recursive: true })
})

const rete = (): Rete => ({
  async leggi() {
    const testo = await (await fetch(indirizzo)).text()
    return testo === 'null' ? null : leggiDati(testo)
  },
  async scrivi(dati) {
    const r = await fetch(indirizzo, { method: 'PUT', body: JSON.stringify(dati) })
    if (r.status !== 200 && r.status !== 409) throw new Error(await r.text())
    return r.status === 200
  },
})
const browser = async (r = rete()) => {
  const a = new Archivio(r)
  await a.avvia()
  return a
}
const nelFile = async () => leggiDati(await readFile(percorso, 'utf8'))
const fatti = (dati: Dati | null) => dati!.tentativi.map((t) => t.id)

describe('progressi nel file', () => {
  it('un secondo browser vede ciò che ha salvato il primo', async () => {
    const uno = await browser()
    uno.modifica(tentativo('3sum'))
    expect(fatti(uno.istantanea().dati)).toEqual(['3sum']) // si vede subito
    await uno.salva()
    expect(fatti(await nelFile())).toEqual(['3sum'])
    expect(uno.istantanea().daSalvare).toBe(false)
    expect(fatti((await browser()).istantanea().dati)).toEqual(['3sum'])
    expect(await readdir(join(cartella, 'dati'))).toEqual(['progressi.json'])
  })
  it('con due browser aperti insieme non si perde nessun tentativo', async () => {
    const [uno, due] = [await browser(), await browser()]
    uno.modifica(tentativo('3sum'))
    await uno.salva()
    due.modifica(tentativo('two-sum')) // non sa ancora di 3Sum
    await due.salva()
    expect(fatti(await nelFile())).toEqual(['3sum', 'two-sum'])
    expect(fatti(due.istantanea().dati)).toEqual(['3sum', 'two-sum'])
    await uno.aggiorna()
    expect(fatti(uno.istantanea().dati)).toEqual(['3sum', 'two-sum'])
  })
  it('scritture contemporanee: si salvano tutte', async () => {
    const tutti = await Promise.all(Array.from({ length: 5 }, () => browser()))
    const problemi = ['3sum', 'two-sum', 'min-stack', 'car-fleet', 'jump-game']
    tutti.forEach((b, i) => b.modifica(tentativo(problemi[i])))
    await Promise.all(tutti.map((b) => b.salva()))
    expect(fatti(await nelFile()).sort()).toEqual([...problemi].sort())
    expect((await nelFile()).revisione).toBe(5)
  })
  it('modifiche rapide di fila finiscono tutte nel file', async () => {
    const uno = await browser()
    uno.modifica((d) => confermaIpotesi(d, '3sum', IPOTESI))
    for (const nota of ['a', 'ab', 'abc']) {
      const modulo = { esito: null, minuti: '', errore: null, nota }
      uno.modifica((d) => aggiornaModulo(d, '3sum', modulo), { rimanda: true })
    }
    await uno.salva()
    expect((await nelFile()).bozze[0].modulo.nota).toBe('abc')
  })
  it('un’operazione impossibile non cambia nulla', async () => {
    const uno = await browser()
    const prima = uno.istantanea()
    expect(() => uno.modifica((d) => annullaTentativo(d, 'x'))).toThrow()
    expect(uno.istantanea()).toBe(prima)
  })
  it('se il server si ferma avvisa, tiene la modifica e la salva appena torna', async () => {
    vi.useFakeTimers({ toFake: ['setTimeout', 'clearTimeout'] })
    let acceso = true
    const vera = rete()
    const uno = await browser({
      leggi: () => (acceso ? vera.leggi() : Promise.reject(new Error('spento'))),
      scrivi: (d) => (acceso ? vera.scrivi(d) : Promise.reject(new Error('spento'))),
    })
    acceso = false
    uno.modifica(tentativo('3sum'))
    await uno.salva()
    expect(uno.istantanea()).toMatchObject({ errore: 'spento', daSalvare: true })
    expect(fatti(uno.istantanea().dati)).toEqual(['3sum'])
    acceso = true
    vi.advanceTimersByTime(3000)
    await uno.salva()
    expect(uno.istantanea()).toMatchObject({ errore: null, daSalvare: false })
    expect(fatti(await nelFile())).toEqual(['3sum'])
  })
  it('un file rovinato non viene mai sovrascritto', async () => {
    const uno = await browser()
    uno.modifica(tentativo('3sum'))
    await uno.salva()
    await writeFile(percorso, '{ rotto')
    const due = await browser()
    expect(due.istantanea().dati).toBeNull()
    expect(due.istantanea().errore).toContain('JSON')
    uno.modifica(tentativo('two-sum'))
    await uno.salva()
    expect(uno.istantanea().errore).not.toBeNull()
    expect(await readFile(percorso, 'utf8')).toBe('{ rotto')
  })
  it('rifiuta le richieste di altri siti', async () => {
    const r = await fetch(indirizzo, { headers: { Origin: 'https://example.com' } })
    expect(r.status).toBe(403)
  })
})

describe('recupero dalla prima versione', () => {
  const vecchi = (...problemi: string[]): VecchiDati =>
    problemi.reduce((d, p) => tentativo(p, `vecchio-${p}`)(d), datiProva())

  it('se il file è nuovo prende tutto dal browser', () => {
    const v = vecchi('3sum', 'minimum-window-substring')
    const dati = unisci(datiProva(), v)
    expect(fatti(dati)).toEqual(['vecchio-3sum', 'vecchio-minimum-window-substring'])
    expect(new Map(dati.stati.map((s) => [s.problemaId, s]))).toEqual(
      new Map(v.stati.map((s) => [s.problemaId, s])),
    )
  })
  it('se il file ha già altri tentativi li tiene tutti, e vale il più recente', () => {
    const v = vecchi('3sum', 'two-sum')
    const file = salvaTentativo(
      confermaIpotesi(datiProva(), '3sum', IPOTESI),
      '3sum',
      { id: 'nuovo', esito: 'soluzione', minuti: 5, errore: null, nota: '' },
      '2026-12-25',
    )
    file.tentativi[0].creatoIl += 60_000
    const dati = unisci(file, v)
    expect(fatti(dati)).toEqual(['vecchio-3sum', 'vecchio-two-sum', 'nuovo'])
    const stato = (id: string) => dati.stati.find((s) => s.problemaId === id)
    expect(stato('3sum')?.livello).toBe(0) // dal file
    expect(stato('two-sum')?.ultimoTentativo).toBe(OGGI) // dal browser
    expect(dati.stati).toHaveLength(18)
  })
  it('ripeterlo non crea doppioni', () => {
    const v = vecchi('3sum')
    const una = unisci(datiProva(), v)
    expect(unisci(una, v)).toEqual(una)
  })
  it('senza un vecchio database restituisce null e non ne crea uno', async () => {
    expect(await leggiVecchio()).toBeNull()
    expect((await indexedDB.databases()).map((d) => d.name)).toEqual([])
  })
})
