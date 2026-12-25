const DI_TROPPO =
  /^(npm_|VITE|NODE_ENV$|INIT_CWD$|ANTHROPIC_|TERM_SESSION_ID$|TERM_PROGRAM_VERSION$|SHELL_SESSION)/

/**
 * L'ambiente dei terminali e dei test: quello del tuo terminale, senza le variabili aggiunte
 * da `npm run dev`, che confonderebbero Maven, npm e nvm, e senza quelle che legherebbero la
 * nuova shell alla finestra di Terminale da cui hai avviato l'app.
 */
export function ambiente(): Record<string, string> {
  const pulito: Record<string, string> = {}
  for (const [nome, valore] of Object.entries(process.env)) {
    if (valore !== undefined && !DI_TROPPO.test(nome)) pulito[nome] = valore
  }
  pulito.TERM_PROGRAM = 'InterviewPrep'
  pulito.PATH = (pulito.PATH ?? '')
    .split(':')
    .filter((p) => !p.endsWith('node_modules/.bin') && !p.endsWith('node-gyp-bin'))
    .join(':')
  return pulito
}
