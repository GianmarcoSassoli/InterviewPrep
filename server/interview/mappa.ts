import { javaLanguage } from '@codemirror/lang-java'
import { jsxLanguage, tsxLanguage } from '@codemirror/lang-javascript'

/**
 * La mappa del progetto per l'AI: file, funzioni e chi chiama chi, senza il codice. Le basta per
 * dire dove passa un'azione; per sapere come funziona una parte deve vederne il file.
 */

type Nodo = ReturnType<typeof javaLanguage.parser.parse>['topNode']

interface Funzione {
  nome: string
  indirizzo?: string // "GET /api/books": la richiesta HTTP a cui risponde
  chiama: string[]
}
/** Null: di quel tipo di file si dice solo che esiste. */
export type Mappa = { percorso: string; funzioni: Funzione[] | null }[]

const figli = (nodo: Nodo) => {
  const trovati: Nodo[] = []
  for (let f = nodo.firstChild; f; f = f.nextSibling) trovati.push(f)
  return trovati
}
const unici = (nomi: string[]) => [...new Set(nomi)]

export function mappaDi(file: { percorso: string; testo: string }[]): Mappa {
  const classi = file.filter((f) => f.percorso.endsWith('.java')).flatMap((f) => leggiJava(f.testo, f.percorso))
  return file.map(({ percorso, testo }) => {
    if (percorso.endsWith('.java')) {
      const sue = classi.filter((c) => c.percorso === percorso)
      return { percorso, funzioni: sue.flatMap((c) => funzioniDi(c, classi)) }
    }
    if (/\.[jt]sx?$/.test(percorso)) return { percorso, funzioni: leggiScript(testo, percorso) }
    return { percorso, funzioni: null }
  })
}

/** Una riga per funzione, i file in ordine: "returnBook [POST /api/loans/{id}/return] -> LoanService.returnBook". */
export function scriviMappa(mappa: Mappa): string {
  return mappa
    .map(({ percorso, funzioni }) =>
      [
        percorso,
        ...(funzioni ?? []).map(({ nome, indirizzo, chiama }) => {
          const dove = indirizzo ? ` [${indirizzo}]` : ''
          return `  ${nome}${dove}${chiama.length > 0 ? ` -> ${chiama.join(', ')}` : ''}`
        }),
      ].join('\n'),
    )
    .join('\n')
}

// ---------- Java ----------

interface Metodo {
  nome: string
  indirizzo?: string
  variabili: Map<string, string> // parametri e variabili locali, con il loro tipo
  chiamate: { su: string; nome: string; posizione: number }[] // su: nome di variabile, classe o "this"
}
interface Classe {
  nome: string
  percorso: string
  estende: string | null
  campi: Map<string, string>
  componenti: Set<string> // di un record: i loro nomi sono accessori, come i get
  metodi: Metodo[]
}

/** getTitle, setStatus, isReady: rumore, in una mappa. */
const accessorio = (nome: string) => /^(get|set|is)[A-Z]/.test(nome)

const RICHIESTE: Record<string, string> = {
  GetMapping: 'GET',
  PostMapping: 'POST',
  PutMapping: 'PUT',
  PatchMapping: 'PATCH',
  DeleteMapping: 'DELETE',
  RequestMapping: '',
}

function leggiJava(testo: string, percorso: string): Classe[] {
  const classi: Classe[] = []
  const scritto = (nodo: Nodo | null) => (nodo ? testo.slice(nodo.from, nodo.to) : '')

  /** Il metodo HTTP e il percorso di un'annotazione come @PostMapping("/{id}/return"). */
  const richiesta = (dichiarazione: Nodo) => {
    for (const annotazione of figli(dichiarazione.getChild('Modifiers') ?? dichiarazione)) {
      const nome = scritto(annotazione.getChild('Identifier'))
      if (!(nome in RICHIESTE)) continue
      const stringa = scritto(annotazione).match(/"([^"]*)"/)?.[1] ?? ''
      return { verbo: RICHIESTE[nome], indirizzo: stringa }
    }
    return null
  }
  const tipoDi = (nodo: Nodo) =>
    scritto(nodo.getChild('TypeName') ?? nodo.getChild('GenericType')?.getChild('TypeName') ?? null)

  const visita = (nodo: Nodo, classe: Classe | null, metodo: Metodo | null, prefisso: string) => {
    switch (nodo.name) {
      case 'ClassDeclaration':
      case 'InterfaceDeclaration':
      case 'RecordDeclaration':
      case 'EnumDeclaration':
        classe = {
          nome: scritto(nodo.getChild('Definition')),
          percorso,
          estende: scritto(nodo.getChild('Superclass')?.getChild('TypeName') ?? null) || null,
          campi: new Map(),
          componenti: new Set(),
          metodi: [],
        }
        prefisso = richiesta(nodo)?.indirizzo ?? ''
        classi.push(classe)
        break
      case 'MethodDeclaration': {
        const r = richiesta(nodo)
        metodo = {
          nome: scritto(nodo.getChild('Definition')),
          indirizzo: r ? `${r.verbo} ${prefisso}${r.indirizzo}`.trim() : undefined,
          variabili: new Map(),
          chiamate: [],
        }
        classe?.metodi.push(metodo)
        break
      }
      case 'FieldDeclaration':
      case 'LocalVariableDeclaration':
        for (const v of nodo.getChildren('VariableDeclarator')) {
          const nome = scritto(v.getChild('Definition'))
          ;(metodo?.variabili ?? classe?.campi)?.set(nome, tipoDi(nodo))
        }
        break
      case 'RecordComponent':
        classe?.componenti.add(scritto(nodo.getChild('Definition')))
        break
      case 'FormalParameter':
        metodo?.variabili.set(scritto(nodo.getChild('Definition')), tipoDi(nodo))
        break
      case 'MethodInvocation': {
        const nome = nodo.getChild('MethodName')
        const primo = nodo.firstChild!
        const su =
          primo.name === 'MethodName' || primo.name === 'this'
            ? 'this'
            : primo.name === 'Identifier'
              ? scritto(primo)
              : primo.name === 'FieldAccess' && primo.firstChild?.name === 'this'
                ? scritto(primo.lastChild)
                : null // il risultato di un'altra chiamata: il tipo non si sa
        if (nome && su) metodo?.chiamate.push({ su, nome: scritto(nome), posizione: nome.from })
        break
      }
      case 'MethodReference': {
        const [su, nome] = [nodo.firstChild, nodo.lastChild]
        if (su && nome) {
          metodo?.chiamate.push({ su: scritto(su), nome: scritto(nome), posizione: nome.from })
        }
        break
      }
    }
    for (const figlio of figli(nodo)) visita(figlio, classe, metodo, prefisso)
  }
  visita(javaLanguage.parser.parse(testo).topNode, null, null, '')
  return classi
}

function funzioniDi(classe: Classe, classi: Classe[]): Funzione[] {
  const antenati: Classe[] = []
  for (let c: Classe | undefined = classe; c && !antenati.includes(c); ) {
    antenati.push(c)
    const { estende }: Classe = c
    c = classi.find((x) => x.nome === estende)
  }
  const nota = (nome: string | undefined) => classi.find((c) => c.nome === nome)

  return classe.metodi
    .filter((m) => !accessorio(m.nome))
    .map(({ nome, indirizzo, variabili, chiamate }) => ({
      nome,
      indirizzo,
      chiama: unici(
        chiamate
          .toSorted((a, b) => a.posizione - b.posizione)
          .filter((c) => !accessorio(c.nome))
          .flatMap((c) => {
            if (c.su === 'this') {
              const padrone = antenati.find((a) => a.metodi.some((m) => m.nome === c.nome))
              return padrone ? [padrone === classe ? c.nome : `${padrone.nome}.${c.nome}`] : []
            }
            const tipo =
              variabili.get(c.su) ??
              antenati.map((a) => a.campi.get(c.su)).find((t) => t !== undefined) ??
              c.su
            const classeSua = nota(tipo) // se manca è una libreria: non interessa
            return classeSua && !classeSua.componenti.has(c.nome) ? [`${tipo}.${c.nome}`] : []
          }),
      ),
    }))
}

// ---------- JavaScript e TypeScript ----------

function leggiScript(testo: string, percorso: string): Funzione[] {
  const linguaggio = percorso.includes('.ts') ? tsxLanguage : jsxLanguage
  const albero = linguaggio.parser.parse(testo).topNode
  const scritto = (nodo: Nodo | null) => (nodo ? testo.slice(nodo.from, nodo.to) : '')
  const FUNZIONI = ['ArrowFunction', 'FunctionExpression']

  /** `const f = () => ...` oppure `const f = useCallback(() => ...)`. */
  const contieneFunzione = (valore: Nodo | null) =>
    valore !== null &&
    (FUNZIONI.includes(valore.name) ||
      (valore.name === 'CallExpression' &&
        figli(valore.getChild('ArgList') ?? valore).some((a) => FUNZIONI.includes(a.name))))

  // Prima i nomi che appartengono al progetto: funzioni di questo file e ciò che importa da altri.
  const nostri = new Set<string>(['fetch'])
  const raccogli = (nodo: Nodo) => {
    if (nodo.name === 'ImportDeclaration') {
      if (!/^['"]\./.test(scritto(nodo.getChild('String')))) return
      const nomi = [nodo, ...nodo.getChildren('ImportGroup')]
      for (const n of nomi.flatMap((x) => x.getChildren('VariableDefinition'))) nostri.add(scritto(n))
    }
    if (nodo.name === 'FunctionDeclaration') nostri.add(scritto(nodo.getChild('VariableDefinition')))
    if (nodo.name === 'VariableDefinition' && nodo.nextSibling?.name === 'Equals') {
      if (contieneFunzione(nodo.nextSibling.nextSibling)) nostri.add(scritto(nodo))
    }
    for (const figlio of figli(nodo)) raccogli(figlio)
  }
  raccogli(albero)

  const funzioni: Funzione[] = []
  const nuova = (nome: string) => {
    const funzione: Funzione = { nome, chiama: [] }
    funzioni.push(funzione)
    return funzione
  }
  const visita = (nodo: Nodo, dentro: Funzione | null, oggetto: string) => {
    if (nodo.name === 'ImportDeclaration') return
    if (nodo.name === 'FunctionDeclaration') {
      dentro = nuova(scritto(nodo.getChild('VariableDefinition')))
    } else if (nodo.name === 'VariableDeclaration') {
      for (const definizione of nodo.getChildren('VariableDefinition')) {
        const valore = definizione.nextSibling?.nextSibling ?? null
        if (contieneFunzione(valore)) visita(valore!, nuova(scritto(definizione)), '')
        else if (valore) visita(valore, dentro, scritto(definizione))
      }
      if (nodo.getChildren('VariableDefinition').length > 0) return
    } else if (nodo.name === 'Property') {
      const funzione = nodo.getChild('ParamList') ?? nodo.lastChild
      if (oggetto && (funzione?.name === 'ParamList' || contieneFunzione(funzione))) {
        dentro = nuova(`${oggetto}.${scritto(nodo.getChild('PropertyDefinition'))}`)
        oggetto = ''
      }
    } else if (nodo.name === 'CallExpression') {
      const chi = nodo.firstChild!
      const base = chi.name === 'MemberExpression' ? chi.firstChild! : chi
      if (base.name === 'VariableName' && nostri.has(scritto(base))) {
        // I testi fissi dicono dove va una richiesta: request('GET', '/books').
        const testi = figli(nodo.getChild('ArgList') ?? chi)
          .filter((a) => a.name === 'String' || a.name === 'TemplateString')
          .map(scritto)
        const nome = scritto(chi).replace(/\s+/g, '')
        ;(dentro ??= nuova('(top level)')).chiama.push(
          testi.length > 0 && chi === base ? `${nome}(${testi.join(', ')})` : nome,
        )
      }
    } else if (nodo.name === 'JSXOpenTag' || nodo.name === 'JSXSelfClosingTag') {
      const nome = scritto(nodo.getChild('JSXIdentifier'))
      if (nostri.has(nome)) (dentro ??= nuova('(top level)')).chiama.push(`<${nome}>`)
    }
    for (const figlio of figli(nodo)) visita(figlio, dentro, oggetto)
  }
  visita(albero, null, '')
  return funzioni.map((f) => ({ ...f, chiama: unici(f.chiama) }))
}
