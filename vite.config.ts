import { resolve } from 'node:path'
import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'
import { interview } from './server/interview/index.ts'
import { salvaSuFile } from './server/salvaSuFile.ts'

const qui = (percorso: string) => resolve(import.meta.dirname, percorso)

export default defineConfig({
  plugins: [
    react(),
    tailwindcss(),
    salvaSuFile(qui('dati/progressi.json')),
    interview(qui('interview'), qui('dati/interview.json')),
  ],
  server: {
    port: 5173,
    strictPort: true, // un solo indirizzo, e l'app non parte due volte per sbaglio
    open: true,
    // Salvare i progressi o lavorare a una sfida non deve ricaricare la pagina.
    watch: { ignored: [qui('dati/**'), qui('interview/**')] },
  },
  optimizeDeps: { entries: ['index.html'] }, // non le pagine dentro interview
  preview: { port: 5173, strictPort: true },
  test: { environment: 'node', include: ['tests/**/*.test.ts'] },
})
