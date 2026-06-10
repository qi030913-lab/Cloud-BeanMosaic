<template>
  <div class="page-space">
    <InventorySummaryGrid :cards="summaryCards" />

    <div class="panel-card toolbar-card">
      <div>
        <h2 class="page-title">库存管理</h2>
        <p class="page-subtitle">集中查看库存预警、在库数量和补货优先级。</p>
      </div>
      <div class="toolbar-actions">
        <el-button @click="applyWarningFilter">仅看预警</el-button>
        <el-button type="primary" @click="resetFilters">查看全部</el-button>
      </div>
    </div>

    <div class="panel-card filter-card">
      <div class="filter-row">
        <el-input v-model="filters.keyword" placeholder="搜索商品名称" clearable @keyup.enter="handleSearch" />
        <el-select v-model="filters.status" placeholder="库存状态" clearable>
          <el-option
            v-for="option in inventoryStatusFilterOptions"
            :key="option.value || 'all'"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </div>
    </div>

    <InventoryTable
      :loading="loading"
      :table-data="tableData"
      :page-num="pageNum"
      :page-size="pageSize"
      :total="total"
      :status-text="statusText"
      :status-tag-type="statusTagType"
      @open-stock="openStockDialog"
      @quick-restock="quickRestock"
      @page-change="handlePageChange"
      @size-change="handleSizeChange"
    />

    <ProductStockDialog
      ref="stockDialogRef"
      :visible="stockDialogVisible"
      :form="stockForm"
      :saving="saving"
      @update:visible="value => (stockDialogVisible = value)"
      @submit="handleSubmitStock"
    />
  </div>
</template>

<script setup>
import InventorySummaryGrid from '../components/inventory/InventorySummaryGrid.vue'
import InventoryTable from '../components/inventory/InventoryTable.vue'
import ProductStockDialog from '../components/product/ProductStockDialog.vue'
import { useInventoryViewState } from '../composables/inventory/useInventoryViewState'
import { inventoryStatusFilterOptions } from '../lib/productManagement'

const inventoryView = useInventoryViewState()

const stockDialogRef = inventoryView.stockDialogRef
const loading = inventoryView.loading
const saving = inventoryView.saving
const stockDialogVisible = inventoryView.stockDialogVisible
const pageNum = inventoryView.pageNum
const pageSize = inventoryView.pageSize
const total = inventoryView.total
const tableData = inventoryView.tableData
const filters = inventoryView.filters
const stockForm = inventoryView.stockForm
const summaryCards = inventoryView.summaryCards
const statusText = inventoryView.statusText
const statusTagType = inventoryView.statusTagType
const handleSearch = inventoryView.handleSearch
const handlePageChange = inventoryView.handlePageChange
const handleSizeChange = inventoryView.handleSizeChange
const resetFilters = inventoryView.resetFilters
const applyWarningFilter = inventoryView.applyWarningFilter
const openStockDialog = inventoryView.openStockDialog
const quickRestock = inventoryView.quickRestock
const handleSubmitStock = inventoryView.handleSubmitStock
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
  grid-template-columns: 1.4fr 0.8fr auto;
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
