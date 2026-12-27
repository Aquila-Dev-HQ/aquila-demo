import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    // @aquila/cms-client is a symlinked `file:` package (from the aquila-cms repository, checked out next to this
    // one) with its own node_modules/vue.
    // Two copies of Vue silently break reactivity, so always resolve to this app's copy.
    dedupe: ['vue'],
  },
  build: {
    // Spring Boot serves classpath:/static/ at /, so a build written there is served by the site itself.
    outDir: '../target/classes/static',
    emptyOutDir: true,
  },
  server: {
    // During `npm run dev` the CMS API and the site's own API come from a running example site.
    proxy: {
      '/cms': `http://localhost:${process.env.BACKEND_PORT ?? 8080}`,
      '/api': `http://localhost:${process.env.BACKEND_PORT ?? 8080}`,
    },
  },
  test: {
    environment: 'jsdom',
  },
})
