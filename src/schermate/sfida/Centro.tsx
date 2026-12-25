import { useEffect, useRef, useState, useSyncExternalStore } from 'react'
import { Anteprima } from './Anteprima'
import type { Banco } from './banco'

interface Props {
  banco: Banco
  anteprima: string | null
  className: string
}

/** I file aperti e l'anteprima, uno per scheda. */
export function Centro({ banco, anteprima, className }: Props) {
  const { documenti } = banco
  const { aperti, attivo, errore } = useSyncExternalStore(documenti.ascolta, documenti.istantanea)
  const [suAnteprima, setSuAnteprima] = useState(false)
  // Aprendo un file, da qualunque punto della pagina, il codice torna davanti.
  const [ultimo, setUltimo] = useState(attivo)
  if (attivo !== ultimo) {
    setUltimo(attivo)
    setSuAnteprima(false)
  }
  const conflitto = aperti.find((a) => a.percorso === attivo)?.conflitto

  return (
    <section aria-label="Codice e anteprima" className={`flex min-h-0 flex-col ${className}`}>
      <div className="flex border-b border-linea px-3">
        <div className="flex min-w-0 flex-1 gap-4 overflow-x-auto overflow-y-hidden">
          {aperti.map(({ percorso, daSalvare }) => {
            const nome = percorso.split('/').at(-1)
            const davanti = percorso === attivo && !suAnteprima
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
                    setSuAnteprima(false)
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
            onClick={() => setSuAnteprima(true)}
            className={`-mb-px ml-4 border-b-2 py-1.5 ${
              suAnteprima
                ? 'border-accento font-semibold'
                : 'border-transparent text-tenue hover:text-inchiostro'
            }`}
          >
            Anteprima
          </button>
        )}
      </div>

      {errore && !suAnteprima && (
        <p role="alert" className="border-b border-linea bg-velo px-4 py-2">
          {errore}
        </p>
      )}
      {conflitto && attivo && !suAnteprima && (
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
      {!suAnteprima && !attivo && (
        <p className="p-4 text-tenue">Apri un file dall'elenco a sinistra.</p>
      )}
      <Editor banco={banco} visibile={!suAnteprima && attivo !== null} />
    </section>
  )
}

function Editor({ banco, visibile }: { banco: Banco; visibile: boolean }) {
  const posto = useRef<HTMLDivElement>(null)
  useEffect(() => banco.documenti.monta(posto.current!), [banco])
  return <div ref={posto} className={`editor min-h-0 flex-1 ${visibile ? '' : 'hidden'}`} />
}
