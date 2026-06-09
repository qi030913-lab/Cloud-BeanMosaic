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
import { onMounted, ref } from 'vue'
import InventorySummaryGrid from '../components/inventory/InventorySummaryGrid.vue'
import InventoryTable from '../components/inventory/InventoryTable.vue'
import ProductStockDialog from '../components/product/ProductStockDialog.vue'
import { useInventoryManagement } from '../composables/useInventoryManagement'
import { inventoryStatusFilterOptions } from '../lib/productManagement'

const inventoryManagement = useInventoryManagement()
const stockDialogRef = ref(null)

const loading = inventoryManagement.loading
const saving = inventoryManagement.saving
const stockDialogVisible = inventoryManagement.stockDialogVisible
const pageNum = inventoryManagement.pageNum
const pageSize = inventoryManagement.pageSize
const total = inventoryManagement.total
const tableData = inventoryManagement.tableData
const filters = inventoryManagement.filters
const stockForm = inventoryManagement.stockForm
const summaryCards = inventoryManagement.summaryCards
const statusText = inventoryManagement.statusText
const statusTagType = inventoryManagement.statusTagType
const handleSearch = inventoryManagement.handleSearch
const handlePageChange = inventoryManagement.handlePageChange
const handleSizeChange = inventoryManagement.handleSizeChange
const resetFilters = inventoryManagement.resetFilters
const applyWarningFilter = inventoryManagement.applyWarningFilter
const openStockDialog = inventoryManagement.openStockDialog
const quickRestock = inventoryManagement.quickRestock

async function handleSubmitStock() {
  await inventoryManagement.submitStock(stockDialogRef.value)
}

onMounted(inventoryManagement.loadInventory)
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
