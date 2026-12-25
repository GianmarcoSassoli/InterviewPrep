import { mkdir, mkdtemp, readFile, realpath, rm, writeFile } from 'node:fs/promises'
import { createServer, type Server } from 'node:http'
import type { AddressInfo } from 'node:net'
import { tmpdir } from 'node:os'
import { dirname, join } from 'node:path'
import { afterEach, beforeEach, describe, expect, it } from 'vitest'
import { WebSocket } from 'ws'
import { componi, trovaCitati } from '../server/interview/assistente'
import { dentro, elencoFile, leggiFile, salvaFile } from '../server/interview/file'
import { creaInterview, paginaDellApp } from '../server/interview/index'
import { mappaDi, scriviMappa } from '../server/interview/mappa'
import { leggiRapporto } from '../server/interview/rapporti'
import { leggiBackup, creaBackup } from '../src/db/backup'
import { alberoDi } from '../src/logica/albero'
import { differenze, punti } from '../src/logica/differenze'
import { leggiRisultati, tempo } from '../src/logica/risultati'
import type { EsitoConsegna, Notizia, Ordine, Risultato } from '../src/tipiInterview'
import { datiProva } from './datiProva'

let cartella: string
beforeEach(async () => {
  cartella = await realpath(await mkdtemp(join(tmpdir(), 'interview-')))
})
afterEach(() => rm(cartella, { recursive: true, force: true, maxRetries: 10 }))

async function crea(file: Record<string, string>, radice = cartella) {
  for (const [percorso, testo] of Object.entries(file)) {
    await mkdir(dirname(join(radice, percorso)), { recursive: true })
    await writeFile(join(radice, percorso), testo)
  }
}

describe('file del progetto', () => {
  it('non si esce dalla cartella', () => {
    expect(dentro('/a/b', 'c/d.txt')).toBe('/a/b/c/d.txt')
    for (const fuori of ['../x', '/etc/passwd', '', 'c/../../x', '../bb/x']) {
      expect(() => dentro('/a/b', fuori)).toThrow('fuori')
    }
  })
  it("l'elenco salta README, file nascosti e cartelle generate", async () => {
    await crea({ 'README.md': '', 'a/README.md': '', '.git/x': '', 'a/target/x': '', 'a/B.java': '' })
    expect(await elencoFile(cartella)).toEqual(['a/B.java', 'a/README.md'])
  })
  it('una modifica fatta fuori non viene sovrascritta', async () => {
    await crea({ 'A.java': 'uno' })
    const { versione } = await leggiFile(cartella, 'A.java')
    await crea({ 'A.java': 'da Eclipse' })
    expect(await salvaFile(cartella, 'A.java', 'mio', versione)).toBeNull()
    expect((await leggiFile(cartella, 'A.java')).testo).toBe('da Eclipse')
    const nuova = (await leggiFile(cartella, 'A.java')).versione
    expect(await salvaFile(cartella, 'A.java', 'mio', nuova)).not.toBeNull()
    expect(await salvaFile(cartella, 'A.java', '', null)).toBeNull() // "nuovo" non svuota un file che c'è
    expect((await leggiFile(cartella, 'A.java')).testo).toBe('mio')
  })
})

describe('rapporti dei test', () => {
  it('legge test passati, falliti ed errori', () => {
    const prove = leggiRapporto(`<?xml version="1.0"?><testsuite tests="3">
      <testcase name="passa" classname="com.library.ATest" time="0.1"/>
      <testcase name="fallisce" classname="com.library.ATest"><failure message="&#10;expected: &lt;true&gt;&#10; but was: &quot;x&quot;" type="E">traccia</failure></testcase>
      <testcase name="rompe" classname="com.library.BTest"><error type="java.lang.NullPointerException">at</error><system-out><![CDATA[log]]></system-out></testcase>
    </testsuite>`)
    expect(prove).toEqual([
      { classe: 'ATest', nome: 'passa', passata: true, messaggio: '' },
      { classe: 'ATest', nome: 'fallisce', passata: false, messaggio: 'expected: <true>\nbut was: "x"' },
      { classe: 'BTest', nome: 'rompe', passata: false, messaggio: 'java.lang.NullPointerException' },
    ])
  })
})

describe("cosa riceve l'AI", () => {
  const contesto = {
    file: { percorso: 'a/B.java', riga: 2, selezione: 'due' },
    altri: ['a/D.java'],
    terminale: { nome: 'test', testo: Array.from({ length: 300 }, (_, i) => `r${i}`).join('\n') },
  }
  it('mappa, file aperti e citati, terminale e conversazione, e nient’altro', () => {
    const testo = componi({
      mappa: 'a/B.java\n  vai',
      chat: [{ da: 'tu', testo: 'ciao' }],
      domanda: 'perché?',
      contesto,
      aperti: [
        { percorso: 'a/B.java', testo: 'uno\ndue' },
        { percorso: 'a/D.java', testo: 'quattro' },
      ],
      citati: [
        { percorso: 'a/C.java', testo: 'tre' },
        { percorso: 'a/D.java', testo: 'quattro' },
      ],
    })
    expect(testo.startsWith('<project_map>\na/B.java\n  vai\n</project_map>')).toBe(true)
    expect(testo).toContain('<open_file path="a/B.java" in_front="true" cursor_line="2">\n1  uno\n2  due\n')
    expect(testo).toContain('<open_file path="a/D.java">\n1  quattro\n')
    expect(testo.split('quattro')).toHaveLength(2) // aperto e citato: una volta sola
    expect(testo).toContain('<mentioned_file path="a/C.java">\n1  tre\n')
    expect(testo).toContain('Candidate: ciao')
    expect(testo).toContain('\nr100\n')
    expect(testo).not.toContain('\nr99\n') // solo le ultime 200 righe
    expect(testo.endsWith('<candidate_message>\nperché?\n</candidate_message>')).toBe(true)
  })
  it('trova i file citati con la chiocciola', () => {
    const elenco = ['README.md', 'a/B.java', 'a/C.java', 'b/C.java']
    expect(trovaCitati('guarda @B.java, poi @README.md.', elenco)).toEqual(['a/B.java', 'README.md'])
    expect(trovaCitati('mail tizio@B.java', elenco)).toEqual([])
    expect(trovaCitati('@b/C.java', elenco)).toEqual(['b/C.java'])
    expect(() => trovaCitati('@C.java', elenco)).toThrow('anche la cartella')
    expect(() => trovaCitati('@Z.java', elenco)).toThrow('nessun file')
    expect(() => trovaCitati('@B.java @a/C.java @b/C.java @README.md', elenco)).toThrow('massimo 3')
  })
})

describe('mappa del progetto', () => {
  const mappa = scriviMappa(
    mappaDi([
      {
        percorso: 'src/PrestitiController.java',
        testo: `@RestController @RequestMapping("/api/prestiti")
          class PrestitiController {
            private final Prestiti prestiti;
            @PostMapping("/{id}/chiudi") Prestito chiudi(@PathVariable Long id) { return prestiti.chiudi(id); }
          }`,
      },
      {
        percorso: 'src/Prestiti.java',
        testo: `class Prestiti extends Base {
            private final Archivio archivio;
            private static final int GIORNI = 14;
            @Transactional
            public Prestito chiudi(Long id) { // segreto nel commento
              Prestito p = archivio.findById(id).orElseThrow();
              if (p.getStato() == Stato.CHIUSO) throw new Errore("già chiuso");
              log.info("chiuso"); avvisa(p); this.registra(p);
              return Stream.of(p).map(this::copia).toList();
            }
            private void avvisa(Prestito p) { Vista.di(p); }
            Prestito copia(Prestito p) { return p; }
          }`,
      },
      { percorso: 'src/Base.java', testo: 'class Base { void registra(Object o) {} }' },
      { percorso: 'src/Archivio.java', testo: 'interface Archivio extends JpaRepository<Prestito, Long> { int conta(); }' },
      { percorso: 'src/Vista.java', testo: 'record Vista(Long id) { static Vista di(Prestito p) { return null; } }' },
      { percorso: 'pom.xml', testo: '<version>4.2</version>' },
      {
        percorso: 'web/api.js',
        testo: "const chiedi = async (m, p) => fetch(`/api${p}`)\nexport const api = { chiudi: (id) => chiedi('POST', `/prestiti/${id}/chiudi`) }",
      },
      {
        percorso: 'web/App.jsx',
        testo: `import { useCallback, useState } from 'react'
          import { api } from './api'
          import { Riga } from './Riga'
          export function App() {
            const [dati, setDati] = useState('valore')
            const carica = useCallback(async () => { setDati(await api.tutti()) }, [])
            return <main><Riga suClic={() => api.chiudi(1)} /></main>
          }`,
      },
    ]),
  )
  it('elenca funzioni, richieste HTTP e chiamate tra le parti del progetto', () => {
    expect(mappa).toBe(`src/PrestitiController.java
  chiudi [POST /api/prestiti/{id}/chiudi] -> Prestiti.chiudi
src/Prestiti.java
  chiudi -> Archivio.findById, avvisa, Base.registra, copia
  avvisa -> Vista.di
  copia
src/Base.java
  registra
src/Archivio.java
  conta
src/Vista.java
  di
pom.xml
web/api.js
  chiedi -> fetch(\`/api\${p}\`)
  api.chiudi -> chiedi('POST', \`/prestiti/\${id}/chiudi\`)
web/App.jsx
  App -> <Riga>, api.chiudi
  carica -> api.tutti`)
  })
  it('non lascia passare il codice', () => {
    for (const dettaglio of ['segreto', '14', 'CHIUSO', 'Transactional', 'getStato', 'valore', '4.2']) {
      expect(mappa).not.toContain(dettaglio)
    }
  })
  it('regge il codice scritto a metà', () => {
    const rotto = [{ percorso: 'A.java', testo: 'class A { void b() { c( } void d() { b(); ' }]
    expect(scriviMappa(mappaDi(rotto))).toContain('A.java\n  b')
  })
})

describe('elenco e confronto', () => {
  it('unisce le cartelle che ne contengono solo un’altra', () => {
    const albero = alberoDi(['backend/pom.xml', 'backend/src/main/java/A.java', 'x/y/z.css'])
    expect(albero.cartelle.map((c) => c.nome)).toEqual(['backend', 'x/y'])
    expect(albero.cartelle[0].cartelle[0]).toMatchObject({
      nome: 'src/main/java',
      percorso: 'backend/src/main/java',
      file: [{ nome: 'A.java', percorso: 'backend/src/main/java/A.java' }],
    })
  })
  it('trova le righe cambiate con un po’ di contesto', () => {
    const prima = 'a\nb\nc\nd\ne\nf\ng\nh\ni\n'
    const dopo = 'a\nB\nc\nd\ne\nf\ng\nh\nx\ni\n'
    const righe = differenze(prima, dopo)
    expect(righe.filter((r) => r.tipo !== 'aggiunta').map((r) => `${r.testo}\n`).join('')).toBe(prima)
    expect(righe.filter((r) => r.tipo !== 'tolta').map((r) => `${r.testo}\n`).join('')).toBe(dopo)
    const segni = { uguale: ' ', tolta: '-', aggiunta: '+' }
    expect(punti(righe).map((g) => g.map((r) => segni[r.tipo] + r.testo).join('|'))).toEqual([
      ' a|-b|+B| c| d',
      ' g| h|+x| i',
    ])
    expect(punti(differenze(prima, prima))).toEqual([])
  })
})

describe('risultati', () => {
  const riga = { id: 'x', sfida: 'library-app', consegnataIl: '2026-12-24T16:00:00Z', secondi: 2292, messaggi: 7 }
  it('scrive il tempo', () => {
    expect([5, 767, 2292, 3909].map(tempo)).toEqual(['00:05', '12:47', '38:12', '1:05:09'])
  })
  it('entrano nel backup, che resta valido anche senza', () => {
    const backup = creaBackup(datiProva(), [riga])
    expect(leggiBackup(JSON.stringify(backup)).interview).toEqual([riga])
    const { interview: _, ...vecchio } = backup
    expect(leggiBackup(JSON.stringify(vecchio)).interview).toBeUndefined()
    const rotto = { ...backup, interview: [{ ...riga, secondi: -1 }] }
    expect(() => leggiBackup(JSON.stringify(rotto))).toThrow('Riga 1')
    expect(() => leggiRisultati({})).toThrow('elenco')
  })
})

describe('chi può collegarsi', () => {
  it('solo la pagina dell’app, da questo computer', () => {
    const prova = (host: string, origin?: string) => paginaDellApp({ headers: { host, origin } })
    expect(prova('localhost:5173', 'http://localhost:5173')).toBe(true)
    expect(prova('127.0.0.1:5173', 'http://127.0.0.1:5173')).toBe(true)
    expect(prova('localhost:5173')).toBe(false)
    expect(prova('localhost:5173', 'http://localhost:5174')).toBe(false) // l'anteprima
    expect(prova('localhost:5173', 'https://sito.example')).toBe(false)
    expect(prova('sito.example:5173', 'http://sito.example:5173')).toBe(false) // punta a 127.0.0.1
  })
})

/** Una sfida finta, con uno script al posto di Maven: passa se codice.txt contiene "giusto". */
const SFIDA = {
  'sfide/finta/sfida.json': JSON.stringify({
    titolo: 'Finta',
    livello: 'M',
    descrizione: '',
    tecnologie: [],
    anteprima: null,
    terminali: [{ nome: 'backend', cartella: 'backend' }],
    test: {
      cartella: 'backend',
      comando: 'sh test/prova.sh',
      sorgenti: 'backend/test',
      rapporti: 'backend/target/rapporti',
      quanti: 1,
    },
  }),
  'sfide/finta/progetto/README.md': '# Finta\n',
  'sfide/finta/progetto/backend/codice.txt': 'sbagliato\n',
  'sfide/finta/progetto/backend/test/prova.sh': `mkdir -p target/rapporti
if grep -q compila codice.txt; then echo "[ERROR] non compila"; exit 1; fi
if grep -q giusto codice.txt; then esito=""; else esito='<failure message="no"/>'; fi
echo "<testcase name=\\"va\\" classname=\\"FintoTest\\">$esito</testcase>" > target/rapporti/TEST-F.xml
`,
  'soluzioni/finta/soluzione.json': JSON.stringify({
    bug: [{ titolo: 'T', file: 'backend/codice.txt', spiegazione: 'S' }],
  }),
  'soluzioni/finta/progetto/backend/codice.txt': 'giusto\n',
}

describe('una sfida dall’inizio alla fine', () => {
  let server: Server
  let base: string
  let interview: ReturnType<typeof creaInterview>
  const risultati = () => join(cartella, 'dati/interview.json')
  const lavoro = (f: string) => join(cartella, 'lavoro/finta/progetto', f)

  async function accendi() {
    interview = creaInterview(cartella, risultati())
    server = createServer((rq, rs) => {
      rq.url = rq.url!.replace('/api/interview', '') // come fa Vite
      void interview.gestisci(rq, rs)
    })
    server.on('upgrade', interview.collega)
    await new Promise<void>((ok) => server.listen(0, '127.0.0.1', ok))
    base = `127.0.0.1:${(server.address() as AddressInfo).port}`
  }
  async function spegni() {
    await interview.chiudi()
    server.closeAllConnections()
    server.close()
  }
  beforeEach(async () => {
    await crea(SFIDA)
    await accendi()
  })
  afterEach(spegni)

  async function chiama<T>(metodo: string, percorso: string, dati?: unknown) {
    const r = await fetch(`http://${base}/api/interview/${percorso}`, {
      method: metodo,
      headers: { Origin: `http://${base}` },
      body: dati === undefined ? undefined : JSON.stringify(dati),
    })
    return { codice: r.status, corpo: (await r.json()) as T }
  }

  it('elenca le sfide dalla più facile alla più difficile', async () => {
    const finta = JSON.parse(SFIDA['sfide/finta/sfida.json'])
    for (const [id, livello] of [['a', 'H'], ['b', 'E'], ['c', 'M']]) {
      await crea({ [`sfide/${id}/sfida.json`]: JSON.stringify({ ...finta, titolo: id, livello }) })
    }
    const { corpo } = await chiama<{ titolo: string }[]>('GET', 'sfide')
    expect(corpo.map((s) => s.titolo)).toEqual(['b', 'c', 'Finta', 'a'])
  })

  /** Una pagina collegata: raccoglie le notizie e aspetta quella che interessa. */
  async function pagina() {
    const presa = new WebSocket(`ws://${base}/api/interview/collegamento?sfida=finta`, {
      origin: `http://${base}`,
    })
    const notizie: Notizia[] = []
    presa.on('message', (d) => notizie.push(JSON.parse(String(d))))
    const aspetta = async <T extends Notizia['t']>(
      t: T,
      va: (n: Extract<Notizia, { t: T }>) => boolean = () => true,
    ) => {
      for (let i = 0; i < 200; i++) {
        const trovata = notizie.findLast((n) => n.t === t && va(n as never))
        if (trovata) return trovata as Extract<Notizia, { t: T }>
        await new Promise((ok) => setTimeout(ok, 50))
      }
      throw new Error(`Notizia mai arrivata: ${t}`)
    }
    return {
      aspetta,
      notizie,
      manda: (o: Ordine) => presa.send(JSON.stringify(o)),
      chiudi: () => new Promise((ok) => (presa.on('close', ok), presa.close())),
    }
  }

  it('terminale, test, consegna, risultato e soluzione', async () => {
    expect((await chiama('GET', 'sfide')).corpo).toMatchObject([{ id: 'finta', stato: 'nuova' }])
    await chiama('POST', 'sfide/finta/inizia')
    const p = await pagina()
    const inizio = await p.aspetta('inizio')
    expect(inizio.elenco).toEqual(['backend/codice.txt', 'backend/test/prova.sh'])
    expect(inizio.readme).toBe('# Finta\n')

    // Il terminale è una shell vera, già nella cartella giusta.
    const { id } = inizio.terminali[0]
    p.manda({ t: 'scrivi', id, dati: 'echo $((40+2))-$(basename "$PWD")\r' })
    await p.aspetta('uscita', () =>
      p.notizie.some((n) => n.t === 'uscita' && n.dati.includes('42-backend')),
    )

    p.manda({ t: 'test' })
    const { test } = await p.aspetta('test', (n) => !n.test.inCorso && n.test.quando !== null)
    expect(test.prove).toMatchObject([{ classe: 'FintoTest', nome: 'va', passata: false }])

    expect((await chiama('GET', 'sfide/finta/soluzione')).codice).toBe(403)
    const no = await chiama<EsitoConsegna>('POST', 'sfide/finta/consegna')
    expect(no.corpo).toMatchObject({ riuscita: false, errore: '' })
    expect((await chiama('GET', 'risultati')).corpo).toEqual([])

    await writeFile(lavoro('backend/codice.txt'), 'non compila\n')
    const rotto = await chiama<EsitoConsegna>('POST', 'sfide/finta/consegna')
    expect(rotto.corpo).toMatchObject({ riuscita: false, prove: [], errore: 'non compila' })

    // Alla consegna contano i test originali, non quelli cambiati.
    await writeFile(lavoro('backend/test/prova.sh'), 'exit 1\n')
    await writeFile(lavoro('backend/codice.txt'), 'giusto\n')
    const si = await chiama<EsitoConsegna>('POST', 'sfide/finta/consegna')
    expect(si.corpo.riuscita).toBe(true)
    await p.aspetta('stato', (n) => n.stato === 'risolta')
    const salvati = JSON.parse(await readFile(risultati(), 'utf8')) as Risultato[]
    expect(salvati).toMatchObject([{ sfida: 'finta', secondi: si.corpo.secondi, messaggi: 0 }])
    expect((await chiama('GET', 'sfide/finta/soluzione')).corpo).toMatchObject({
      bug: [{ titolo: 'T' }],
      confronti: [
        { percorso: 'backend/codice.txt', tuo: 'giusto\n', riferimento: 'giusto\n' },
        { percorso: 'backend/test/prova.sh', tuo: 'exit 1\n', riferimento: null },
      ],
    })
    expect((await chiama('POST', 'sfide/finta/consegna')).codice).toBe(500) // è già chiusa

    await chiama('POST', 'sfide/finta/ricomincia')
    expect(await readFile(lavoro('backend/codice.txt'), 'utf8')).toBe('sbagliato\n')
    expect((await chiama('GET', 'risultati')).corpo).toHaveLength(1)
  }, 20_000)

  it('il cronometro corre solo con la pagina aperta e sopravvive al riavvio', async () => {
    await chiama('POST', 'sfide/finta/inizia')
    const p = await pagina()
    await p.aspetta('inizio')
    await new Promise((ok) => setTimeout(ok, 700))
    await p.chiudi()
    await new Promise((ok) => setTimeout(ok, 700))
    const due = await pagina()
    const { ms } = await due.aspetta('inizio')
    expect(ms).toBeGreaterThan(600)
    expect(ms).toBeLessThan(1300)
    await due.chiudi()

    await spegni()
    await accendi()
    const tre = await pagina()
    expect((await tre.aspetta('inizio')).ms).toBeGreaterThanOrEqual(Math.floor(ms))
  }, 20_000)

  it('una pagina non ammessa non apre terminali', async () => {
    await chiama('POST', 'sfide/finta/inizia')
    const presa = new WebSocket(`ws://${base}/api/interview/collegamento?sfida=finta`, {
      origin: 'https://sito.example',
    })
    const esito = await new Promise((ok) => {
      presa.on('open', () => ok('aperta'))
      presa.on('error', (e) => ok(e.message))
    })
    expect(esito).toContain('403')
  })
})
