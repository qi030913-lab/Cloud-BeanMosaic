<template>
  <div class="page-space">
    <section class="panel-card workspace-panel">
      <div class="workspace-panel__head">
        <div class="workspace-panel__copy">
          <div class="workspace-panel__eyebrow">商品目录</div>
          <h2 class="page-title">商品管理</h2>
          <p class="page-subtitle">支持新增商品、上下架切换、分类筛选和库存联动。</p>
        </div>
        <div class="workspace-panel__side">
          <div class="workspace-panel__meta">
            <el-tag effect="plain" :type="selectedRows.length ? 'primary' : 'info'">
              {{ selectedRows.length ? `已选 ${selectedRows.length} 项` : '支持批量下架' }}
            </el-tag>
          </div>
          <div class="toolbar-actions">
            <el-button :disabled="!selectedRows.length" @click="handleBatchOffline">批量下架</el-button>
            <el-button type="primary" @click="openCreateDialog">新增商品</el-button>
          </div>
        </div>
      </div>

      <div class="workspace-panel__filters product-filters">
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
        <div class="workspace-panel__filter-actions">
          <el-button @click="resetProductFilters">重置</el-button>
          <el-button type="primary" @click="handleSearch">查询</el-button>
        </div>
      </div>
    </section>

    <ProductTable
      :loading="loading"
      :table-data="tableData"
      :page-num="pageNum"
      :page-size="pageSize"
      :total="total"
      @selection-change="handleSelectionChange"
      @preview="openPreviewDrawer"
      @edit="openEditDialog"
      @toggle-status="toggleProductStatus"
      @open-stock="openStockDialog"
      @page-change="handlePageChange"
      @size-change="handleSizeChange"
    />

    <ProductPreviewDrawer
      :visible="previewVisible"
      :product="previewProduct"
      @update:visible="value => (previewVisible = value)"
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
import ProductPreviewDrawer from '../components/product/ProductPreviewDrawer.vue'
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
const previewVisible = productView.previewVisible
const previewProduct = productView.previewProduct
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
const openPreviewDrawer = productView.openPreviewDrawer
const openEditDialog = productView.openEditDialog
const openStockDialog = productView.openStockDialog
const toggleProductStatus = productView.toggleProductStatus
const handleBatchOffline = productView.handleBatchOffline
const handleSubmitProduct = productView.handleSubmitProduct
const handleSubmitStock = productView.handleSubmitStock

function resetProductFilters() {
  filters.keyword = ''
  filters.category = ''
  filters.status = ''
  handleSearch()
}
</script>

<style scoped>
.product-filters {
  grid-template-columns: minmax(0, 1.5fr) repeat(2, minmax(160px, 0.8fr)) auto;
}

@media (max-width: 1180px) {
  .product-filters {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .product-filters > :first-child,
  .product-filters .workspace-panel__filter-actions {
    grid-column: 1 / -1;
  }
}

@media (max-width: 760px) {
  .product-filters {
    grid-template-columns: 1fr;
  }
}
</style>
