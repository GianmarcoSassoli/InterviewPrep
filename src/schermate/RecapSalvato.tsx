import { useEffect, useState } from 'react'
import { useParams } from 'react-router'
import { Recap } from '../componenti/Recap'
import { leggiRisultati, leggiSfide } from '../db/interview'
import { dataBreve, giornoDi } from '../logica/date'
import type { Risultato } from '../tipiInterview'
import { Torna } from './Spiegazione'

/** Il recap di una prova passata, dai risultati salvati. */
export function RecapSalvato() {
  const { risultato: id } = useParams()
  const [trovato, setTrovato] = useState<{ risultato: Risultato; titolo: string } | null>(null)
  const [errore, setErrore] = useState('')
  useEffect(() => {
    Promise.all([leggiRisultati(), leggiSfide()]).then(
      ([risultati, sfide]) => {
        const risultato = risultati.find((r) => r.id === id)
        if (!risultato?.recap) return setErrore('Questa prova non ha un recap.')
        const titolo = sfide.find((s) => s.id === risultato.sfida)?.titolo ?? risultato.sfida
        setTrovato({ risultato, titolo })
      },
      (e: Error) => setErrore(e.message),
    )
  }, [id])

  if (errore) {
    return (
      <>
        <title>Recap, InterviewPrep</title>
        <h1>Il recap non è disponibile</h1>
        <p className="mt-3">{errore}</p>
        <Torna agent />
      </>
    )
  }
  if (!trovato) return null
  const { risultato, titolo } = trovato
  return (
    <>
      <title>{`Recap di ${titolo}, InterviewPrep`}</title>
      <h1>{titolo}: il recap</h1>
      <p className="mt-1 text-tenue">{dataBreve(giornoDi(new Date(risultato.consegnataIl)))}</p>
      <Recap dati={risultato.recap!} />
      <Torna agent />
    </>
  )
}
