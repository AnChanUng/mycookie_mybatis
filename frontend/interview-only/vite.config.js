import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath } from 'node:url'

const here = fileURLToPath(new URL('.', import.meta.url))
export default defineConfig({
  root: here,
  base: './',
  plugins: [vue()],
  define: { 'import.meta.env.VITE_DEPLOY_ENV': JSON.stringify('production') },
  build: { outDir: fileURLToPath(new URL('../dist-interview', import.meta.url)), emptyOutDir: true },
})
