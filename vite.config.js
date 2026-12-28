import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';
import { resolve } from 'path';

export default defineConfig({
  root: 'web',
  envDir: resolve(__dirname, '.'),
  plugins: [react(), tailwindcss()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'web/src'),
    },
  },
  build: {
    outDir: '../dist',
    emptyOutDir: true,
    rollupOptions: {
      input: {
        main: resolve(__dirname, 'web/index.html'),
        auth: resolve(__dirname, 'web/auth/index.html'),
        callback: resolve(__dirname, 'web/auth/callback/index.html'),
        privacy: resolve(__dirname, 'web/privacy.html'),
        deleteAccount: resolve(__dirname, 'web/delete-account.html'),
      },
    },
  },
});
