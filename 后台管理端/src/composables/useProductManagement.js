import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  fetchCategories,
  fetchProductPage,
  saveProduct,
  updateProductStatus,
  updateProductStock
} from '../api/admin'
import {
  createEmptyProductForm,
  createEmptyStockForm,
  createProductSavePayload,
  createStockUpdatePayload,
  fillProductForm,
  fillStockForm,
  getProductStatusTagType
} from '../lib/productManagement'

async function validateDialog(dialogRef) {
  try {
    await dialogRef?.validate?.()
    return true
  } catch {
    return false
  }
}

export function useProductManagement() {
  const loading = ref(false)
  const saving = ref(false)
  const stockSaving = ref(false)
  const dialogVisible = ref(false)
  const stockDialogVisible = ref(false)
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

  const productForm = reactive(createEmptyProductForm())
  const stockForm = reactive(createEmptyStockForm())

  const productDialogTitle = computed(() => (productForm.id ? '编辑商品' : '新增商品'))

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

  function openCreateDialog() {
    fillProductForm(productForm, createEmptyProductForm())
    dialogVisible.value = true
  }

  function openEditDialog(row) {
    fillProductForm(productForm, row)
    dialogVisible.value = true
  }

  function openStockDialog(row) {
    fillStockForm(stockForm, row)
    stockDialogVisible.value = true
  }

  async function submitProduct(dialogRef) {
    const valid = await validateDialog(dialogRef)
    if (!valid) {
      return
    }

    saving.value = true

    try {
      await saveProduct(createProductSavePayload(productForm, categories.value))
      ElMessage.success(productForm.id ? '商品已更新' : '商品已创建')
      dialogVisible.value = false
      await loadProducts()
    } catch (error) {
      ElMessage.error(error.message || '保存商品失败')
    } finally {
      saving.value = false
    }
  }

  async function toggleProductStatus(row) {
    try {
      await updateProductStatus({
        id: row.id,
        onSale: !row.onSale
      })
      ElMessage.success(row.onSale ? '商品已下架' : '商品已上架')
      await loadProducts()
    } catch (error) {
      ElMessage.error(error.message || '更新商品状态失败')
    }
  }

  async function submitStock(dialogRef) {
    const valid = await validateDialog(dialogRef)
    if (!valid) {
      return
    }

    stockSaving.value = true

    try {
      await updateProductStock(createStockUpdatePayload(stockForm))
      ElMessage.success('库存已更新')
      stockDialogVisible.value = false
      await loadProducts()
    } catch (error) {
      ElMessage.error(error.message || '更新库存失败')
    } finally {
      stockSaving.value = false
    }
  }

  async function handleBatchOffline() {
    const rows = selectedRows.value.filter(item => item.onSale)

    if (!rows.length) {
      ElMessage.warning('所选商品都已下架')
      return
    }

    try {
      await Promise.all(rows.map(item => updateProductStatus({ id: item.id, onSale: false })))
      ElMessage.success(`已批量下架 ${rows.length} 个商品`)
      await loadProducts()
    } catch (error) {
      ElMessage.error(error.message || '批量下架失败')
    }
  }

  return {
    loading,
    saving,
    stockSaving,
    dialogVisible,
    stockDialogVisible,
    pageNum,
    pageSize,
    total,
    categories,
    tableData,
    selectedRows,
    filters,
    productForm,
    stockForm,
    productDialogTitle,
    statusTagType: getProductStatusTagType,
    initialize,
    loadProducts,
    handleSearch,
    handlePageChange,
    handleSizeChange,
    handleSelectionChange,
    openCreateDialog,
    openEditDialog,
    openStockDialog,
    submitProduct,
    toggleProductStatus,
    submitStock,
    handleBatchOffline
  }
}
