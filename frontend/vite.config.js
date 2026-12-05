import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The React dev server (port 5173) forwards API and Google-login URLs to the
// Spring Boot backend (port 8080). Because the browser only ever talks to
// localhost:5173, the session cookie and CSRF cookie just work.
// changeOrigin:false keeps the Host header as localhost:5173, so Spring builds the
// Google redirect URI as http://localhost:5173/login/oauth2/code/google.
const backend = 'http://127.0.0.1:8080';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      '/api': { target: backend, changeOrigin: false },
      '/oauth2': { target: backend, changeOrigin: false },
      '/login/oauth2': { target: backend, changeOrigin: false },
    },
  },
});
