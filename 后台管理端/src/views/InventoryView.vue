<template>
  <div class="page-space">
    <InventorySummaryGrid :cards="summaryCards" />

    <section class="panel-card workspace-panel">
      <div class="workspace-panel__head">
        <div class="workspace-panel__copy">
          <div class="workspace-panel__eyebrow">库存预警</div>
          <h2 class="page-title">库存管理</h2>
          <p class="page-subtitle">集中查看库存预警、在库数量和补货优先级。</p>
        </div>
        <div class="workspace-panel__side">
          <div class="workspace-panel__meta">
            <el-tag type="danger" effect="plain">预警商品优先补货</el-tag>
          </div>
        </div>
      </div>

      <div class="workspace-panel__filters inventory-filters">
        <el-input v-model="filters.keyword" placeholder="搜索商品名称" clearable @keyup.enter="handleSearch" />
        <el-select v-model="filters.status" placeholder="库存状态" clearable>
          <el-option
            v-for="option in inventoryStatusFilterOptions"
            :key="option.value || 'all'"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        <div class="workspace-panel__filter-actions">
          <el-button @click="applyWarningFilter">仅看预警</el-button>
          <el-button @click="resetFilters">查看全部</el-button>
          <el-button type="primary" @click="handleSearch">查询</el-button>
        </div>
      </div>
    </section>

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
.inventory-filters {
  grid-template-columns: minmax(0, 1.4fr) minmax(160px, 0.8fr) auto;
}

@media (max-width: 980px) {
  .inventory-filters {
    grid-template-columns: 1fr;
  }
}
</style>
