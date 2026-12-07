import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Le navigateur appelle l'interface, Vite relaie vers la passerelle.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/query': 'http://localhost:8888',
      '/commands': 'http://localhost:8888',
    },
  },
})
