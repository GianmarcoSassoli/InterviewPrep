import { useEffect, useRef, useState, useSyncExternalStore } from 'react'
import { Anteprima } from './Anteprima'
import type { Proposta } from '../../tipiInterview'
import type { Banco } from './banco'
import { Decisione } from './Decisione'

interface Props {
  banco: Banco
  anteprima: string | null
  proposta: Proposta | null // la modifica dell'agente che aspetta la tua decisione
  className: string
}

/** I file aperti, l'anteprima e la modifica da decidere, uno per scheda. */
export function Centro({ banco, anteprima, proposta, className }: Props) {
  const { documenti } = banco
  const { aperti, attivo, errore } = useSyncExternalStore(documenti.ascolta, documenti.istantanea)
  const [altro, setAltro] = useState<'anteprima' | 'proposta' | null>(null) // null: il codice
  // Una modifica nuova si mostra subito; decisa quella, torna il codice.
  const [vista, setVista] = useState<string | null>(null)
  if ((proposta?.id ?? null) !== vista) {
    setVista(proposta?.id ?? null)
    setAltro(proposta ? 'proposta' : null)
  }
  const suAnteprima = altro === 'anteprima'
  const suCodice = altro === null
  // Aprendo un file, da qualunque punto della pagina, il codice torna davanti.
  const [ultimo, setUltimo] = useState(attivo)
  if (attivo !== ultimo) {
    setUltimo(attivo)
    if (vista === (proposta?.id ?? null)) setAltro(null)
  }
  const conflitto = aperti.find((a) => a.percorso === attivo)?.conflitto

  return (
    <section aria-label="Codice e anteprima" className={`flex min-h-0 flex-col ${className}`}>
      <div className="flex border-b border-linea px-3">
        <div className="flex min-w-0 flex-1 gap-4 overflow-x-auto overflow-y-hidden">
          {aperti.map(({ percorso, daSalvare }) => {
            const nome = percorso.split('/').at(-1)
            const davanti = percorso === attivo && suCodice
            return (
              <span
                key={percorso}
                className={`-mb-px flex items-baseline gap-1.5 border-b-2 whitespace-nowrap ${
                  davanti ? 'border-accento font-semibold' : 'border-transparent text-tenue'
                }`}
              >
                <button
                  type="button"
                  title={percorso}
                  aria-current={davanti || undefined}
                  className="py-1.5 hover:text-inchiostro"
                  onClick={() => {
                    setAltro(null)
                    void documenti.apri(percorso)
                  }}
                >
                  {nome}
                  {daSalvare && <span className="text-accento"> *</span>}
                </button>
                <button
                  type="button"
                  aria-label={`Chiudi ${nome}`}
                  className="px-1 font-normal text-tenue hover:text-inchiostro"
                  onClick={() => void documenti.chiudi(percorso)}
                >
                  ×
                </button>
              </span>
            )
          })}
        </div>
        {anteprima && (
          <button
            type="button"
            aria-current={suAnteprima || undefined}
            onClick={() => setAltro('anteprima')}
            className={`-mb-px ml-4 border-b-2 py-1.5 ${
              suAnteprima
                ? 'border-accento font-semibold'
                : 'border-transparent text-tenue hover:text-inchiostro'
            }`}
          >
            Anteprima
          </button>
        )}
        {proposta && (
          <button
            type="button"
            aria-current={altro === 'proposta' || undefined}
            onClick={() => setAltro('proposta')}
            className={`-mb-px ml-4 border-b-2 py-1.5 whitespace-nowrap text-accento ${
              altro === 'proposta' ? 'border-accento font-semibold' : 'border-transparent'
            }`}
          >
            Modifica da decidere
          </button>
        )}
      </div>

      {errore && suCodice && (
        <p role="alert" className="border-b border-linea bg-velo px-4 py-2">
          {errore}
        </p>
      )}
      {conflitto && attivo && suCodice && (
        <div role="alert" className="border-b border-linea bg-velo px-4 py-2">
          <p>Questo file è cambiato anche fuori da qui, per esempio in Eclipse. Quale versione tieni?</p>
          <div className="mt-2 flex gap-2">
            <button
              type="button"
              className="bottone bottone-piccolo"
              onClick={() => void documenti.risolvi(attivo, 'mia')}
            >
              Quella di questa pagina
            </button>
            <button
              type="button"
              className="bottone bottone-piccolo"
              onClick={() => void documenti.risolvi(attivo, 'disco')}
            >
              Quella sul disco
            </button>
          </div>
        </div>
      )}

      {anteprima && <Anteprima sfida={banco.id} indirizzo={anteprima} visibile={suAnteprima} />}
      {proposta && altro === 'proposta' && (
        <Decisione key={proposta.id} banco={banco} proposta={proposta} />
      )}
      {suCodice && !attivo && (
        <p className="p-4 text-tenue">Apri un file dall'elenco a sinistra.</p>
      )}
      <Editor banco={banco} visibile={suCodice && attivo !== null} />
    </section>
  )
}

function Editor({ banco, visibile }: { banco: Banco; visibile: boolean }) {
  const posto = useRef<HTMLDivElement>(null)
  useEffect(() => banco.documenti.monta(posto.current!), [banco])
  return <div ref={posto} className={`editor min-h-0 flex-1 ${visibile ? '' : 'hidden'}`} />
}
