import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useOrderManagement } from '../useOrderManagement'

export function useOrderViewState() {
  const route = useRoute()
  const orderManagement = useOrderManagement(route)
  const deliverDialogRef = ref(null)

  async function handleSubmitDeliver() {
    await orderManagement.submitDeliver(deliverDialogRef.value)
  }

  onMounted(orderManagement.initialize)

  return {
    deliverDialogRef,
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
    handleSubmitDeliver
  }
}
