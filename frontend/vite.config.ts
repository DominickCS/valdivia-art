import { defineConfig } from 'vite'
import react, { reactCompilerPreset } from '@vitejs/plugin-react'
import babel from '@rolldown/plugin-babel'
import tailwindcss from '@tailwindcss/vite'

// Mirrors the Caddyfile routes so the dev server is same-origin like production.
export default defineConfig({
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/media': {
        target: 'http://localhost:3902',
        rewrite: path => path.replace(/^\/media/, ''),
        headers: { Host: 'artwork.web.garage' },
      },
    },
  },
  plugins: [react(), tailwindcss(), babel({ presets: [reactCompilerPreset()] })],
})
