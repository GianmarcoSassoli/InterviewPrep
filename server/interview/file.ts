import { createHash } from 'node:crypto'
import { chmod, cp, mkdir, readdir, readFile, rm, writeFile } from 'node:fs/promises'
import { basename, dirname, join, relative, resolve, sep } from 'node:path'

/** Cartelle generate: non servono nell'elenco e non vanno copiate. */
const GENERATE = new Set(['node_modules', 'target', 'dist'])
const generata = (percorso: string) => percorso.split('/').some((p) => GENERATE.has(p))

export const daMostrare = (percorso: string) =>
  !generata(percorso) && !percorso.split('/').some((p) => p.startsWith('.')) && percorso !== 'README.md'

export const versioneDi = (testo: string) => createHash('sha1').update(testo).digest('hex')

/** Il percorso completo di un file del progetto. Rifiuta tutto ciò che sta fuori. */
export function dentro(radice: string, percorso: string) {
  const completo = resolve(radice, percorso)
  if (!completo.startsWith(radice + sep)) throw new Error('Il file è fuori dal progetto.')
  return completo
}

/** I file del progetto, in ordine, con le barre in avanti. */
export async function elencoFile(radice: string): Promise<string[]> {
  const trovati: string[] = []
  const visita = async (cartella: string) => {
    for (const voce of await readdir(cartella, { withFileTypes: true })) {
      const percorso = relative(radice, join(cartella, voce.name)).split(sep).join('/')
      if (!daMostrare(percorso)) continue
      if (voce.isDirectory()) await visita(join(cartella, voce.name))
      else if (voce.isFile()) trovati.push(percorso)
    }
  }
  await visita(radice)
  return trovati.sort()
}

export async function leggiFile(radice: string, percorso: string) {
  const testo = await readFile(dentro(radice, percorso), 'utf8')
  return { testo, versione: versioneDi(testo) }
}

export async function leggiSeEsiste(percorso: string): Promise<string | null> {
  try {
    return await readFile(percorso, 'utf8')
  } catch (errore) {
    const { code } = errore as NodeJS.ErrnoException
    if (code === 'ENOENT' || code === 'EISDIR' || code === 'ENOTDIR') return null
    throw errore
  }
}

/**
 * Salva un file solo se sul disco c'è ancora la versione da cui sei partito (null: file nuovo).
 * Se nel frattempo è cambiato, per esempio da Eclipse, non lo tocca e restituisce null.
 */
export async function salvaFile(
  radice: string,
  percorso: string,
  testo: string,
  da: string | null,
): Promise<string | null> {
  const completo = dentro(radice, percorso)
  const attuale = await leggiSeEsiste(completo)
  if ((attuale === null ? null : versioneDi(attuale)) !== da) return null
  await mkdir(dirname(completo), { recursive: true })
  await writeFile(completo, testo)
  return versioneDi(testo)
}

/** Copia un progetto senza le cartelle generate. */
export async function copiaProgetto(da: string, a: string) {
  await rm(a, { recursive: true, force: true })
  await mkdir(dirname(a), { recursive: true })
  await cp(da, a, {
    recursive: true,
    filter: (origine) => !GENERATE.has(basename(origine)),
  })
  await rendiEseguibile(a)
}

/**
 * mvnw deve poter partire anche se la copia della cartella ha perso i permessi. Si riscrive da
 * capo perché macOS può marcare i file ricevuti da un'altra app e rifiutarsi di eseguirli.
 */
async function rendiEseguibile(cartella: string) {
  for (const voce of await readdir(cartella, { withFileTypes: true })) {
    const percorso = join(cartella, voce.name)
    if (voce.isDirectory()) await rendiEseguibile(percorso)
    else if (voce.name === 'mvnw') {
      const testo = await readFile(percorso)
      await rm(percorso)
      await writeFile(percorso, testo)
      await chmod(percorso, 0o755)
    }
  }
}
