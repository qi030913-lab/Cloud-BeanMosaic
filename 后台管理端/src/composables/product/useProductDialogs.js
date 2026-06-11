import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { saveProduct, updateProductStatus, updateProductStock } from '../../api/admin'
import {
  createEmptyProductForm,
  createEmptyStockForm,
  createProductSavePayload,
  createStockUpdatePayload,
  fillProductForm,
  fillStockForm
} from '../../lib/productManagement'

async function validateDialog(dialogRef) {
  try {
    await dialogRef?.validate?.()
    return true
  } catch {
    return false
  }
}

export function useProductDialogs(categoriesRef, selectedRowsRef, refreshProducts) {
  const saving = ref(false)
  const stockSaving = ref(false)
  const dialogVisible = ref(false)
  const stockDialogVisible = ref(false)
  const previewVisible = ref(false)
  const previewProduct = ref(null)

  const productForm = reactive(createEmptyProductForm())
  const stockForm = reactive(createEmptyStockForm())

  const productDialogTitle = computed(() => (productForm.id ? '编辑商品' : '新增商品'))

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

  function openPreviewDrawer(row) {
    previewProduct.value = row
    previewVisible.value = true
  }

  async function submitProduct(dialogRef) {
    const valid = await validateDialog(dialogRef)
    if (!valid) {
      return
    }

    saving.value = true

    try {
      await saveProduct(createProductSavePayload(productForm, categoriesRef.value))
      ElMessage.success(productForm.id ? '商品已更新' : '商品已创建')
      dialogVisible.value = false
      await refreshProducts()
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
      await refreshProducts()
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
      await refreshProducts()
    } catch (error) {
      ElMessage.error(error.message || '更新库存失败')
    } finally {
      stockSaving.value = false
    }
  }

  async function handleBatchOffline() {
    const rows = selectedRowsRef.value.filter(item => item.onSale)

    if (!rows.length) {
      ElMessage.warning('所选商品都已下架')
      return
    }

    try {
      await Promise.all(rows.map(item => updateProductStatus({ id: item.id, onSale: false })))
      ElMessage.success(`已批量下架 ${rows.length} 个商品`)
      await refreshProducts()
    } catch (error) {
      ElMessage.error(error.message || '批量下架失败')
    }
  }

  return {
    saving,
    stockSaving,
    dialogVisible,
    stockDialogVisible,
    previewVisible,
    previewProduct,
    productForm,
    stockForm,
    productDialogTitle,
    openCreateDialog,
    openEditDialog,
    openStockDialog,
    openPreviewDrawer,
    submitProduct,
    toggleProductStatus,
    submitStock,
    handleBatchOffline
  }
}
