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

    <div class="panel-card table-card">
      <el-table v-loading="loading" :data="tableData" style="width: 100%">
        <el-table-column prop="nickname" label="用户昵称" min-width="180" />
        <el-table-column prop="phone" label="手机号" min-width="150" />
        <el-table-column prop="city" label="城市" min-width="120" />
        <el-table-column prop="orderCount" label="订单数" width="100" />
        <el-table-column prop="level" label="用户标签" min-width="140">
          <template #default="{ row }">
            <el-tag effect="light" :type="row.level === '核心客户' ? 'success' : 'primary'">
              {{ row.level }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showUserDetail(row)">查看资料</el-button>
            <el-button link type="primary" @click="viewUserOrders(row)">查看订单</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :current-page="pageNum"
          :page-size="pageSize"
          :page-sizes="[5, 10, 20]"
          :total="total"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="用户资料" width="420px" destroy-on-close>
      <div v-if="currentUser" class="detail-grid">
        <div><span>用户昵称：</span>{{ currentUser.nickname }}</div>
        <div><span>手机号：</span>{{ currentUser.phone }}</div>
        <div><span>城市：</span>{{ currentUser.city }}</div>
        <div><span>订单数：</span>{{ currentUser.orderCount }}</div>
        <div><span>用户标签：</span>{{ currentUser.level }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { fetchUserPage } from '../api/admin'

const router = useRouter()
const loading = ref(false)
const dialogVisible = ref(false)
const currentUser = ref(null)
const keyword = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])

async function loadUsers() {
  loading.value = true

  try {
    const pageData = await fetchUserPage({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value
    })

    tableData.value = pageData.list
    total.value = pageData.total
  } catch (error) {
    ElMessage.error(error.message || '用户数据加载失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadUsers()
}

function handlePageChange(value) {
  pageNum.value = value
  loadUsers()
}

function handleSizeChange(value) {
  pageSize.value = value
  pageNum.value = 1
  loadUsers()
}

function showUserDetail(row) {
  currentUser.value = row
  dialogVisible.value = true
}

function viewUserOrders(row) {
  router.push({
    path: '/admin/orders',
    query: {
      keyword: row.phone
    }
  })
}

onMounted(loadUsers)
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

.table-footer {
  margin-top: 18px;
  display: flex;
  justify-content: flex-end;
}

.detail-grid {
  display: grid;
  gap: 12px;
  line-height: 1.7;
  color: #475467;
}

.detail-grid span {
  color: #172033;
  font-weight: 600;
}

@media (max-width: 900px) {
  .toolbar-card,
  .toolbar-actions {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
