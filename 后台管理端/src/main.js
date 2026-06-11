import { createApp } from 'vue'
import App from './App.vue'
import { onAuthExpired } from './api/authEvents.js'
import router from './router'
import './styles.css'

const app = createApp(App)

onAuthExpired(() => {
  const currentPath = router.currentRoute.value?.fullPath || '/admin/dashboard'
  const redirect = currentPath === '/login' ? '' : currentPath
  const loginTarget = redirect ? `/login?redirect=${encodeURIComponent(redirect)}` : '/login'

  router.replace(loginTarget)
})

app.use(router)
app.mount('#app')
