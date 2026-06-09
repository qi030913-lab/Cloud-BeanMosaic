import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { fetchUserPage } from '../api/admin'

export function useUserManagement() {
  const router = useRouter()
  const loading = ref(false)
  const dialogVisible = ref(false)
  const currentUser = ref(null)
  const keyword = ref('')
  const pageNum = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const tableData = ref([])

  async function loadUsers() {
    loading.value = true

    try {
      const pageData = await fetchUserPage({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: keyword.value
      })

      tableData.value = pageData.list
      total.value = pageData.total
    } catch (error) {
      ElMessage.error(error.message || '用户数据加载失败')
    } finally {
      loading.value = false
    }
  }

  function handleSearch() {
    pageNum.value = 1
    loadUsers()
  }

  function handlePageChange(value) {
    pageNum.value = value
    loadUsers()
  }

  function handleSizeChange(value) {
    pageSize.value = value
    pageNum.value = 1
    loadUsers()
  }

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

  onMounted(loadUsers)

  return {
    loading,
    dialogVisible,
    currentUser,
    keyword,
    pageNum,
    pageSize,
    total,
    tableData,
    loadUsers,
    handleSearch,
    handlePageChange,
    handleSizeChange,
    showUserDetail,
    viewUserOrders
  }
}
