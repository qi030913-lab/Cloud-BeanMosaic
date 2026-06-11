import { getProductStatusTagType } from '../lib/productManagement'
import { useProductCatalog } from './product/useProductCatalog'
import { useProductDialogs } from './product/useProductDialogs'

export function useProductManagement() {
  const catalog = useProductCatalog()
  const dialogs = useProductDialogs(
    catalog.categories,
    catalog.selectedRows,
    catalog.loadProducts
  )

  return {
    loading: catalog.loading,
    saving: dialogs.saving,
    stockSaving: dialogs.stockSaving,
    dialogVisible: dialogs.dialogVisible,
    stockDialogVisible: dialogs.stockDialogVisible,
    previewVisible: dialogs.previewVisible,
    previewProduct: dialogs.previewProduct,
    pageNum: catalog.pageNum,
    pageSize: catalog.pageSize,
    total: catalog.total,
    categories: catalog.categories,
    tableData: catalog.tableData,
    selectedRows: catalog.selectedRows,
    filters: catalog.filters,
    productForm: dialogs.productForm,
    stockForm: dialogs.stockForm,
    productDialogTitle: dialogs.productDialogTitle,
    statusTagType: getProductStatusTagType,
    initialize: catalog.initialize,
    loadProducts: catalog.loadProducts,
    handleSearch: catalog.handleSearch,
    handlePageChange: catalog.handlePageChange,
    handleSizeChange: catalog.handleSizeChange,
    handleSelectionChange: catalog.handleSelectionChange,
    openCreateDialog: dialogs.openCreateDialog,
    openEditDialog: dialogs.openEditDialog,
    openStockDialog: dialogs.openStockDialog,
    openPreviewDrawer: dialogs.openPreviewDrawer,
    submitProduct: dialogs.submitProduct,
    toggleProductStatus: dialogs.toggleProductStatus,
    submitStock: dialogs.submitStock,
    handleBatchOffline: dialogs.handleBatchOffline
  }
}
