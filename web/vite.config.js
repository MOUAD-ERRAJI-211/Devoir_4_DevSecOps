import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

// Le site tourne sur http://localhost:5173 et appelle l'API sur une autre origine (http://localhost:8080) :
// c'est le CORS de l'API (app.cors.allowed-origins) qui l'autorise.
export default defineConfig({
  plugins: [vue()],
  server: { port: 5173, strictPort: true },
});
