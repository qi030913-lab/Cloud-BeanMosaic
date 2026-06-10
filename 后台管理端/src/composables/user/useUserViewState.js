import { useUserManagement } from '../useUserManagement'

export function useUserViewState() {
  const userManagement = useUserManagement()

  return {
    loading: userManagement.loading,
    dialogVisible: userManagement.dialogVisible,
    currentUser: userManagement.currentUser,
    keyword: userManagement.keyword,
    pageNum: userManagement.pageNum,
    pageSize: userManagement.pageSize,
    total: userManagement.total,
    tableData: userManagement.tableData,
    handleSearch: userManagement.handleSearch,
    handlePageChange: userManagement.handlePageChange,
    handleSizeChange: userManagement.handleSizeChange,
    showUserDetail: userManagement.showUserDetail,
    viewUserOrders: userManagement.viewUserOrders
  }
}
