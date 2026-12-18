import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

/** Backend origin for the dev/preview proxy — override with API_TARGET when the API is not on :8080. */
const apiTarget = process.env.API_TARGET ?? 'http://localhost:8080'

const proxy = {
  '/api': {
    target: apiTarget,
    changeOrigin: true,
  },
  '/uploads': {
    target: apiTarget,
    changeOrigin: true,
  },
}

export default defineConfig({
  plugins: [react()],
  server: { proxy },
  preview: { proxy },
})
