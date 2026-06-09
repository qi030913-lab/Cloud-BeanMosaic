<template>
  <div class="page-space">
    <div class="panel-card toolbar-card">
      <div>
        <h2 class="page-title">用户管理</h2>
        <p class="page-subtitle">查看小程序用户、复购情况和基础画像信息。</p>
      </div>
      <div class="toolbar-actions">
        <el-input v-model="keyword" placeholder="搜索昵称 / 手机号 / 城市" clearable @keyup.enter="handleSearch" />
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </div>
    </div>

    <UserTable
      :loading="loading"
      :table-data="tableData"
      :page-num="pageNum"
      :page-size="pageSize"
      :total="total"
      @show-detail="showUserDetail"
      @view-orders="viewUserOrders"
      @page-change="handlePageChange"
      @size-change="handleSizeChange"
    />

    <UserDetailDialog
      :visible="dialogVisible"
      :user="currentUser"
      @update:visible="value => (dialogVisible = value)"
    />
  </div>
</template>

<script setup>
import UserDetailDialog from '../components/user/UserDetailDialog.vue'
import UserTable from '../components/user/UserTable.vue'
import { useUserManagement } from '../composables/useUserManagement'

const userManagement = useUserManagement()
const loading = userManagement.loading
const dialogVisible = userManagement.dialogVisible
const currentUser = userManagement.currentUser
const keyword = userManagement.keyword
const pageNum = userManagement.pageNum
const pageSize = userManagement.pageSize
const total = userManagement.total
const tableData = userManagement.tableData
const handleSearch = userManagement.handleSearch
const handlePageChange = userManagement.handlePageChange
const handleSizeChange = userManagement.handleSizeChange
const showUserDetail = userManagement.showUserDetail
const viewUserOrders = userManagement.viewUserOrders
</script>

<style scoped>
.page-space {
  display: grid;
  gap: 18px;
}

.toolbar-card,
.table-card {
  padding: 20px;
}

.toolbar-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.toolbar-actions {
  display: flex;
  gap: 12px;
}

@media (max-width: 900px) {
  .toolbar-card,
  .toolbar-actions {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
