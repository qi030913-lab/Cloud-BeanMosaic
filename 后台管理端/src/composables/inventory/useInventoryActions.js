import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { updateProductStock } from '../../api/admin'
import { createEmptyStockForm, createStockUpdatePayload, fillStockForm } from '../../lib/productManagement'

async function validateDialog(dialogRef) {
  try {
    await dialogRef?.validate?.()
    return true
  } catch {
    return false
  }
}

export function useInventoryActions(refreshInventory) {
  const saving = ref(false)
  const stockDialogVisible = ref(false)
  const stockForm = reactive(createEmptyStockForm())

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
      await refreshInventory()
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
      await refreshInventory()
    } catch (error) {
      ElMessage.error(error.message || '快速补货失败')
    }
  }

  return {
    saving,
    stockDialogVisible,
    stockForm,
    openStockDialog,
    submitStock,
    quickRestock
  }
}
