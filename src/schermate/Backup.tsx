import { useRef, useState } from 'react'
import { archivio, useDati } from '../db/archivio'
import { creaBackup, leggiBackup, ripristina, type Backup as TipoBackup } from '../db/backup'
import { leggiRisultati, scriviRisultati } from '../db/interview'
import { dataMedia, giornoDi } from '../logica/date'

const quando = (iso: string) => {
  const data = new Date(iso)
  const ora = data.toLocaleTimeString('it-IT', { hour: '2-digit', minute: '2-digit' })
  return `${dataMedia(giornoDi(data), giornoDi(new Date()))} alle ${ora}`
}

export function Backup() {
  const dati = useDati()
  const campo = useRef<HTMLInputElement>(null)
  const [daImportare, setDaImportare] = useState<TipoBackup | null>(null)
  const [messaggio, setMessaggio] = useState('')

  async function esporta() {
    setMessaggio('')
    let backup: TipoBackup
    try {
      backup = creaBackup(dati, await leggiRisultati())
    } catch (errore) {
      setMessaggio(`Backup non creato. ${(errore as Error).message}`)
      return
    }
    const url = URL.createObjectURL(
      new Blob([JSON.stringify(backup, null, 2)], { type: 'application/json' }),
    )
    const link = document.createElement('a')
    link.href = url
    link.download = `interview-prep-${giornoDi(new Date())}.json`
    link.click()
    setTimeout(() => URL.revokeObjectURL(url), 1000)
    archivio.modifica((d) => ({ ...d, ultimoBackup: backup.esportatoIl }))
    setMessaggio('Backup scaricato.')
  }

  async function scegli(file: File | undefined) {
    if (!file) return
    setMessaggio('')
    setDaImportare(null)
    try {
      setDaImportare(leggiBackup(await file.text()))
    } catch (errore) {
      setMessaggio(`${(errore as Error).message} I tuoi dati non sono cambiati.`)
    }
    if (campo.current) campo.current.value = '' // permette di riscegliere lo stesso file
  }

  async function sostituisci() {
    if (!daImportare) return
    try {
      if (daImportare.interview) await scriviRisultati(daImportare.interview)
    } catch (errore) {
      setMessaggio(`${(errore as Error).message} I tuoi dati non sono cambiati.`)
      return
    }
    archivio.modifica((d) => ripristina(d, daImportare))
    setDaImportare(null)
    setMessaggio('Backup importato.')
  }

  return (
    <>
      <title>Backup, InterviewPrep</title>
      <h1>Backup</h1>
      <p className="mt-3 max-w-prose">
        I tuoi progressi stanno nel file <strong>dati/progressi.json</strong>, dentro la cartella
        dell'app: ogni browser di questo computer vede gli stessi. Un backup serve se perdi la
        cartella o vuoi tornare indietro. Contiene anche le consegne riuscite delle interview, non il
        codice delle sfide.
      </p>

      <div className="mt-10 space-y-12">
        <section>
          <h2>Esporta</h2>
          <p className="mt-1 mb-4 text-tenue">
            {dati.ultimoBackup
              ? `Ultima esportazione: ${quando(dati.ultimoBackup)}.`
              : 'Non hai ancora esportato nulla.'}
          </p>
          <button type="button" className="bottone bottone-pieno" onClick={() => void esporta()}>
            Esporta backup
          </button>
        </section>

        <section>
          <h2>Importa</h2>
          <p className="mt-1 mb-4 text-tenue">
            Sostituisce tutti i dati attuali con quelli del backup.
          </p>
          <input
            ref={campo}
            type="file"
            accept="application/json,.json"
            className="sr-only"
            tabIndex={-1}
            aria-hidden="true"
            onChange={(e) => void scegli(e.target.files?.[0])}
          />
          {daImportare ? (
            <div className="max-w-prose rounded-sm border border-bordo p-5">
              <p>
                Il backup del {quando(daImportare.esportatoIl)} contiene {daImportare.stati.length}{' '}
                problemi iniziati e {daImportare.tentativi.length} tentativi. Vuoi sostituire i dati
                attuali?
              </p>
              <div className="mt-4 flex flex-wrap gap-3">
                <button type="button" className="bottone bottone-pieno" onClick={() => void sostituisci()}>
                  Sostituisci
                </button>
                <button type="button" className="bottone" onClick={() => setDaImportare(null)}>
                  Lascia tutto com'è
                </button>
              </div>
            </div>
          ) : (
            <button type="button" className="bottone" onClick={() => campo.current?.click()}>
              Scegli un file
            </button>
          )}
        </section>

        <p role="status" className="font-semibold">
          {messaggio}
        </p>
      </div>
    </>
  )
}
