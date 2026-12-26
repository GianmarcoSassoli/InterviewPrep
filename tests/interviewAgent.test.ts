import { mkdtemp, readFile, realpath, rm, writeFile } from 'node:fs/promises'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { cercaIn, regoleAgente, sostituisci } from '../server/interview/agente'
import type { Richiesta } from '../server/interview/claude'
import { estraiJson } from '../server/interview/interviewer'
import { nonCompilano } from '../server/interview/maven'
import { chiHaScritto } from '../server/interview/sfidaAgent'
import { leggiRisultati } from '../src/logica/risultati'
import type { EsitoTicket, Recap, Risultato, SchedaSfida, VistaFinale } from '../src/tipiInterview'
import { crea, ServerProva } from './serverProva'

/** Al posto di Claude: ogni prova decide cosa risponde. Nessuna richiesta parte davvero. */
const claude = vi.hoisted(() => ({ rispondi: async (_: Richiesta): Promise<string> => 'ok' }))
vi.mock('../server/interview/claude', () => ({
  HAIKU: 'haiku',
  SONNET: 'sonnet',
  chiedi: (r: Richiesta) => claude.rispondi(r),
}))

/** Chiama uno strumento dell'agente come farebbe Claude e restituisce il testo che riceverebbe. */
async function usa({ strumenti }: Richiesta, nome: string, dati: Record<string, unknown> = {}) {
  const strumento = strumenti!.find((s) => s.name === nome)!
  const { content } = await strumento.handler(dati, {})
  return (content[0] as { text: string }).text
}

/**
 * Un progetto finto: il codice è un elenco di parole, un test è "nome parola" e passa se la parola
 * c'è. "usa parola" è un test che senza quella parola non compila.
 */
const MAVEN = `rm -rf target; mkdir -p target/rapporti
solo=""
for a in "$@"; do case "$a" in -Dtest=*) solo=",\${a#-Dtest=},";; esac; done
if grep -qx rotto src/main/regole.txt; then echo "[ERROR] $PWD/src/main/regole.txt:[1,1] non compila"; exit 1; fi
male=0
for f in src/test/*.java; do
  while read -r nome parola; do
    if [ "$nome" = usa ] && ! grep -qx "$parola" src/main/regole.txt; then
      echo "[ERROR] $PWD/$f:[1,1] manca $parola"; male=1
    fi
  done < "$f"
done
[ $male = 1 ] && exit 1
for f in src/test/*.java; do
  c=$(basename "$f" .java)
  if [ -n "$solo" ]; then case "$solo" in *",$c,"*) ;; *) continue;; esac; fi
  while read -r nome parola; do
    [ "$nome" = usa ] && continue
    if grep -qx "$parola" src/main/regole.txt; then e=""; else e='<failure message="manca"/>'; fi
    echo "<testcase name=\\"$nome\\" classname=\\"com.$c\\">$e</testcase>"
  done < "$f" > "target/rapporti/TEST-$c.xml"
done
`
const regole = (...parole: string[]) => `${parole.join('\n')}\n`
const S = 'soluzioni/coda'
const SFIDA = {
  'sfide/coda/sfida.json': JSON.stringify({
    titolo: 'Coda',
    livello: 'E',
    descrizione: '',
    tecnologie: [],
    anteprima: null,
    terminali: [],
    test: {
      cartella: '.',
      comando: 'sh maven.sh',
      sorgenti: 'src/test',
      rapporti: 'target/rapporti',
      quanti: 1,
    },
    ticket: ['Il primo ticket', 'Il secondo ticket'],
  }),
  'sfide/coda/progetto/README.md': '# Coda\n',
  'sfide/coda/progetto/maven.sh': MAVEN,
  'sfide/coda/progetto/src/main/regole.txt': regole('base'),
  'sfide/coda/progetto/src/test/BaseTest.java': 'va base\n',
  [`${S}/soluzione.json`]: JSON.stringify({
    bug: [
      { ticket: 1, titolo: 'Uno', file: 'src/main/regole.txt', spiegazione: 'Manca uno.' },
      { ticket: 2, titolo: 'Tre', file: 'src/main/regole.txt', spiegazione: 'Manca tre.' },
    ],
  }),
  [`${S}/progetto/src/main/regole.txt`]: regole('base', 'uno', 'due', 'tre'),
  [`${S}/ticket/1/pm.md`]: 'La regola del primo.',
  [`${S}/ticket/1/ticket.json`]: JSON.stringify({
    domande: ['Che cosa serve?'],
    casi: [
      { cartella: 'senza-uno', caso: 'serve uno' },
      { cartella: 'senza-due', caso: 'serve due' },
    ],
  }),
  [`${S}/ticket/1/test/Nascosto1Test.java`]: 'a uno\nb due\n',
  [`${S}/ticket/1/sbagliate/senza-uno/src/main/regole.txt`]: regole('base', 'due', 'tre'),
  [`${S}/ticket/1/sbagliate/senza-due/src/main/regole.txt`]: regole('base', 'uno', 'tre'),
  [`${S}/ticket/2/pm.md`]: 'La regola del secondo.',
  [`${S}/ticket/2/ticket.json`]: JSON.stringify({
    domande: [],
    casi: [{ cartella: 'senza-tre', caso: 'serve tre' }],
  }),
  [`${S}/ticket/2/test/Nascosto2Test.java`]: 'c tre\n',
  [`${S}/ticket/2/sbagliate/senza-tre/src/main/regole.txt`]: regole('base', 'uno', 'due'),
}

let cartella: string
let server: ServerProva
beforeEach(async () => {
  cartella = await realpath(await mkdtemp(join(tmpdir(), 'agent-')))
  await crea(SFIDA, cartella)
  server = new ServerProva(cartella)
  await server.accendi()
  await server.chiama('POST', 'sfide/coda/inizia')
})
afterEach(async () => {
  await server.spegni()
  await rm(cartella, { recursive: true, force: true, maxRetries: 10 })
})

const mio = (f: string) => join(cartella, 'lavoro/coda/progetto', f)
const codice = (...parole: string[]) => writeFile(mio('src/main/regole.txt'), regole(...parole))
const test = (testo: string, nome = 'MioTest') => writeFile(mio(`src/test/${nome}.java`), testo)

async function consegna(spiegazione = '') {
  const { corpo } = await server.chiama<EsitoTicket>('POST', 'sfide/coda/ticket', { spiegazione })
  const controlli = corpo.controlli.map((c) => c.esito.passato)
  return { ...corpo, passati: controlli, testi: corpo.controlli.map((c) => c.esito.testo) }
}

describe('consegna di un ticket', () => {
  it('servono un test rosso, la correzione completa e nulla di rotto', async () => {
    const [scheda] = (await server.chiama<SchedaSfida[]>('GET', 'sfide')).corpo
    expect(scheda).toMatchObject({ modalita: 'agent', ticket: { chiusi: 0, totali: 2 } })

    let e = await consegna()
    expect(e.passati).toEqual([false, null, true, false])
    expect(e.testi[0]).toContain('non hai ancora scritto')

    await test('x base\n')
    expect((await consegna()).testi[0]).toContain('passavano già')

    await test('x uno\n')
    e = await consegna()
    expect(e.passati).toEqual([false, false, true, false])
    expect(e.testi[0]).toContain('fallisce ancora')
    expect(e.controlli[1].esito.prove).toMatchObject([{ classe: 'MioTest', nome: 'x' }])

    await codice('base', 'uno')
    e = await consegna()
    expect(e).toMatchObject({ chiuso: false, passati: [true, true, true, false] })
    expect(e.testi[3]).toBe('Manca ancora qualcosa di quello che chiede il ticket.')
    expect(JSON.stringify(e)).not.toContain('Nascosto') // i test nascosti restano tali

    await codice('uno', 'due')
    e = await consegna()
    expect(e.passati).toEqual([true, true, false, true])
    expect(e.controlli[2].esito.prove).toMatchObject([{ classe: 'BaseTest', nome: 'va' }])

    await codice('rotto')
    e = await consegna()
    expect(e.passati).toEqual([null, false, null, null])
    expect(e.errore).toContain('non compila')

    await codice('base', 'uno', 'due')
    expect(await consegna('La causa era uno.')).toMatchObject({ chiuso: true, finita: false })

    // Il secondo ticket parte da qui: i test del primo ormai passano già.
    e = await consegna()
    expect(e.testi[0]).toContain('non hai ancora scritto')
    await test('x uno\ny tre\n')
    await codice('base', 'due', 'tre')
    e = await consegna()
    expect(e.testi[3]).toContain('ha rotto il ticket 1')
  }, 30_000)

  it('un test che usa un metodo nuovo vale come rosso', async () => {
    await test('usa nuovo\nx uno\n')
    await codice('base', 'uno', 'due', 'nuovo')
    expect(await consegna()).toMatchObject({ chiuso: true })
  }, 20_000)

  it('un test rimasto rosso di un ticket saltato non blocca il prossimo', async () => {
    await test('x uno\n')
    expect((await server.chiama('POST', 'sfide/coda/salta')).corpo).toEqual({ finita: false })
    await test('y tre\n', 'AltroTest')
    await codice('base', 'tre')
    expect(await consegna()).toMatchObject({ chiuso: true, finita: true })
  }, 20_000)
})

describe('agente e PM', () => {
  const contesto = { file: null, altri: [], terminale: null }

  it('in Ask e Plan non può scrivere, in Agent ogni modifica aspetta la tua decisione', async () => {
    const p = await server.pagina('coda')
    const { agent } = await p.aspetta('inizio')
    expect(agent).toMatchObject({ totali: 2, ticket: [{ numero: 1, testo: 'Il primo ticket' }] })
    expect(JSON.stringify(p.notizie)).not.toContain('Il secondo ticket')

    const nomi: string[][] = []
    let messaggio = ''
    claude.rispondi = async (r) => {
      nomi.push(r.strumenti!.map((s) => s.name))
      messaggio = r.messaggio
      return 'Risposta.'
    }
    p.manda({ t: 'chiedi', testo: 'ciao', contesto, modo: 'ask' })
    await p.aspetta('chat', (n) => n.chat.length === 2)
    p.manda({ t: 'chiedi', testo: 'ciao', contesto, modo: 'plan' })
    await p.aspetta('chat', (n) => n.chat.length === 4)
    expect(nomi).toEqual(Array(2).fill(['list_files', 'read_file', 'search']))
    expect(messaggio).not.toContain('Il primo ticket') // glielo spieghi tu

    const esiti: string[] = []
    claude.rispondi = async (r) => {
      const cambia = { path: 'src/main/regole.txt', old_text: 'base', new_text: 'base\nuno' }
      esiti.push(await usa(r, 'edit_file', cambia))
      esiti.push(await usa(r, 'edit_file', cambia))
      esiti.push(await usa(r, 'run_tests'))
      esiti.push(await usa(r, 'edit_file', { ...cambia, path: 'maven.sh' }))
      esiti.push(await usa(r, 'read_file', { path: '../../sfida.json' }))
      esiti.push(await usa(r, 'create_file', { path: 'src/../../x.java', content: 'x' }))
      return 'Fatto.'
    }
    p.manda({ t: 'chiedi', testo: 'cambia', contesto, modo: 'agent' })
    const prima = (await p.aspetta('agent', (n) => n.agent.proposta !== null)).agent.proposta!
    expect(prima).toMatchObject({ prima: 'base\n', dopo: 'base\nuno\n', stato: 'attesa' })
    expect((await server.chiama('POST', 'sfide/coda/salta')).codice).toBe(500) // sta lavorando
    p.manda({ t: 'decidi', id: prima.id, accetta: false, motivo: 'troppo presto' })
    const dopo = (
      await p.aspetta('agent', ({ agent: { proposta } }) => !!proposta && proposta.id !== prima.id)
    ).agent.proposta!
    expect(await readFile(mio('src/main/regole.txt'), 'utf8')).toBe('base\n')
    p.manda({ t: 'decidi', id: dopo.id, accetta: true, motivo: '' })
    const { chat } = await p.aspetta('chat', (n) => n.chat.length === 6)
    expect(await readFile(mio('src/main/regole.txt'), 'utf8')).toBe('base\nuno\n')
    expect(esiti).toEqual([
      'The candidate rejected this change. Reason: troppo presto',
      'Accepted and saved.',
      '1 passed, 0 failed.',
      expect.stringContaining('only change files under src'),
      expect.stringContaining('There is no file'),
      expect.stringContaining('only change files under src'),
    ])
    expect(chat.at(-1)).toMatchObject({
      testo: 'Fatto.',
      passi: [
        'Modifica a regole.txt: rifiutata',
        'Modifica a regole.txt: accettata',
        'Ha lanciato i test: passano tutti (1)',
      ],
    })
  }, 20_000)

  it('una modifica proposta su un file che nel frattempo hai cambiato non cancella il tuo lavoro', async () => {
    const p = await server.pagina('coda')
    await p.aspetta('inizio')
    let esito = ''
    claude.rispondi = async (r) => {
      esito = await usa(r, 'edit_file', {
        path: 'src/main/regole.txt',
        old_text: 'base',
        new_text: 'uno',
      })
      return 'Fatto.'
    }
    p.manda({ t: 'chiedi', testo: 'cambia', contesto, modo: 'agent' })
    const { id } = (await p.aspetta('agent', (n) => n.agent.proposta !== null)).agent.proposta!
    await codice('tutta', 'mia')
    p.manda({ t: 'decidi', id, accetta: true, motivo: '' })
    await p.aspetta('chat', (n) => n.chat.length === 2)
    expect(esito).toContain('the file changed')
    expect(await readFile(mio('src/main/regole.txt'), 'utf8')).toBe('tutta\nmia\n')
  })

  it('fermando l’agente la modifica in attesa si annulla', async () => {
    const p = await server.pagina('coda')
    await p.aspetta('inizio')
    claude.rispondi = (r) =>
      usa(r, 'edit_file', { path: 'src/main/regole.txt', old_text: 'base', new_text: 'uno' })
    p.manda({ t: 'chiedi', testo: 'cambia', contesto, modo: 'agent' })
    await p.aspetta('agent', (n) => n.agent.proposta !== null)
    p.manda({ t: 'ferma' })
    await p.aspetta('chat', (n) => n.inArrivo === null && n.chat.length === 2)
    expect(await readFile(mio('src/main/regole.txt'), 'utf8')).toBe('base\n')
  })

  it('il PM conosce solo il ticket aperto; senza risposta la domanda torna indietro', async () => {
    const p = await server.pagina('coda')
    await p.aspetta('inizio')
    let messaggio = ''
    claude.rispondi = async (r) => {
      messaggio = r.messaggio
      return 'Serve uno.'
    }
    p.manda({ t: 'chiedi-pm', testo: 'Che cosa serve?' })
    await p.aspetta('agent', (n) => n.agent.pm.length === 2 && !n.agent.pmScrive)
    expect(messaggio).toContain('La regola del primo.')
    expect(messaggio).not.toContain('secondo')

    await server.chiama('POST', 'sfide/coda/salta')
    p.manda({ t: 'chiedi-pm', testo: 'E adesso?' })
    await p.aspetta('agent', (n) => n.agent.pm.length === 4 && !n.agent.pmScrive)
    expect(messaggio).toContain('La regola del secondo.')
    expect(messaggio).not.toContain('Che cosa serve?') // la chat del ticket prima

    claude.rispondi = () => Promise.reject(new Error('Limite raggiunto.'))
    p.manda({ t: 'chiedi-pm', testo: 'Pronto?' })
    await p.aspetta('senza-risposta', (n) => n.pm === true && n.motivo === 'Limite raggiunto.')
    const { agent } = await p.aspetta('agent', (n) => !n.agent.pmScrive)
    expect(agent.pm).toHaveLength(4)
  })
})

describe('Interviewer finale', () => {
  const criteri = (cambia: Partial<Recap['criteri'][number]> = {}) =>
    [
      'Comprensione del codice',
      'Uso critico dell’AI',
      'Test e verifica',
      'Problem solving',
      'Comunicazione',
      'Collaborazione',
    ].map((criterio) => ({
      criterio,
      giudizio: 'bene',
      perche: 'Perché sì.',
      prova: 'Domande al PM: 0',
      ...cambia,
    }))
  const finale = async () => (await server.chiama<VistaFinale>('GET', 'sfide/coda/finale')).corpo
  const aspetta = async (va: (f: VistaFinale) => boolean) => {
    for (let i = 0; i < 200; i++) {
      const f = await finale()
      if (va(f)) return f
      await new Promise((ok) => setTimeout(ok, 50))
    }
    throw new Error('Il finale non è mai arrivato')
  }

  it('misura i test, fa le domande e scrive il recap solo con prove vere', async () => {
    const chiesto: string[] = []
    claude.rispondi = async ({ messaggio, regole: r }) => {
      chiesto.push(messaggio)
      if (r.includes('"questions"')) return 'Ecco: {"questions": ["Perché uno?", "E due?"]}'
      const prima = !messaggio.includes('<problem>')
      return JSON.stringify({
        criteri: criteri().map((c, i) =>
          i === 0
            ? { ...c, prova: 'La  causa era “uno”.' } // spazi e virgolette diversi vanno bene
            : i === 1
              ? { ...c, prova: prima ? 'mai scritto' : 'ancora inventato' }
              : c,
        ),
        migliorare: ['Prova anche due.', 'b', 'c', 'd'],
        richiesta: { originale: 'mai scritta', riscritta: 'x' },
      })
    }
    await test('x uno\n')
    await test('usa nuovo\nz due\n', 'ConNuovoTest')
    await codice('base', 'uno', 'due', 'nuovo')
    expect((await server.chiama('GET', 'sfide/coda/finale')).codice).toBe(403)
    await consegna('La causa era "uno".')
    await server.chiama('POST', 'sfide/coda/salta')

    const conDomande = await aspetta((f) => f.domande !== null)
    expect(conDomande).toMatchObject({ fase: 'domande', recap: null })
    await server.chiama('POST', 'sfide/coda/risposte', { risposte: ['Mancava uno', ''] })
    const { recap } = await aspetta((f) => f.fase === 'pronto')
    expect(recap!.casi).toEqual([
      { ticket: 1, caso: 'serve uno', coperto: true },
      { ticket: 1, caso: 'serve due', coperto: false }, // l'unico test usa un metodo nuovo
    ])
    expect(recap!.numeri).toMatchObject({
      ticket: { chiusi: 1, totali: 2 },
      casi: { coperti: 1, totali: 2 },
      righe: { tue: 6, agente: 0 },
    })
    expect(recap!.criteri[0].giudizio).toBe('bene')
    expect(recap!.criteri[1]).toMatchObject({ giudizio: 'nv', prova: '' })
    expect(recap!.criteri[1].perche).toContain('scartato')
    expect(recap!.migliorare).toHaveLength(3)
    expect(recap!.richiesta).toBeNull()
    expect(chiesto).toHaveLength(3) // domande, recap, recap da correggere
    expect(chiesto[1]).toContain('A: Mancava uno')
    expect(chiesto[1]).toContain('Test non misurabile, usa metodi creati da te: ConNuovoTest.java')

    const salvati = JSON.parse(await readFile(server.risultati, 'utf8')) as Risultato[]
    expect(salvati).toMatchObject([{ sfida: 'coda', ticket: { chiusi: 1, totali: 2 }, recap }])
    expect(leggiRisultati(salvati)).toHaveLength(1)
    expect(() => leggiRisultati([{ ...salvati[0], recap: { criteri: 1 } }])).toThrow('Riga 1')
  }, 30_000)

  it('se Claude non risponde il risultato resta e si può riprovare, anche dopo un riavvio', async () => {
    claude.rispondi = () => Promise.reject(new Error('Limite raggiunto.'))
    await codice('base', 'uno')
    await server.chiama('POST', 'sfide/coda/salta')
    await server.chiama('POST', 'sfide/coda/salta')
    const f = await aspetta((x) => !x.inCorso)
    expect(f).toMatchObject({ fase: 'domande', problema: 'Limite raggiunto.' })
    const { corpo } = await server.chiama<Risultato[]>('GET', 'risultati')
    expect(corpo).toMatchObject([{ ticket: { chiusi: 0, totali: 2 }, recap: null }])

    await server.chiama('POST', 'sfide/coda/risposte', { risposte: [] })
    await aspetta((x) => x.fase === 'recap' && x.problema !== '')
    await server.spegni()
    claude.rispondi = async () => JSON.stringify({ criteri: criteri({ giudizio: 'nv' }) })
    await server.accendi()
    expect((await aspetta((x) => x.fase === 'pronto')).recap!.criteri).toHaveLength(6)
  }, 20_000)

  it('una prova vuota non disturba l’Interviewer', async () => {
    claude.rispondi = () => Promise.reject(new Error('Non andava chiamato'))
    await server.chiama('POST', 'sfide/coda/salta')
    await server.chiama('POST', 'sfide/coda/salta')
    const { recap } = await aspetta((f) => f.fase === 'pronto')
    expect(recap!.criteri.every((c) => c.giudizio === 'nv')).toBe(true)
  })
})

describe('pezzi dell’agente', () => {
  it('sostituisce solo un testo che compare una volta', () => {
    expect(sostituisci('a b c', 'b', '$&')).toBe('a $& c')
    expect(() => sostituisci('a b b', 'b', 'x')).toThrow('2 times')
    expect(() => sostituisci('a', 'b', 'x')).toThrow('not in the file')
  })
  it('cerca senza badare alle maiuscole', () => {
    const file = [{ percorso: 'A.java', testo: 'uno\n  Refund due\n' }]
    expect(cercaIn(file, 'refund')).toBe('A.java:2: Refund due')
    expect(cercaIn(file, 'tre')).toBe('No matches.')
  })
  it('le regole cambiano con la modalità', () => {
    expect(regoleAgente('ask')).toContain('Mode: ASK')
    expect(regoleAgente('ask')).not.toContain('edit_file')
    expect(regoleAgente('agent')).toContain('edit_file')
  })
  it('distingue le righe tue da quelle dell’agente rimaste nel codice', () => {
    const file = { percorso: 'A', prima: 'a\n' }
    expect(
      chiHaScritto(
        [{ ...file, dopo: 'a\nsua\nmia\nsua\n' }],
        [{ ...file, dopo: 'a\nsua\npoi tolta\n' }],
      ),
    ).toEqual({ tue: 2, agente: 1 })
  })
  it('legge il JSON anche con altro testo intorno', () => {
    expect(estraiJson('```json\n{"a": {"b": 1}}\n```')).toEqual({ a: { b: 1 } })
    expect(() => estraiJson('niente')).toThrow('no JSON')
  })
  it('trova i file di test che non compilano', () => {
    const log = `[ERROR] /x/base/src/test/java/com/A.java:[3,5] cannot find symbol
[ERROR] /x/base/src/test/java/com/A.java:[9,5] cannot find symbol
[ERROR] /x/base/src/main/java/com/B.java:[1,1] boh`
    expect(nonCompilano(log, 'src/test')).toEqual(['src/test/java/com/A.java'])
  })
})
