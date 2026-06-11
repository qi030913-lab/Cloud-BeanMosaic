import { onMounted } from 'vue'
import { useDialogSubmit } from '../useDialogSubmit'
import { useProductManagement } from '../useProductManagement'

export function useProductViewState() {
  const productManagement = useProductManagement()
  const productEditorDialog = useDialogSubmit(productManagement.submitProduct)
  const productStockDialog = useDialogSubmit(productManagement.submitStock)

  onMounted(productManagement.initialize)

  return {
    productEditorDialogRef: productEditorDialog.dialogRef,
    productStockDialogRef: productStockDialog.dialogRef,
    loading: productManagement.loading,
    saving: productManagement.saving,
    stockSaving: productManagement.stockSaving,
    dialogVisible: productManagement.dialogVisible,
    stockDialogVisible: productManagement.stockDialogVisible,
    previewVisible: productManagement.previewVisible,
    previewProduct: productManagement.previewProduct,
    pageNum: productManagement.pageNum,
    pageSize: productManagement.pageSize,
    total: productManagement.total,
    categories: productManagement.categories,
    tableData: productManagement.tableData,
    selectedRows: productManagement.selectedRows,
    filters: productManagement.filters,
    productForm: productManagement.productForm,
    stockForm: productManagement.stockForm,
    productDialogTitle: productManagement.productDialogTitle,
    handleSearch: productManagement.handleSearch,
    handlePageChange: productManagement.handlePageChange,
    handleSizeChange: productManagement.handleSizeChange,
    handleSelectionChange: productManagement.handleSelectionChange,
    openCreateDialog: productManagement.openCreateDialog,
    openEditDialog: productManagement.openEditDialog,
    openStockDialog: productManagement.openStockDialog,
    openPreviewDrawer: productManagement.openPreviewDrawer,
    toggleProductStatus: productManagement.toggleProductStatus,
    handleBatchOffline: productManagement.handleBatchOffline,
    handleSubmitProduct: productEditorDialog.handleSubmit,
    handleSubmitStock: productStockDialog.handleSubmit
  }
}
