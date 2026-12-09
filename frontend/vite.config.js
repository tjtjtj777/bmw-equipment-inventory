import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    host: '127.0.0.1',
    port: 5173,
    proxy: {
      '/api': {
        // 用 127.0.0.1 而不是 localhost：Windows 上 Node 可能把 localhost 解析为 IPv6 ::1，
        // 而 Spring Boot 默认只监听 IPv4
        target: 'http://127.0.0.1:8080',
        changeOrigin: true
      }
    }
  }
})
