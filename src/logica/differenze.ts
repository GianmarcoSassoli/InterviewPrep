export interface Riga {
  tipo: 'uguale' | 'tolta' | 'aggiunta'
  testo: string
}

/** Le righe tolte e aggiunte per passare da un testo all'altro (sottosequenza comune più lunga). */
export function differenze(prima: string, dopo: string): Riga[] {
  const a = prima === '' ? [] : prima.replace(/\n$/, '').split('\n')
  const b = dopo === '' ? [] : dopo.replace(/\n$/, '').split('\n')
  let inizio = 0
  while (inizio < a.length && inizio < b.length && a[inizio] === b[inizio]) inizio++
  let fine = 0
  while (
    fine < a.length - inizio &&
    fine < b.length - inizio &&
    a[a.length - 1 - fine] === b[b.length - 1 - fine]
  ) {
    fine++
  }
  const ma = a.slice(inizio, a.length - fine)
  const mb = b.slice(inizio, b.length - fine)

  // comuni[i][j]: righe in comune tra ma da i in poi e mb da j in poi
  const comuni = Array.from({ length: ma.length + 1 }, () => new Array<number>(mb.length + 1).fill(0))
  for (let i = ma.length - 1; i >= 0; i--) {
    for (let j = mb.length - 1; j >= 0; j--) {
      comuni[i][j] =
        ma[i] === mb[j] ? comuni[i + 1][j + 1] + 1 : Math.max(comuni[i + 1][j], comuni[i][j + 1])
    }
  }
  const righe: Riga[] = a.slice(0, inizio).map((testo) => ({ tipo: 'uguale', testo }))
  let i = 0
  let j = 0
  while (i < ma.length || j < mb.length) {
    if (i < ma.length && j < mb.length && ma[i] === mb[j]) {
      righe.push({ tipo: 'uguale', testo: ma[i++] })
      j++
    } else if (j >= mb.length || (i < ma.length && comuni[i + 1][j] >= comuni[i][j + 1])) {
      righe.push({ tipo: 'tolta', testo: ma[i++] })
    } else {
      righe.push({ tipo: 'aggiunta', testo: mb[j++] })
    }
  }
  for (const testo of a.slice(a.length - fine)) righe.push({ tipo: 'uguale', testo })
  return righe
}

/** Solo i punti cambiati, ognuno con qualche riga attorno. */
export function punti(righe: Riga[], attorno = 2): Riga[][] {
  const gruppi: Riga[][] = []
  let ultima = -1 // ultima riga già inserita
  righe.forEach((riga, i) => {
    if (riga.tipo === 'uguale') return
    const da = Math.max(i - attorno, ultima + 1)
    const a = Math.min(i + attorno, righe.length - 1)
    if (da > ultima + 1 || gruppi.length === 0) gruppi.push([])
    gruppi.at(-1)!.push(...righe.slice(da, a + 1))
    ultima = Math.max(ultima, a)
  })
  return gruppi
}
