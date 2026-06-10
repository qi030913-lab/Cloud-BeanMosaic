import { onMounted } from 'vue'
import { useDialogSubmit } from '../useDialogSubmit'
import { useInventoryManagement } from '../useInventoryManagement'

export function useInventoryViewState() {
  const inventoryManagement = useInventoryManagement()
  const stockDialog = useDialogSubmit(inventoryManagement.submitStock)

  onMounted(inventoryManagement.loadInventory)

  return {
    stockDialogRef: stockDialog.dialogRef,
    loading: inventoryManagement.loading,
    saving: inventoryManagement.saving,
    stockDialogVisible: inventoryManagement.stockDialogVisible,
    pageNum: inventoryManagement.pageNum,
    pageSize: inventoryManagement.pageSize,
    total: inventoryManagement.total,
    tableData: inventoryManagement.tableData,
    filters: inventoryManagement.filters,
    stockForm: inventoryManagement.stockForm,
    summaryCards: inventoryManagement.summaryCards,
    statusText: inventoryManagement.statusText,
    statusTagType: inventoryManagement.statusTagType,
    handleSearch: inventoryManagement.handleSearch,
    handlePageChange: inventoryManagement.handlePageChange,
    handleSizeChange: inventoryManagement.handleSizeChange,
    resetFilters: inventoryManagement.resetFilters,
    applyWarningFilter: inventoryManagement.applyWarningFilter,
    openStockDialog: inventoryManagement.openStockDialog,
    quickRestock: inventoryManagement.quickRestock,
    handleSubmitStock: stockDialog.handleSubmit
  }
}
