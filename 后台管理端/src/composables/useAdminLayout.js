import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearLoginSession, getStoredProfile } from '../api/http'
import { adminMenuItems } from '../layouts/adminLayoutMeta'

export function useAdminLayout() {
  const route = useRoute()
  const router = useRouter()
  const profile = ref(getStoredProfile())

  const activePath = computed(() => route.path)
  const headerTitle = computed(() => route.meta.title || '后台管理')

  function handleSelect(index) {
    router.push(index)
  }

  function goLogin() {
    clearLoginSession()
    router.push('/login')
  }

  return {
    profile,
    activePath,
    headerTitle,
    menuItems: adminMenuItems,
    handleSelect,
    goLogin
  }
}
