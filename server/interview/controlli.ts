import { cp, rm } from 'node:fs/promises'
import { join } from 'node:path'
import type { Controllo, EsitoTicket, Misura, Prova } from '../../src/tipiInterview.ts'
import { copiaProgetto, elencoFile, leggiSeEsiste } from './file.ts'
import { type ComandoTest, type Esecuzione, lanciaTest, nonCompilano } from './maven.ts'

/** La classe di un file di test: "src/test/java/com/A.java" diventa "A". */
const classeDi = (percorso: string) => percorso.split('/').at(-1)!.replace(/\.\w+$/, '')
const classeEsterna = (p: Prova) => p.classe.split('$')[0]
const nomeDi = (p: Prova) => `${p.classe}.${p.nome}`

/** I nomi dei test che falliscono. Un test con più casi fallisce se ne fallisce uno. */
const falliti = (prove: Prova[]) => new Set(prove.filter((p) => !p.passata).map(nomeDi))

/** I file di `sorgenti` nuovi o diversi rispetto a un'altra copia del progetto. */
export async function testCambiati(progetto: string, prima: string, sorgenti: string) {
  const miei = (await elencoFile(progetto)).filter((p) => p.startsWith(`${sorgenti}/`))
  const diversi = await Promise.all(
    miei.map(
      async (p) =>
        (await leggiSeEsiste(join(progetto, p))) !== (await leggiSeEsiste(join(prima, p))),
    ),
  )
  return miei.filter((_, i) => diversi[i])
}

async function sostituisciTest(copia: string, sorgenti: string, da: string[]) {
  await rm(join(copia, sorgenti), { recursive: true, force: true })
  for (const cartella of da) await cp(cartella, join(copia, sorgenti), { recursive: true })
}

interface DaControllare {
  progetto: string // la tua copia
  arrivo: string // il codice com'era all'arrivo del ticket
  partenza: string // il progetto originale
  nascosti: string // i test nascosti di questo ticket
  chiusi: { numero: number; nascosti: string }[] // quelli dei ticket già chiusi
  appoggio: string // cartella per le copie, poi si cancella
  test: ComandoTest
  signal: AbortSignal
}

const NOMI = ['Test rosso', 'Test verde', 'Niente di rotto', 'Richiesta completa'] as const
const saltato = (testo: string): Controllo => ({ passato: null, testo, prove: [] })
const si = (testo: string): Controllo => ({ passato: true, testo, prove: [] })
const no = (testo: string, prove: Prova[] = []): Controllo => ({ passato: false, testo, prove })

/** I quattro controlli della consegna di un ticket. */
export async function controllaTicket(o: DaControllare): Promise<Omit<EsitoTicket, 'finita'>> {
  const { sorgenti } = o.test
  const copia = (nome: string) => join(o.appoggio, nome)
  try {
    await copiaProgetto(o.progetto, copia('ora'))
    const ora = await lanciaTest(copia('ora'), o.test, [], o.signal)
    if (ora.prove.length === 0) {
      const attesa = saltato('Da fare quando il codice compila.')
      return componiEsito([attesa, no('I test non sono partiti.'), attesa, attesa], ora.errore)
    }

    const cambiati = await testCambiati(o.progetto, o.arrivo, sorgenti)
    const [prima, originali] = await Promise.all([
      cambiati.length > 0 ? conCodiceDi(o, copia('prima')) : null,
      conTestOriginali(o, copia('originali')),
    ])
    const [rotto, completo] = await originali
    return componiEsito([
      rosso(cambiati, ora, prima),
      await verde(o, copia('arrivo'), cambiati, ora, prima),
      rotto,
      completo,
    ])
  } finally {
    await rm(o.appoggio, { recursive: true, force: true, maxRetries: 5 }).catch(() => {})
  }
}

function componiEsito(esiti: Controllo[], errore = ''): Omit<EsitoTicket, 'finita'> {
  return {
    chiuso: esiti.every((e) => e.passato),
    controlli: esiti.map((esito, i) => ({ nome: NOMI[i], esito })),
    errore,
  }
}

/** I tuoi test di adesso sul codice com'era all'arrivo del ticket. */
async function conCodiceDi(o: DaControllare, copia: string) {
  await copiaProgetto(o.arrivo, copia)
  await sostituisciTest(copia, o.test.sorgenti, [join(o.progetto, o.test.sorgenti)])
  return lanciaTest(copia, o.test, [], o.signal)
}

function rosso(cambiati: string[], ora: Esecuzione, prima: Esecuzione | null): Controllo {
  if (!prima) return no('Per questo ticket non hai ancora scritto né cambiato nessun test.')
  const bene = 'Un tuo test falliva sul codice di partenza e adesso passa.'
  // Usa un metodo che prima non c'era: sul codice di partenza non può passare.
  if (prima.prove.length === 0) return si(bene)
  const classi = new Set(cambiati.map(classeDi))
  const adesso = falliti(ora.prove)
  const rossi = prima.prove.filter((p) => !p.passata && classi.has(classeEsterna(p)))
  if (rossi.some((p) => !adesso.has(nomeDi(p)))) return si(bene)
  return no(
    rossi.length > 0
      ? 'Il tuo test fallisce ancora: il codice non fa quello che chiede.'
      : 'I tuoi test passavano già sul codice di partenza: nessuno mostra il problema.',
  )
}

/**
 * I tuoi test sul codice di adesso. Un test di un ticket saltato, che falliva già all'arrivo
 * di questo e che non hai più toccato, non conta.
 */
async function verde(
  o: DaControllare,
  copia: string,
  cambiati: string[],
  ora: Esecuzione,
  prima: Esecuzione | null,
): Promise<Controllo> {
  const tuoi = new Set((await testCambiati(o.progetto, o.partenza, o.test.sorgenti)).map(classeDi))
  if (tuoi.size === 0) return saltato('Non hai ancora scritto test.')
  const diQuesto = new Set(cambiati.map(classeDi))
  let rimasti = ora.prove.filter((p) => !p.passata && tuoi.has(classeEsterna(p)))
  if (rimasti.some((p) => !diQuesto.has(classeEsterna(p)))) {
    let allora = prima
    if (!allora || allora.prove.length === 0) {
      await copiaProgetto(o.arrivo, copia)
      allora = await lanciaTest(copia, o.test, [], o.signal)
    }
    const vecchi = falliti(allora.prove)
    rimasti = rimasti.filter((p) => diQuesto.has(classeEsterna(p)) || !vecchi.has(nomeDi(p)))
  }
  if (rimasti.length === 0) return si('I tuoi test passano tutti.')
  return no(rimasti.length === 1 ? 'Un test fallisce.' : `${rimasti.length} test falliscono.`, rimasti)
}

/** I test iniziali nella versione originale, e quelli nascosti, sul codice di adesso. */
async function conTestOriginali(o: DaControllare, copia: string): Promise<Controllo[]> {
  const { sorgenti, quanti } = o.test
  const iniziali = join(o.partenza, sorgenti)
  await copiaProgetto(o.progetto, copia)
  const nascosti = [...o.chiusi.map((c) => c.nascosti), o.nascosti]
  await sostituisciTest(copia, sorgenti, [iniziali, ...nascosti])
  let { prove } = await lanciaTest(copia, o.test, [], o.signal)
  const classi = async (cartella: string) => new Set((await elencoFile(cartella)).map(classeDi))

  const cambiatoNome =
    'Un metodo o una classe che c’era all’inizio ha cambiato nome, parametri o tipo di ritorno.'
  const partiti = prove.length > 0
  if (!partiti) {
    await sostituisciTest(copia, sorgenti, [iniziali])
    ;({ prove } = await lanciaTest(copia, o.test, [], o.signal))
    if (prove.length === 0) return [no(cambiatoNome), saltato('Da fare dopo il controllo precedente.')]
  }

  const loro = await classi(iniziali)
  const vecchi = prove.filter((p) => loro.has(classeEsterna(p)))
  const rotti = vecchi.filter((p) => !p.passata)
  const rotto =
    rotti.length > 0
      ? no(rotti.length === 1 ? 'Un test iniziale non passa più.' : `${rotti.length} test iniziali non passano più.`, rotti)
      : vecchi.length < quanti
        ? no('Mancano dei test iniziali all’appello: controlla di non aver cambiato pom.xml.')
        : si('I test iniziali passano ancora.')
  if (!partiti) return [rotto, no(cambiatoNome)]

  const passano = async (cartella: string) => {
    const sue = await classi(cartella)
    const suoi = prove.filter((p) => sue.has(classeEsterna(p)))
    return suoi.length > 0 && suoi.every((p) => p.passata)
  }
  const manca = 'Manca ancora qualcosa di quello che chiede il ticket.'
  if (!(await passano(o.nascosti))) return [rotto, no(manca)]
  for (const { numero, nascosti } of o.chiusi) {
    if (!(await passano(nascosti))) {
      return [rotto, no(`Questa modifica ha rotto il ticket ${numero}, che era già chiuso.`)]
    }
  }
  return [rotto, si('Il codice fa quello che chiede il ticket.')]
}

/** Un caso da coprire: una versione del codice corretto con quel solo caso gestito male. */
export interface Caso {
  ticket: number
  caso: string
  cartella: string
}

interface DaMisurare {
  progetto: string
  partenza: string
  corretti: string // i file corretti, da mettere sopra al progetto di partenza
  casi: Caso[]
  appoggio: string
  test: ComandoTest
  signal: AbortSignal
}

const INSIEME = 2 // quante versioni si provano nello stesso momento

/** Quanto valgono i tuoi test: li lancia sul codice corretto e su quello sbagliato in un solo punto. */
export async function misuraTest(o: DaMisurare): Promise<Misura> {
  const { sorgenti } = o.test
  const miei = await testCambiati(o.progetto, o.partenza, sorgenti)
  const base = join(o.appoggio, 'base')
  const nonProvabili: string[] = []
  const vuota = { scritti: 0, sbagliati: [], nonProvabili }
  const nessuno = o.casi.map(({ ticket, caso }) => ({ ticket, caso, coperto: false }))
  if (miei.length === 0) return { ...vuota, casi: nessuno }
  try {
    await copiaProgetto(o.partenza, base)
    await cp(o.corretti, base, { recursive: true })
    await sostituisciTest(base, sorgenti, [join(o.progetto, sorgenti)])
    const soloMiei = () => {
      const classi = miei.filter((p) => !nonProvabili.includes(p)).map(classeDi)
      return [`-Dtest=${classi.join(',')}`, '-Dsurefire.failIfNoSpecifiedTests=false']
    }

    // Un test che usa metodi creati da te qui non compila: si toglie e si riprova con gli altri.
    let giro = await lanciaTest(base, o.test, soloMiei(), o.signal)
    while (giro.prove.length === 0) {
      const daTogliere = nonCompilano(giro.log, sorgenti).filter((p) => !nonProvabili.includes(p))
      if (daTogliere.length === 0) break
      nonProvabili.push(...daTogliere)
      await Promise.all(daTogliere.map((p) => rm(join(base, p), { force: true })))
      if (miei.every((p) => nonProvabili.includes(p))) break
      giro = await lanciaTest(base, o.test, soloMiei(), o.signal)
    }
    const fallitiQui = falliti(giro.prove)
    const buoni = new Set(giro.prove.map(nomeDi).filter((n) => !fallitiQui.has(n)))
    const nomi = nonProvabili.map((p) => p.split('/').at(-1)!)
    const risultato = {
      scritti: await quantiNuovi(o.progetto, o.partenza, miei),
      sbagliati: [...fallitiQui],
      nonProvabili: nomi,
    }
    if (buoni.size === 0) return { ...risultato, casi: nessuno }

    const casi = [...nessuno]
    const coda = o.casi.map((caso, i) => ({ caso, i }))
    const lavora = async () => {
      for (let turno = coda.shift(); turno; turno = coda.shift()) {
        const copia = join(o.appoggio, `caso-${turno.i}`)
        await copiaProgetto(base, copia)
        await cp(turno.caso.cartella, copia, { recursive: true })
        const { prove } = await lanciaTest(copia, o.test, soloMiei(), o.signal)
        const coperto = [...falliti(prove)].some((n) => buoni.has(n))
        casi[turno.i] = { ...casi[turno.i], coperto }
      }
    }
    await Promise.all(Array.from({ length: INSIEME }, lavora))
    return { ...risultato, casi }
  } finally {
    await rm(o.appoggio, { recursive: true, force: true, maxRetries: 5 }).catch(() => {})
  }
}

const TEST_JAVA = /@(?:Test|ParameterizedTest|RepeatedTest)\b/g

/** Quanti test in più ci sono rispetto all'inizio, nei file che hai cambiato. */
async function quantiNuovi(progetto: string, partenza: string, file: string[]) {
  const conta = async (radice: string) => {
    const testi = await Promise.all(file.map((p) => leggiSeEsiste(join(radice, p))))
    return testi.reduce((somma, t) => somma + (t?.match(TEST_JAVA)?.length ?? 0), 0)
  }
  return Math.max(0, (await conta(progetto)) - (await conta(partenza)))
}
