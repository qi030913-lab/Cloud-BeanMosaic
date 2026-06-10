import { useUserActions } from './user/useUserActions'
import { useUserList } from './user/useUserList'

export function useUserManagement() {
  const list = useUserList()
  const actions = useUserActions()

  return {
    loading: list.loading,
    dialogVisible: actions.dialogVisible,
    currentUser: actions.currentUser,
    keyword: list.keyword,
    pageNum: list.pageNum,
    pageSize: list.pageSize,
    total: list.total,
    tableData: list.tableData,
    loadUsers: list.loadUsers,
    handleSearch: list.handleSearch,
    handlePageChange: list.handlePageChange,
    handleSizeChange: list.handleSizeChange,
    showUserDetail: actions.showUserDetail,
    viewUserOrders: actions.viewUserOrders
  }
}
