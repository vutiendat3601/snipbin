import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig(({ mode }) => {
  const { SNIPBIN_BACKEND } = loadEnv(mode, process.cwd(), 'SNIPBIN_');
  return {
    plugins: [react()],
    server: {
      proxy: {
        '/api/': {
          target: SNIPBIN_BACKEND || 'http://localhost',
          changeOrigin: true,
        },
      },
    },
  };
});
