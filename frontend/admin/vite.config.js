import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  // 生产构建固定部署在 https://域名/admin/ 子路径下，本地 dev 不受影响
  base: process.env.NODE_ENV === 'production' ? '/admin/' : '/',
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8079',
        changeOrigin: true
      }
    }
  }
})
