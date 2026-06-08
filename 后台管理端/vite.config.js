import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import ElementPlus from 'unplugin-element-plus/vite'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')

  return {
    plugins: [
      vue(),
      AutoImport({
        imports: ['vue', 'vue-router'],
        dts: false,
        resolvers: [ElementPlusResolver()]
      }),
      Components({
        dirs: [],
        dts: false,
        resolvers: [ElementPlusResolver()]
      }),
      ElementPlus({
        useSource: true
      })
    ],
    build: {
      rollupOptions: {
        output: {
          manualChunks(id) {
            if (!id.includes('node_modules')) {
              return
            }

            if (id.includes('echarts')) {
              return 'vendor-echarts'
            }

            if (id.includes('element-plus') || id.includes('@element-plus')) {
              return 'vendor-element-plus'
            }

            if (id.includes('vue-router')) {
              return 'vendor-vue-router'
            }

            if (id.includes('/vue/')) {
              return 'vendor-vue'
            }
          }
        }
      }
    },
    server: {
      host: '0.0.0.0',
      port: 5173,
      proxy: {
        '/api': {
          target: env.VITE_PROXY_TARGET || 'http://127.0.0.1:8080',
          changeOrigin: true
        }
      }
    }
  }
})
