import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchProductPage } from '../../api/admin'

export function useInventoryCatalog() {
  const loading = ref(false)
  const pageNum = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const tableData = ref([])

  const filters = reactive({
    keyword: '',
    status: ''
  })

  const warningCount = computed(() => tableData.value.filter(item => item.onSale && Number(item.stock) <= 20).length)
  const offlineCount = computed(() => tableData.value.filter(item => !item.onSale).length)
  const stockTotal = computed(() => tableData.value.reduce((sum, item) => sum + Number(item.stock || 0), 0))
  const summaryCards = computed(() => [
    { label: '当前列表商品', value: total.value },
    { label: '库存预警商品', value: warningCount.value },
    { label: '当前页库存总量', value: stockTotal.value },
    { label: '已下架商品', value: offlineCount.value }
  ])

  async function loadInventory() {
    loading.value = true

    try {
      const pageData = await fetchProductPage({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: filters.keyword,
        status: filters.status
      })

      tableData.value = pageData.list
      total.value = pageData.total
    } catch (error) {
      ElMessage.error(error.message || '库存数据加载失败')
    } finally {
      loading.value = false
    }
  }

  function handleSearch() {
    pageNum.value = 1
    loadInventory()
  }

  function handlePageChange(value) {
    pageNum.value = value
    loadInventory()
  }

  function handleSizeChange(value) {
    pageSize.value = value
    pageNum.value = 1
    loadInventory()
  }

  function resetFilters() {
    filters.keyword = ''
    filters.status = ''
    handleSearch()
  }

  function applyWarningFilter() {
    filters.status = '库存预警'
    handleSearch()
  }

  return {
    loading,
    pageNum,
    pageSize,
    total,
    tableData,
    filters,
    summaryCards,
    loadInventory,
    handleSearch,
    handlePageChange,
    handleSizeChange,
    resetFilters,
    applyWarningFilter
  }
}
