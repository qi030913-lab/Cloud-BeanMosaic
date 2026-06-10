import { onMounted, ref } from 'vue'
import { useProductManagement } from '../useProductManagement'

export function useProductViewState() {
  const productManagement = useProductManagement()
  const productEditorDialogRef = ref(null)
  const productStockDialogRef = ref(null)

  async function handleSubmitProduct() {
    await productManagement.submitProduct(productEditorDialogRef.value)
  }

  async function handleSubmitStock() {
    await productManagement.submitStock(productStockDialogRef.value)
  }

  onMounted(productManagement.initialize)

  return {
    productEditorDialogRef,
    productStockDialogRef,
    loading: productManagement.loading,
    saving: productManagement.saving,
    stockSaving: productManagement.stockSaving,
    dialogVisible: productManagement.dialogVisible,
    stockDialogVisible: productManagement.stockDialogVisible,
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
    toggleProductStatus: productManagement.toggleProductStatus,
    handleBatchOffline: productManagement.handleBatchOffline,
    handleSubmitProduct,
    handleSubmitStock
  }
}
