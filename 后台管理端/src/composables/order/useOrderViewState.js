import { onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useDialogSubmit } from '../useDialogSubmit'
import { useOrderManagement } from '../useOrderManagement'

export function useOrderViewState() {
  const route = useRoute()
  const orderManagement = useOrderManagement(route)
  const deliverDialog = useDialogSubmit(orderManagement.submitDeliver)

  onMounted(orderManagement.initialize)

  return {
    deliverDialogRef: deliverDialog.dialogRef,
    loading: orderManagement.loading,
    delivering: orderManagement.delivering,
    detailDialogVisible: orderManagement.detailDialogVisible,
    deliverDialogVisible: orderManagement.deliverDialogVisible,
    pageNum: orderManagement.pageNum,
    pageSize: orderManagement.pageSize,
    total: orderManagement.total,
    tableData: orderManagement.tableData,
    currentOrder: orderManagement.currentOrder,
    filters: orderManagement.filters,
    deliverForm: orderManagement.deliverForm,
    statusTrendOption: orderManagement.statusTrendOption,
    loadOrders: orderManagement.loadOrders,
    handleSearch: orderManagement.handleSearch,
    handlePageChange: orderManagement.handlePageChange,
    handleSizeChange: orderManagement.handleSizeChange,
    showOrderDetail: orderManagement.showOrderDetail,
    openDeliverDialog: orderManagement.openDeliverDialog,
    copyOrderNo: orderManagement.copyOrderNo,
    copyAllVisibleOrderNos: orderManagement.copyAllVisibleOrderNos,
    handleSubmitDeliver: deliverDialog.handleSubmit
  }
}
