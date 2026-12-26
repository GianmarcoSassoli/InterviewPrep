import { lazy, Suspense, useEffect } from 'react'
import { Link, NavLink, Route, Routes, useLocation, useMatch } from 'react-router'
import { archivio, useArchivio } from './db/archivio'
import { Finale } from './schermate/Finale'
import { Interview } from './schermate/Interview'
import { Oggi } from './schermate/Oggi'
import { Pattern } from './schermate/Pattern'
import { Problema } from './schermate/Problema'
import { Problemi } from './schermate/Problemi'
import { Progressi } from './schermate/Progressi'
import { RecapSalvato } from './schermate/RecapSalvato'
import { Spiegazione } from './schermate/Spiegazione'

// Editor e terminali pesano: si caricano solo aprendo una sfida.
const Sfida = lazy(async () => ({ default: (await import('./schermate/Sfida')).Sfida }))

const MENU = [
  ['/', 'Oggi'],
  ['/problemi', 'Problemi'],
  ['/pattern', 'Pattern'],
  ['/interview', 'Interview'],
  ['/progressi', 'Progressi'],
]

export function App() {
  const { pathname } = useLocation()
  const { dati, errore, daSalvare } = useArchivio()
  useEffect(() => {
    window.scrollTo(0, 0)
  }, [pathname])

  // Il banco di lavoro di una sfida occupa tutto lo schermo, senza menu.
  if (useMatch('/interview/:id')) {
    return (
      <Suspense>
        <Routes>
          <Route path="/interview/:id" element={<Sfida />} />
        </Routes>
      </Suspense>
    )
  }

  return (
    <div className="mx-auto max-w-[60rem] px-4 pb-24 sm:px-8">
      <header className="mb-10 flex flex-wrap items-baseline justify-between gap-x-8 gap-y-1 border-b border-linea pt-5 sm:mb-14">
        <Link to="/" className="pb-3 text-lg font-bold">
          InterviewPrep
        </Link>
        <nav aria-label="Menu" className="flex gap-x-2.5 sm:gap-x-6">
          {MENU.map(([a, nome]) => (
            <NavLink
              key={a}
              to={a}
              className={({ isActive }) =>
                `-mb-px border-b-2 pb-3 max-sm:text-sm ${
                  isActive
                    ? 'border-accento font-semibold'
                    : 'border-transparent text-tenue hover:text-inchiostro'
                }`
              }
            >
              {nome}
            </NavLink>
          ))}
        </nav>
      </header>
      {errore && (
        <div role="alert" className="mb-10 rounded-md border-2 border-inchiostro px-5 py-4">
          <p className="font-semibold">
            {daSalvare
              ? 'Le ultime modifiche non sono ancora salvate.'
              : "L'app non riesce a salvare."}
          </p>
          <p className="mt-1">{errore}</p>
          <button type="button" className="bottone mt-3" onClick={() => void archivio.aggiorna()}>
            Riprova
          </button>
        </div>
      )}
      <main>
        {dati && (
          <Routes>
            <Route path="/" element={<Oggi />} />
            <Route path="/problema/:id" element={<Problema />} />
            <Route path="/problemi" element={<Problemi />} />
            <Route path="/pattern/:id?" element={<Pattern />} />
            <Route path="/interview" element={<Interview />} />
            <Route path="/interview/:id/soluzione" element={<Spiegazione />} />
            <Route path="/interview/:id/fine" element={<Finale />} />
            <Route path="/interview/recap/:risultato" element={<RecapSalvato />} />
            <Route path="/progressi" element={<Progressi />} />
            <Route path="*" element={<NonTrovata />} />
          </Routes>
        )}
      </main>
    </div>
  )
}

export function NonTrovata() {
  return (
    <>
      <title>Pagina non trovata</title>
      <h1>Questa pagina non esiste</h1>
      <p className="mt-3">
        <Link to="/" className="collegamento">
          Torna a Oggi
        </Link>
      </p>
    </>
  )
}
