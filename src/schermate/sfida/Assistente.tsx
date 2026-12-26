import {
  type Dispatch,
  type SetStateAction,
  useEffect,
  useRef,
  useState,
  useSyncExternalStore,
} from 'react'
import { ALTRI_APERTI, type Modo } from '../../tipiInterview'
import type { Banco, StatoBanco } from './banco'
import { Conversazione } from './Conversazione'

const SUGGERITI = 6

const MODI: [Modo, string, string][] = [
  ['ask', 'Ask', 'Risponde sul codice. Non modifica nulla.'],
  ['plan', 'Plan', 'Scrive i passi. Non modifica nulla.'],
  ['agent', 'Agent', 'Scrive i test e le correzioni che descrivi. Ogni modifica la approvi tu.'],
]

interface Props {
  banco: Banco
  stato: StatoBanco
  /** Ciò che stai scrivendo e la modalità: restano anche se passi a un'altra scheda. */
  testo: string
  setTesto: Dispatch<SetStateAction<string>>
  modo: Modo
  setModo: (m: Modo) => void
}

/** La chat con l'AI: l'assistente delle sfide chatbot, oppure l'agente con le sue modalità. */
export function Assistente({ banco, stato, testo, setTesto, modo, setModo }: Props) {
  const { chat, inArrivo, rifiuto, terminali, terminale, agent } = stato
  const aperta = stato.stato === 'in-corso' || !agent
  const { attivo, riga, aperti } = useSyncExternalStore(
    banco.documenti.ascolta,
    banco.documenti.istantanea,
  )
  const [inviata, setInviata] = useState('')
  const [attesa, setAttesa] = useState(false) // spedita, ma il server non l'ha ancora presa
  const campo = useRef<HTMLTextAreaElement>(null)
  const occupata = inArrivo !== null || attesa

  useEffect(() => {
    if (inArrivo !== null) setAttesa(false)
  }, [inArrivo])
  // Una domanda rifiutata torna nel campo, così la correggi e la rimandi.
  useEffect(() => {
    if (!rifiuto) return
    setAttesa(false)
    setTesto((t) => t || inviata)
  }, [rifiuto, inviata, setTesto])

  const nomeTerminale = terminali.find((t) => t.id === terminale)?.nome
  const altri = Math.min(aperti.length - 1, ALTRI_APERTI)
  const legge = [
    attivo && `${attivo.split('/').at(-1)}, riga ${riga}`,
    altri > 0 && (altri === 1 ? 'un altro file aperto' : `altri ${altri} file aperti`),
    nomeTerminale && `terminale ${nomeTerminale}`,
  ].filter(Boolean)

  // La parola con la chiocciola che stai scrivendo, e i file che le somigliano.
  const cerca = testo.match(/(?:^|\s)@([\w./-]*)$/)?.[1]
  const file = ['README.md', ...stato.elenco]
  const suggeriti =
    cerca === undefined
      ? []
      : file
          .filter((p) => p.split('/').at(-1)!.toLowerCase().includes(cerca.toLowerCase()))
          .slice(0, SUGGERITI)

  function completa(percorso: string) {
    const nome = percorso.split('/').at(-1)!
    const unico = file.filter((p) => p.split('/').at(-1) === nome).length === 1
    setTesto(testo.replace(/@[\w./-]*$/, `@${unico ? nome : percorso} `))
    campo.current?.focus()
  }

  function manda() {
    const domanda = testo.trim()
    if (!domanda || occupata || stato.fase !== 'pronto') return
    setInviata(domanda)
    setTesto('')
    setAttesa(true)
    void banco.chiedi(domanda, agent ? modo : undefined)
  }

  function tasto(e: React.KeyboardEvent) {
    if (e.nativeEvent.isComposing) return
    if (e.key === 'Tab' && suggeriti.length > 0 && !e.shiftKey) {
      e.preventDefault()
      completa(suggeriti[0])
    } else if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      manda()
    }
  }

  return (
    <>
      <Conversazione
        messaggi={chat}
        inviata={attesa ? inviata : null}
        inArrivo={inArrivo}
        passi={agent?.passi}
        attesa={agent?.proposta ? 'Aspetta che tu decida sulla modifica.' : 'Pensa…'}
      >
        <p className="text-tenue">
          {agent
            ? 'Può leggere tutto il progetto, ma non conosce il ticket né le risposte del PM: glieli spieghi tu. Non trova il bug al posto tuo.'
            : 'Sa quali file e funzioni ci sono e chi chiama chi. Il codice lo legge solo nei file che hai aperto e in quelli che citi con @. Il ticket glielo spieghi tu.'}
        </p>
      </Conversazione>

      <div className="border-t border-linea p-3">
        {rifiuto && (
          <p role="alert" className="mb-2 rounded-sm bg-velo px-3 py-2">
            {rifiuto}
          </p>
        )}
        {suggeriti.length > 0 && (
          <ul aria-label="File da citare" className="mb-2 rounded-sm border border-linea py-1 text-sm">
            {suggeriti.map((p) => (
              <li key={p} className="first:font-semibold">
                <button
                  type="button"
                  title={p}
                  className="w-full px-3 py-0.5 text-left -outline-offset-2 hover:bg-piano"
                  onClick={() => completa(p)}
                >
                  {p.split('/').at(-1)}
                </button>
              </li>
            ))}
          </ul>
        )}
        {agent && aperta && (
          <fieldset className="mb-2">
            <legend className="sr-only">Modalità</legend>
            <div className="flex gap-4">
              {MODI.map(([valore, nome]) => (
                <label key={valore} className="flex cursor-pointer items-center gap-1.5">
                  <input
                    type="radio"
                    name="modo"
                    className="accent-accento"
                    checked={modo === valore}
                    onChange={() => setModo(valore)}
                  />
                  {nome}
                </label>
              ))}
            </div>
            <p className="mt-1 text-sm text-tenue">{MODI.find(([m]) => m === modo)![2]}</p>
          </fieldset>
        )}
        <p className="mb-1.5 text-sm text-tenue">
          {agent
            ? legge.length > 0 && `Hai davanti: ${legge.join('; ')}`
            : legge.length > 0
              ? `L'AI legge: ${legge.join('; ')}`
              : "L'AI non legge file né terminali."}
        </p>
        <textarea
          ref={campo}
          rows={3}
          aria-label={agent ? "Scrivi all'agente" : "Scrivi all'AI"}
          placeholder={agent ? "Scrivi all'agente" : "Scrivi all'AI"}
          disabled={!aperta}
          className="campo resize-none"
          value={testo}
          onChange={(e) => setTesto(e.target.value)}
          onKeyDown={tasto}
        />
        <div className="mt-2 flex justify-end">
          {inArrivo !== null ? (
            <button
              type="button"
              className="bottone bottone-piccolo"
              onClick={() => banco.manda({ t: 'ferma' })}
            >
              Ferma
            </button>
          ) : (
            <button
              type="button"
              className="bottone bottone-piccolo"
              disabled={!testo.trim() || occupata || !aperta}
              onClick={manda}
            >
              Invia
            </button>
          )}
        </div>
      </div>
    </>
  )
}
