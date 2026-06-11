<template>
  <div class="page-space">
    <section class="panel-card workspace-panel">
      <div class="workspace-panel__head">
        <div class="workspace-panel__copy">
          <div class="workspace-panel__eyebrow">履约与售后</div>
          <h2 class="page-title">订单管理</h2>
          <p class="page-subtitle">订单查询、状态流转、履约处理和趋势分析。</p>
        </div>
        <div class="workspace-panel__side">
          <div class="workspace-panel__meta">
            <el-tag effect="plain" type="info">
              {{ total ? `当前结果 ${total} 单` : '支持支付与订单状态筛选' }}
            </el-tag>
          </div>
          <div class="toolbar-actions">
            <el-button @click="copyAllVisibleOrderNos">复制当前页订单号</el-button>
            <el-button type="primary" @click="loadOrders">刷新列表</el-button>
          </div>
        </div>
      </div>

      <div class="workspace-panel__filters order-filters">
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
        <div class="workspace-panel__filter-actions">
          <el-button @click="resetOrderFilters">重置</el-button>
          <el-button type="primary" @click="handleSearch">筛选</el-button>
        </div>
      </div>
    </section>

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

    <EChartCard
      title="订单状态趋势"
      subtitle="按日观察待支付、待发货、待收货和已完成订单变化"
      :option="statusTrendOption"
      height="320px"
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

function resetOrderFilters() {
  filters.keyword = ''
  filters.payStatus = ''
  filters.orderStatus = ''
  handleSearch()
}
</script>

<style scoped>
.order-filters {
  grid-template-columns: minmax(0, 1.5fr) repeat(2, minmax(160px, 0.8fr)) auto;
}

@media (max-width: 1180px) {
  .order-filters {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .order-filters > :first-child,
  .order-filters .workspace-panel__filter-actions {
    grid-column: 1 / -1;
  }
}

@media (max-width: 760px) {
  .order-filters {
    grid-template-columns: 1fr;
  }
}
</style>
