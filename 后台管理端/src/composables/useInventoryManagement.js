import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchProductPage, updateProductStock } from '../api/admin'
import {
  createEmptyStockForm,
  createStockUpdatePayload,
  fillStockForm,
  getInventoryStatusTagType,
  getInventoryStatusText
} from '../lib/productManagement'

async function validateDialog(dialogRef) {
  try {
    await dialogRef?.validate?.()
    return true
  } catch {
    return false
  }
}

export function useInventoryManagement() {
  const loading = ref(false)
  const saving = ref(false)
  const stockDialogVisible = ref(false)
  const pageNum = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const tableData = ref([])

  const filters = reactive({
    keyword: '',
    status: ''
  })

  const stockForm = reactive(createEmptyStockForm())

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

  function openStockDialog(row) {
    fillStockForm(stockForm, row)
    stockDialogVisible.value = true
  }

  async function submitStock(dialogRef) {
    const valid = await validateDialog(dialogRef)
    if (!valid) {
      return
    }

    saving.value = true

    try {
      await updateProductStock(createStockUpdatePayload(stockForm))
      ElMessage.success('库存已更新')
      stockDialogVisible.value = false
      await loadInventory()
    } catch (error) {
      ElMessage.error(error.message || '更新库存失败')
    } finally {
      saving.value = false
    }
  }

  async function quickRestock(row) {
    try {
      await updateProductStock({
        id: row.id,
        stock: 100
      })
      ElMessage.success(`已将 ${row.name} 库存补到 100`)
      await loadInventory()
    } catch (error) {
      ElMessage.error(error.message || '快速补货失败')
    }
  }

  return {
    loading,
    saving,
    stockDialogVisible,
    pageNum,
    pageSize,
    total,
    tableData,
    filters,
    stockForm,
    summaryCards,
    statusText: getInventoryStatusText,
    statusTagType: getInventoryStatusTagType,
    loadInventory,
    handleSearch,
    handlePageChange,
    handleSizeChange,
    resetFilters,
    applyWarningFilter,
    openStockDialog,
    submitStock,
    quickRestock
  }
}
