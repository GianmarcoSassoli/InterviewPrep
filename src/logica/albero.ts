export interface Cartella {
  nome: string
  percorso: string
  cartelle: Cartella[]
  file: { nome: string; percorso: string }[]
}

/**
 * Trasforma l'elenco dei file in un albero. Le cartelle che ne contengono solo un'altra
 * si uniscono: src/main/java/com/library è una voce sola.
 */
export function alberoDi(percorsi: string[]): Cartella {
  const radice: Cartella = { nome: '', percorso: '', cartelle: [], file: [] }
  for (const percorso of percorsi) {
    const parti = percorso.split('/')
    const nome = parti.pop()!
    let qui = radice
    for (const parte of parti) {
      let sotto = qui.cartelle.find((c) => c.nome === parte)
      if (!sotto) {
        const suo = qui.percorso ? `${qui.percorso}/${parte}` : parte
        sotto = { nome: parte, percorso: suo, cartelle: [], file: [] }
        qui.cartelle.push(sotto)
      }
      qui = sotto
    }
    qui.file.push({ nome, percorso })
  }
  return { ...radice, cartelle: radice.cartelle.map(unisci) }
}

function unisci(cartella: Cartella): Cartella {
  const [unica] = cartella.cartelle
  if (cartella.cartelle.length === 1 && cartella.file.length === 0) {
    return unisci({ ...unica, nome: `${cartella.nome}/${unica.nome}` })
  }
  return { ...cartella, cartelle: cartella.cartelle.map(unisci) }
}
