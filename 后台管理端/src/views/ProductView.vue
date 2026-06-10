<template>
  <div class="page-space">
    <div class="panel-card toolbar-card">
      <div>
        <h2 class="page-title">商品管理</h2>
        <p class="page-subtitle">支持新增商品、上下架切换、分类筛选和库存联动。</p>
      </div>
      <div class="toolbar-actions">
        <el-button :disabled="!selectedRows.length" @click="handleBatchOffline">批量下架</el-button>
        <el-button type="primary" @click="openCreateDialog">新增商品</el-button>
      </div>
    </div>

    <div class="panel-card filter-card">
      <div class="filter-row">
        <el-input v-model="filters.keyword" placeholder="搜索商品名称或描述" clearable @keyup.enter="handleSearch" />
        <el-select v-model="filters.category" placeholder="分类筛选" clearable>
          <el-option label="全部分类" value="" />
          <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
        <el-select v-model="filters.status" placeholder="状态筛选" clearable>
          <el-option
            v-for="option in productStatusFilterOptions"
            :key="option.value || 'all'"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </div>
    </div>

    <ProductTable
      :loading="loading"
      :table-data="tableData"
      :page-num="pageNum"
      :page-size="pageSize"
      :total="total"
      @selection-change="handleSelectionChange"
      @edit="openEditDialog"
      @toggle-status="toggleProductStatus"
      @open-stock="openStockDialog"
      @page-change="handlePageChange"
      @size-change="handleSizeChange"
    />

    <ProductEditorDialog
      ref="productEditorDialogRef"
      :visible="dialogVisible"
      :title="productDialogTitle"
      :form="productForm"
      :categories="categories"
      :saving="saving"
      @update:visible="value => (dialogVisible = value)"
      @submit="handleSubmitProduct"
    />

    <ProductStockDialog
      ref="productStockDialogRef"
      :visible="stockDialogVisible"
      :form="stockForm"
      :saving="stockSaving"
      @update:visible="value => (stockDialogVisible = value)"
      @submit="handleSubmitStock"
    />
  </div>
</template>

<script setup>
import ProductEditorDialog from '../components/product/ProductEditorDialog.vue'
import ProductStockDialog from '../components/product/ProductStockDialog.vue'
import ProductTable from '../components/product/ProductTable.vue'
import { useProductViewState } from '../composables/product/useProductViewState'
import { productStatusFilterOptions } from '../lib/productManagement'

const productView = useProductViewState()

const productEditorDialogRef = productView.productEditorDialogRef
const productStockDialogRef = productView.productStockDialogRef
const loading = productView.loading
const saving = productView.saving
const stockSaving = productView.stockSaving
const dialogVisible = productView.dialogVisible
const stockDialogVisible = productView.stockDialogVisible
const pageNum = productView.pageNum
const pageSize = productView.pageSize
const total = productView.total
const categories = productView.categories
const tableData = productView.tableData
const selectedRows = productView.selectedRows
const filters = productView.filters
const productForm = productView.productForm
const stockForm = productView.stockForm
const productDialogTitle = productView.productDialogTitle
const handleSearch = productView.handleSearch
const handlePageChange = productView.handlePageChange
const handleSizeChange = productView.handleSizeChange
const handleSelectionChange = productView.handleSelectionChange
const openCreateDialog = productView.openCreateDialog
const openEditDialog = productView.openEditDialog
const openStockDialog = productView.openStockDialog
const toggleProductStatus = productView.toggleProductStatus
const handleBatchOffline = productView.handleBatchOffline
const handleSubmitProduct = productView.handleSubmitProduct
const handleSubmitStock = productView.handleSubmitStock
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
