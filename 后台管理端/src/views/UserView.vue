<template>
  <div class="page-space">
    <div class="panel-card toolbar-card">
      <div>
        <h2 class="page-title">用户管理</h2>
        <p class="page-subtitle">查看小程序用户、复购情况和基础地址信息。</p>
      </div>
      <el-button type="primary">导出用户</el-button>
    </div>

    <div class="panel-card table-card">
      <el-table :data="userTableData" style="width: 100%">
        <el-table-column prop="nickname" label="用户昵称" min-width="180" />
        <el-table-column prop="phone" label="手机号" min-width="160" />
        <el-table-column prop="city" label="城市" min-width="120" />
        <el-table-column prop="orderCount" label="订单数" min-width="120" />
        <el-table-column prop="level" label="用户标签" min-width="140">
          <template #default="{ row }">
            <el-tag effect="light" :type="row.level === '核心客户' ? 'success' : 'primary'">
              {{ row.level }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180">
          <template #default>
            <el-button link type="primary">查看地址</el-button>
            <el-button link type="primary">查看订单</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { userTableData } from '../mock/users'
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

@media (max-width: 900px) {
  .toolbar-card {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
