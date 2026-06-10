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
import OrderDeliverDialog from '../components/order/OrderDeliverDialog.vue'
import OrderDetailDialog from '../components/order/OrderDetailDialog.vue'
import OrderTable from '../components/order/OrderTable.vue'
import EChartCard from '../components/EChartCard.vue'
import { useOrderViewState } from '../composables/order/useOrderViewState'
import { orderStatusFilterOptions, payStatusFilterOptions } from '../lib/orderManagement'

const orderView = useOrderViewState()

const deliverDialogRef = orderView.deliverDialogRef
const loading = orderView.loading
const delivering = orderView.delivering
const detailDialogVisible = orderView.detailDialogVisible
const deliverDialogVisible = orderView.deliverDialogVisible
const pageNum = orderView.pageNum
const pageSize = orderView.pageSize
const total = orderView.total
const tableData = orderView.tableData
const currentOrder = orderView.currentOrder
const filters = orderView.filters
const deliverForm = orderView.deliverForm
const statusTrendOption = orderView.statusTrendOption
const loadOrders = orderView.loadOrders
const handleSearch = orderView.handleSearch
const handlePageChange = orderView.handlePageChange
const handleSizeChange = orderView.handleSizeChange
const showOrderDetail = orderView.showOrderDetail
const openDeliverDialog = orderView.openDeliverDialog
const copyOrderNo = orderView.copyOrderNo
const copyAllVisibleOrderNos = orderView.copyAllVisibleOrderNos
const handleSubmitDeliver = orderView.handleSubmitDeliver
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
