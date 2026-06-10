import { getInventoryStatusTagType, getInventoryStatusText } from '../lib/productManagement'
import { useInventoryActions } from './inventory/useInventoryActions'
import { useInventoryCatalog } from './inventory/useInventoryCatalog'

export function useInventoryManagement() {
  const catalog = useInventoryCatalog()
  const actions = useInventoryActions(catalog.loadInventory)

  return {
    loading: catalog.loading,
    saving: actions.saving,
    stockDialogVisible: actions.stockDialogVisible,
    pageNum: catalog.pageNum,
    pageSize: catalog.pageSize,
    total: catalog.total,
    tableData: catalog.tableData,
    filters: catalog.filters,
    stockForm: actions.stockForm,
    summaryCards: catalog.summaryCards,
    statusText: getInventoryStatusText,
    statusTagType: getInventoryStatusTagType,
    loadInventory: catalog.loadInventory,
    handleSearch: catalog.handleSearch,
    handlePageChange: catalog.handlePageChange,
    handleSizeChange: catalog.handleSizeChange,
    resetFilters: catalog.resetFilters,
    applyWarningFilter: catalog.applyWarningFilter,
    openStockDialog: actions.openStockDialog,
    submitStock: actions.submitStock,
    quickRestock: actions.quickRestock
  }
}
