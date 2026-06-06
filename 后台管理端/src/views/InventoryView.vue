<template>
  <div class="page-space">
    <div class="summary-grid">
      <div class="panel-card summary-card">
        <div class="summary-card__label">当前列表商品</div>
        <div class="summary-card__value">{{ total }}</div>
      </div>
      <div class="panel-card summary-card">
        <div class="summary-card__label">库存预警商品</div>
        <div class="summary-card__value">{{ warningCount }}</div>
      </div>
      <div class="panel-card summary-card">
        <div class="summary-card__label">当前页库存总量</div>
        <div class="summary-card__value">{{ stockTotal }}</div>
      </div>
      <div class="panel-card summary-card">
        <div class="summary-card__label">已下架商品</div>
        <div class="summary-card__value">{{ offlineCount }}</div>
      </div>
    </div>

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

    <div class="panel-card table-card">
      <div class="filter-row">
        <el-input v-model="filters.keyword" placeholder="搜索商品名称" clearable @keyup.enter="handleSearch" />
        <el-select v-model="filters.status" placeholder="库存状态" clearable>
          <el-option label="全部状态" value="" />
          <el-option label="上架中" value="上架中" />
          <el-option label="库存预警" value="库存预警" />
          <el-option label="已下架" value="已下架" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" style="width: 100%">
        <el-table-column prop="name" label="商品名称" min-width="220" />
        <el-table-column prop="category" label="分类" min-width="140" />
        <el-table-column prop="stock" label="当前库存" width="110" />
        <el-table-column prop="sales" label="累计销量" width="110" />
        <el-table-column label="库存状态" min-width="120">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row)" effect="light">
              {{ statusText(row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openStockDialog(row)">调整库存</el-button>
            <el-button link type="primary" @click="quickRestock(row)">补到 100</el-button>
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

    <el-dialog v-model="stockDialogVisible" title="调整库存" width="420px" destroy-on-close>
      <el-form ref="stockFormRef" label-width="90px" :model="stockForm" :rules="stockRules">
        <el-form-item label="商品名称">
          <div class="stock-name">{{ stockForm.name }}</div>
        </el-form-item>
        <el-form-item label="库存数量" prop="stock">
          <el-input-number v-model="stockForm.stock" :min="0" :step="1" style="width: 100%" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="stockDialogVisible = false">取消</el-button>
        <el-button :loading="saving" type="primary" @click="submitStock">更新库存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchProductPage, updateProductStock } from '../api/admin'

const loading = ref(false)
const saving = ref(false)
const stockDialogVisible = ref(false)
const stockFormRef = ref()
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])

const filters = reactive({
  keyword: '',
  status: ''
})

const stockForm = reactive({
  id: '',
  name: '',
  stock: 0
})

const stockRules = {
  stock: [{ required: true, message: '请输入库存数量', trigger: 'change' }]
}

const warningCount = computed(() => tableData.value.filter(item => item.onSale && item.stock <= 20).length)
const offlineCount = computed(() => tableData.value.filter(item => !item.onSale).length)
const stockTotal = computed(() => tableData.value.reduce((sum, item) => sum + Number(item.stock || 0), 0))

function statusText(row) {
  if (!row.onSale) {
    return '已下架'
  }

  return row.stock <= 20 ? '库存预警' : '库存充足'
}

function statusTagType(row) {
  if (!row.onSale) {
    return 'info'
  }

  return row.stock <= 20 ? 'warning' : 'success'
}

async function loadInventory() {
  loading.value = true

  try {
    const pageData = await fetchProductPage({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: filters.keyword,
      status: filters.status
    })

    tableData.value = pageData.list
    total.value = pageData.total
  } catch (error) {
    ElMessage.error(error.message || '库存数据加载失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadInventory()
}

function handlePageChange(value) {
  pageNum.value = value
  loadInventory()
}

function handleSizeChange(value) {
  pageSize.value = value
  pageNum.value = 1
  loadInventory()
}

function resetFilters() {
  filters.keyword = ''
  filters.status = ''
  handleSearch()
}

function applyWarningFilter() {
  filters.status = '库存预警'
  handleSearch()
}

function openStockDialog(row) {
  stockForm.id = row.id
  stockForm.name = row.name
  stockForm.stock = row.stock
  stockDialogVisible.value = true
}

async function submitStock() {
  try {
    await stockFormRef.value?.validate()
  } catch {
    return
  }

  saving.value = true

  try {
    await updateProductStock({
      id: stockForm.id,
      stock: Number(stockForm.stock)
    })
    ElMessage.success('库存已更新')
    stockDialogVisible.value = false
    loadInventory()
  } catch (error) {
    ElMessage.error(error.message || '更新库存失败')
  } finally {
    saving.value = false
  }
}

async function quickRestock(row) {
  try {
    await updateProductStock({
      id: row.id,
      stock: 100
    })
    ElMessage.success(`已将 ${row.name} 库存补到 100`)
    loadInventory()
  } catch (error) {
    ElMessage.error(error.message || '快速补货失败')
  }
}

onMounted(loadInventory)
</script>

<style scoped>
.page-space {
  display: grid;
  gap: 18px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.summary-card {
  padding: 20px;
}

.summary-card__label {
  color: var(--app-muted);
  font-size: 14px;
}

.summary-card__value {
  margin-top: 10px;
  font-size: 30px;
  font-weight: 700;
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

.filter-row {
  display: grid;
  grid-template-columns: 1.4fr 0.8fr auto;
  gap: 12px;
  margin-bottom: 18px;
}

.table-footer {
  margin-top: 18px;
  display: flex;
  justify-content: flex-end;
}

.stock-name {
  font-weight: 600;
  color: #172033;
}

@media (max-width: 1100px) {
  .summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .toolbar-card {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-row {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .summary-grid {
    grid-template-columns: 1fr;
  }
}
</style>
