import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchCategories, fetchProductPage } from '../../api/admin'

export function useProductCatalog() {
  const loading = ref(false)
  const pageNum = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const categories = ref([])
  const tableData = ref([])
  const selectedRows = ref([])

  const filters = reactive({
    keyword: '',
    category: '',
    status: ''
  })

  async function loadCategories() {
    categories.value = await fetchCategories()
  }

  async function loadProducts() {
    loading.value = true

    try {
      const pageData = await fetchProductPage({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: filters.keyword,
        category: filters.category,
        status: filters.status
      })

      tableData.value = pageData.list
      total.value = pageData.total
    } catch (error) {
      ElMessage.error(error.message || '商品数据加载失败')
    } finally {
      loading.value = false
    }
  }

  async function initialize() {
    try {
      await loadCategories()
    } catch (error) {
      ElMessage.error(error.message || '分类数据加载失败')
    }

    await loadProducts()
  }

  function handleSearch() {
    pageNum.value = 1
    loadProducts()
  }

  function handlePageChange(value) {
    pageNum.value = value
    loadProducts()
  }

  function handleSizeChange(value) {
    pageSize.value = value
    pageNum.value = 1
    loadProducts()
  }

  function handleSelectionChange(rows) {
    selectedRows.value = rows
  }

  return {
    loading,
    pageNum,
    pageSize,
    total,
    categories,
    tableData,
    selectedRows,
    filters,
    initialize,
    loadProducts,
    handleSearch,
    handlePageChange,
    handleSizeChange,
    handleSelectionChange
  }
}
