import { useEffect, useRef, useState, useSyncExternalStore } from 'react'
import { ALTRI_APERTI } from '../../tipiInterview'
import type { Banco, StatoBanco } from './banco'
import { Markdown } from './Markdown'

const SUGGERITI = 6

export function Assistente({ banco, stato }: { banco: Banco; stato: StatoBanco }) {
  const { chat, inArrivo, rifiuto, terminali, terminale } = stato
  const { attivo, riga, aperti } = useSyncExternalStore(
    banco.documenti.ascolta,
    banco.documenti.istantanea,
  )
  const [testo, setTesto] = useState('')
  const [inviata, setInviata] = useState('')
  const [attesa, setAttesa] = useState(false) // spedita, ma il server non l'ha ancora presa
  const campo = useRef<HTMLTextAreaElement>(null)
  const fondo = useRef<HTMLDivElement>(null)
  const occupata = inArrivo !== null || attesa

  useEffect(() => {
    fondo.current?.scrollIntoView({ block: 'end' })
  }, [chat, inArrivo])
  useEffect(() => {
    if (inArrivo !== null) setAttesa(false)
  }, [inArrivo])
  // Una domanda rifiutata torna nel campo, così la correggi e la rimandi.
  useEffect(() => {
    if (!rifiuto) return
    setAttesa(false)
    setTesto((t) => t || inviata)
  }, [rifiuto, inviata])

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
    void banco.chiedi(domanda)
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
      <div tabIndex={0} className="min-h-0 flex-1 space-y-4 overflow-y-auto p-4" aria-live="polite">
        {chat.length === 0 && !occupata && (
          <p className="text-tenue">
            Sa quali file e funzioni ci sono e chi chiama chi. Il codice lo legge solo nei file che
            hai aperto e in quelli che citi con @. Il ticket glielo spieghi tu.
          </p>
        )}
        {chat.map((m, i) =>
          m.da === 'tu' ? (
            <Domanda key={i} testo={m.testo} />
          ) : (
            <div key={i}>
              <Markdown testo={m.testo} />
            </div>
          ),
        )}
        {attesa && <Domanda testo={inviata} />}
        {occupata && (inArrivo ? <Markdown testo={inArrivo} /> : <p className="text-tenue">Pensa…</p>)}
        <div ref={fondo} />
      </div>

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
        <p className="mb-1.5 text-sm text-tenue">
          {legge.length > 0 ? `L'AI legge: ${legge.join('; ')}` : "L'AI non legge file né terminali."}
        </p>
        <textarea
          ref={campo}
          rows={3}
          aria-label="Scrivi all'AI"
          placeholder="Scrivi all'AI"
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
              disabled={!testo.trim() || occupata}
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

function Domanda({ testo }: { testo: string }) {
  return (
    <p className="ml-6 rounded-md bg-velo px-3 py-2 break-words whitespace-pre-wrap">{testo}</p>
  )
}
