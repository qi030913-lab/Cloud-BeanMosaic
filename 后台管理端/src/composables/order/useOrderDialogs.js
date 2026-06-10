import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { deliverOrder } from '../../api/admin'
import { createDeliverPayload, createEmptyDeliverForm, fillDeliverForm } from '../../lib/orderManagement'

async function validateDialog(dialogRef) {
  try {
    await dialogRef?.validate?.()
    return true
  } catch {
    return false
  }
}

export function useOrderDialogs(refreshOrders) {
  const delivering = ref(false)
  const detailDialogVisible = ref(false)
  const deliverDialogVisible = ref(false)
  const currentOrder = ref(null)
  const deliverForm = reactive(createEmptyDeliverForm())

  function showOrderDetail(row) {
    currentOrder.value = row
    detailDialogVisible.value = true
  }

  function openDeliverDialog(row) {
    fillDeliverForm(deliverForm, row)
    deliverDialogVisible.value = true
  }

  async function submitDeliver(dialogRef) {
    const valid = await validateDialog(dialogRef)
    if (!valid) {
      return
    }

    delivering.value = true

    try {
      await deliverOrder(createDeliverPayload(deliverForm))
      ElMessage.success('发货成功')
      deliverDialogVisible.value = false
      await refreshOrders()
    } catch (error) {
      ElMessage.error(error.message || '发货失败')
    } finally {
      delivering.value = false
    }
  }

  return {
    delivering,
    detailDialogVisible,
    deliverDialogVisible,
    currentOrder,
    deliverForm,
    showOrderDetail,
    openDeliverDialog,
    submitDeliver
  }
}
