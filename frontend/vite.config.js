import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'


// This is the configuration file of the Vue.js project.
// Vite is the tool that converts (compiles) the Vue codes we write into simple
// JavaScript that the browser can understand.
export default defineConfig({
  plugins: [vue()],
  base: './'
})
