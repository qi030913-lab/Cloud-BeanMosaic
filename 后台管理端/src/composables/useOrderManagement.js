import { getOrderStatusTagType, getPayStatusTagType } from '../lib/orderManagement'
import { useOrderDialogs } from './order/useOrderDialogs'
import { useOrderList } from './order/useOrderList'
import { useOrderTrend } from './order/useOrderTrend'

export function useOrderManagement(route) {
  const list = useOrderList(route)
  const trend = useOrderTrend()
  const dialogs = useOrderDialogs(list.loadOrders)

  function initialize() {
    trend.loadTrend()
    list.loadOrders()
  }

  return {
    loading: list.loading,
    delivering: dialogs.delivering,
    detailDialogVisible: dialogs.detailDialogVisible,
    deliverDialogVisible: dialogs.deliverDialogVisible,
    pageNum: list.pageNum,
    pageSize: list.pageSize,
    total: list.total,
    tableData: list.tableData,
    currentOrder: dialogs.currentOrder,
    filters: list.filters,
    deliverForm: dialogs.deliverForm,
    statusTrendOption: trend.statusTrendOption,
    orderStatusTag: getOrderStatusTagType,
    payStatusTag: getPayStatusTagType,
    initialize,
    loadOrders: list.loadOrders,
    handleSearch: list.handleSearch,
    handlePageChange: list.handlePageChange,
    handleSizeChange: list.handleSizeChange,
    showOrderDetail: dialogs.showOrderDetail,
    openDeliverDialog: dialogs.openDeliverDialog,
    submitDeliver: dialogs.submitDeliver,
    copyOrderNo: list.copyOrderNo,
    copyAllVisibleOrderNos: list.copyAllVisibleOrderNos
  }
}
