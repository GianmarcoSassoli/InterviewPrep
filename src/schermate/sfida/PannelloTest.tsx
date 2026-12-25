import type { Prova } from '../../tipiInterview'
import type { Banco, StatoBanco } from './banco'

interface Props {
  banco: Banco
  stato: StatoBanco
  className: string
}

/** "aBookOnLoanCannotBeBorrowed" diventa "a book on loan cannot be borrowed". */
export const inParole = (nome: string) =>
  nome.replace(/(?<=[a-zA-Z\d])(?=[A-Z])/g, ' ').toLowerCase()

export function PannelloTest({ banco, stato, className }: Props) {
  const { test } = stato
  const falliti = test.prove.filter((p) => !p.passata)
  const passati = test.prove.filter((p) => p.passata)
  const apri = (p: Prova) => banco.apriProva(p.classe, p.nome)

  return (
    <section aria-label="Test" className={`flex min-h-0 flex-col ${className}`}>
      <div className="flex items-baseline justify-between border-b border-linea px-3 py-1.5">
        <h2 className="text-[0.9375rem]">Test</h2>
        {test.quando && (
          <span className="text-tenue">
            {new Date(test.quando).toLocaleTimeString('it-IT', {
              hour: '2-digit',
              minute: '2-digit',
            })}
          </span>
        )}
      </div>
      <div className="min-h-0 flex-1 overflow-y-auto px-3 py-2 text-sm">
        {test.prove.length === 0 ? (
          <p className="text-tenue">
            {test.inCorso
              ? 'In corso…'
              : test.nonPartiti
                ? 'I test non sono partiti: leggi il terminale test.'
                : 'Nessun risultato. Premi Esegui test.'}
          </p>
        ) : (
          <>
            <p role="status" className="font-semibold">
              {falliti.length === 0
                ? `Passano tutti (${passati.length})`
                : `${falliti.length} falliti, ${passati.length} passati`}
            </p>
            <ElencoProve prove={falliti} apri={apri} className="mt-2" />
            <ElencoProve prove={passati} apri={apri} className="mt-2 text-tenue" />
          </>
        )}
      </div>
    </section>
  )
}

interface PropsElenco {
  prove: Prova[]
  apri: (p: Prova) => void
  className: string
}

function ElencoProve({ prove, apri, className }: PropsElenco) {
  return (
    <ul className={`space-y-2 ${className}`}>
      {prove.map((p) => (
        <li key={`${p.classe}.${p.nome}`}>
          <button
            type="button"
            title={`${p.classe}.${p.nome}`}
            className={`text-left leading-snug hover:underline ${p.passata ? '' : 'font-semibold'}`}
            onClick={() => apri(p)}
          >
            {inParole(p.nome)}
          </button>
          {p.messaggio && (
            <p className="line-clamp-4 font-mono text-xs break-words whitespace-pre-line text-tenue">
              {p.messaggio}
            </p>
          )}
        </li>
      ))}
    </ul>
  )
}
