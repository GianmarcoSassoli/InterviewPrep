import { tmpdir } from 'node:os'
import type { createSdkMcpServer } from '@anthropic-ai/claude-agent-sdk'

export const HAIKU = 'claude-haiku-5-5'
export const SONNET = 'claude-sonnet-5-6'

const PROBLEMI: Record<string, string> = {
  authentication_failed:
    'Claude non è collegato. Scrivi "claude auth login" in un terminale, accedi con il tuo abbonamento e riprova.',
  billing_error: 'Il tuo abbonamento Claude non permette questa richiesta.',
  rate_limit: 'Hai raggiunto il limite del tuo abbonamento Claude. Riprova più tardi.',
  overloaded: 'Claude è sovraccarico. Riprova tra poco.',
  server_error: 'Claude non risponde. Riprova tra poco.',
}

/** Usa sempre l'abbonamento: una chiave API presente sul computer non viene considerata. */
function accesso() {
  const pulito = { ...process.env }
  delete pulito.ANTHROPIC_API_KEY
  delete pulito.ANTHROPIC_AUTH_TOKEN
  pulito.CLAUDE_CODE_MAX_RETRIES = '3' // meglio un avviso presto che un'attesa lunga
  return pulito
}

/** Funzioni di questo server che l'AI può chiamare. */
export type Strumenti = NonNullable<Parameters<typeof createSdkMcpServer>[0]['tools']>

export interface Richiesta {
  modello: string
  regole: string
  messaggio: string
  interruttore: AbortController
  suPezzo?: (testo: string) => void
  /** Gli strumenti dell'agente: solo questi, nessuno di quelli di Claude Code. */
  strumenti?: Strumenti
  impegno?: 'low' | 'medium'
}

const STRUMENTI = 'project'
const GIORNO = 24 * 3600_000 // un'approvazione può aspettare quanto vuoi

/**
 * Manda il messaggio a Claude e restituisce la risposta. `suPezzo` riceve il testo man mano.
 * Nessuna impostazione personale, nessuna sessione salvata da Claude Code.
 */
export async function chiedi({
  modello,
  regole,
  messaggio,
  interruttore,
  suPezzo = () => {},
  strumenti = [],
  impegno = 'low',
}: Richiesta): Promise<string> {
  const { createSdkMcpServer, query } = await import('@anthropic-ai/claude-agent-sdk')
  const server = createSdkMcpServer({
    name: STRUMENTI,
    alwaysLoad: true,
    timeout: GIORNO,
    tools: strumenti,
  })
  let risposta = ''
  let problema = ''
  let troppiPassi = false
  const aggiungi = (testo: string) => {
    risposta += testo
    suPezzo(testo)
  }
  try {
    for await (const m of query({
      prompt: messaggio,
      options: {
        model: modello,
        systemPrompt: regole,
        tools: [],
        mcpServers: strumenti.length > 0 ? { [STRUMENTI]: server } : {},
        allowedTools: strumenti.map((s) => `mcp__${STRUMENTI}__${s.name}`),
        permissionMode: 'dontAsk', // ciò che non è nell'elenco qui sopra viene rifiutato
        strictMcpConfig: true,
        settingSources: [],
        persistSession: false,
        maxTurns: strumenti.length > 0 ? 30 : 1,
        effort: impegno,
        title: 'InterviewPrep', // altrimenti chiede a Claude di inventarne uno, a ogni messaggio
        includePartialMessages: true,
        cwd: tmpdir(), // non la cartella del progetto: l'AI non deve sapere dove si trova
        env: accesso(),
        abortController: interruttore,
      },
    })) {
      if (m.type === 'stream_event') {
        const e = m.event
        // Tra uno strumento e l'altro il testo riprende da un nuovo paragrafo.
        if (e.type === 'content_block_start' && e.content_block.type === 'text' && risposta) {
          aggiungi('\n\n')
        }
        if (e.type === 'content_block_delta' && e.delta.type === 'text_delta') {
          aggiungi(e.delta.text)
        }
      } else if (m.type === 'assistant' && m.error) {
        const testo = m.message.content.map((b) => (b.type === 'text' ? b.text : '')).join('')
        problema = PROBLEMI[m.error] ?? `Claude non ha risposto: ${testo || m.error}`
      } else if (m.type === 'result' && m.subtype === 'success' && !m.is_error && !risposta) {
        risposta = m.result
      } else if (m.type === 'result' && m.subtype === 'error_max_turns') {
        troppiPassi = true
      }
    }
  } catch (errore) {
    if (interruttore.signal.aborted) return risposta
    if (!problema && !troppiPassi) {
      throw new Error(`Claude non ha risposto: ${(errore as Error).message}`)
    }
  }
  if (problema) throw new Error(problema)
  if (!risposta && !interruttore.signal.aborted) throw new Error('Claude non ha risposto. Riprova.')
  return risposta.trim()
}
