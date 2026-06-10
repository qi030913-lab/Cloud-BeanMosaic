import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchUserPage } from '../../api/admin'

export function useUserList() {
  const loading = ref(false)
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

  onMounted(loadUsers)

  return {
    loading,
    keyword,
    pageNum,
    pageSize,
    total,
    tableData,
    loadUsers,
    handleSearch,
    handlePageChange,
    handleSizeChange
  }
}
