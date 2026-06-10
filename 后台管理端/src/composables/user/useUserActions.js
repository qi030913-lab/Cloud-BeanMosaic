import { ref } from 'vue'
import { useRouter } from 'vue-router'

export function useUserActions() {
  const router = useRouter()
  const dialogVisible = ref(false)
  const currentUser = ref(null)

  function showUserDetail(row) {
    currentUser.value = row
    dialogVisible.value = true
  }

  function viewUserOrders(row) {
    router.push({
      path: '/admin/orders',
      query: {
        keyword: row.phone
      }
    })
  }

  return {
    dialogVisible,
    currentUser,
    showUserDetail,
    viewUserOrders
  }
}
