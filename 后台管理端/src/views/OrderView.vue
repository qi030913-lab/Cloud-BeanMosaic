<template>
  <div class="page-space">
    <div class="panel-card toolbar-card">
      <div>
        <h2 class="page-title">订单管理</h2>
        <p class="page-subtitle">订单查询、状态流转、趋势分析和履约跟进。</p>
      </div>
      <div class="toolbar-actions">
        <el-button @click="copyAllVisibleOrderNos">复制当前页订单号</el-button>
        <el-button type="primary" @click="loadOrders">刷新列表</el-button>
      </div>
    </div>

    <EChartCard
      title="订单状态趋势"
      subtitle="按日观察待支付、待发货、待收货和已完成订单变化"
      :option="statusTrendOption"
      height="360px"
    />

    <div class="panel-card filter-card">
      <div class="filter-row">
        <el-input v-model="filters.keyword" placeholder="订单号 / 手机号 / 用户名" clearable @keyup.enter="handleSearch" />
        <el-select v-model="filters.payStatus" placeholder="支付状态" clearable>
          <el-option
            v-for="option in payStatusFilterOptions"
            :key="option.value || 'all'"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        <el-select v-model="filters.orderStatus" placeholder="订单状态" clearable>
          <el-option
            v-for="option in orderStatusFilterOptions"
            :key="option.value || 'all'"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        <el-button type="primary" @click="handleSearch">筛选</el-button>
      </div>
    </div>

    <OrderTable
      :loading="loading"
      :table-data="tableData"
      :page-num="pageNum"
      :page-size="pageSize"
      :total="total"
      @show-detail="showOrderDetail"
      @open-deliver="openDeliverDialog"
      @copy-order-no="copyOrderNo"
      @page-change="handlePageChange"
      @size-change="handleSizeChange"
    />

    <OrderDetailDialog
      :visible="detailDialogVisible"
      :order="currentOrder"
      @update:visible="value => (detailDialogVisible = value)"
    />

    <OrderDeliverDialog
      ref="deliverDialogRef"
      :visible="deliverDialogVisible"
      :form="deliverForm"
      :delivering="delivering"
      @update:visible="value => (deliverDialogVisible = value)"
      @submit="handleSubmitDeliver"
    />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import OrderDeliverDialog from '../components/order/OrderDeliverDialog.vue'
import OrderDetailDialog from '../components/order/OrderDetailDialog.vue'
import OrderTable from '../components/order/OrderTable.vue'
import EChartCard from '../components/EChartCard.vue'
import { useOrderManagement } from '../composables/useOrderManagement'
import { orderStatusFilterOptions, payStatusFilterOptions } from '../lib/orderManagement'

const route = useRoute()
const orderManagement = useOrderManagement(route)
const deliverDialogRef = ref(null)

const loading = orderManagement.loading
const delivering = orderManagement.delivering
const detailDialogVisible = orderManagement.detailDialogVisible
const deliverDialogVisible = orderManagement.deliverDialogVisible
const pageNum = orderManagement.pageNum
const pageSize = orderManagement.pageSize
const total = orderManagement.total
const tableData = orderManagement.tableData
const currentOrder = orderManagement.currentOrder
const filters = orderManagement.filters
const deliverForm = orderManagement.deliverForm
const statusTrendOption = orderManagement.statusTrendOption
const loadOrders = orderManagement.loadOrders
const handleSearch = orderManagement.handleSearch
const handlePageChange = orderManagement.handlePageChange
const handleSizeChange = orderManagement.handleSizeChange
const showOrderDetail = orderManagement.showOrderDetail
const openDeliverDialog = orderManagement.openDeliverDialog
const copyOrderNo = orderManagement.copyOrderNo
const copyAllVisibleOrderNos = orderManagement.copyAllVisibleOrderNos

async function handleSubmitDeliver() {
  await orderManagement.submitDeliver(deliverDialogRef.value)
}

onMounted(orderManagement.initialize)
</script>

<style scoped>
.page-space {
  display: grid;
  gap: 18px;
}

.toolbar-card,
.filter-card {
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

.filter-row {
  display: grid;
  grid-template-columns: 1.3fr 0.8fr 0.8fr auto;
  gap: 12px;
}

@media (max-width: 1100px) {
  .toolbar-card {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-row {
    grid-template-columns: 1fr;
  }
}
</style>
