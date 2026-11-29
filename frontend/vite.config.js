import { fileURLToPath, URL } from 'node:url';
import react from '@vitejs/plugin-react';
import { defineConfig, searchForWorkspaceRoot } from 'vite';

const contracts = fileURLToPath(new URL('../gen/ts/', import.meta.url));
const root = fileURLToPath(new URL('.', import.meta.url));

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: { '@proto': contracts.replace(/\/$/, '') },
    dedupe: ['@bufbuild/protobuf'],
  },
  server: {
    port: 3000,
    strictPort: true,
    fs: { allow: [searchForWorkspaceRoot(root), contracts] },
  },
  preview: { port: 3000, strictPort: true },
  test: {
    environment: 'jsdom',
    include: ['src/**/*.test.{js,jsx}'],
    setupFiles: ['./tests/setup.js'],
  },
});
