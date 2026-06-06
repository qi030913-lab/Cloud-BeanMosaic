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

    <div class="panel-card table-card">
      <div class="filter-row">
        <el-input v-model="filters.keyword" placeholder="搜索商品名称或描述" clearable @keyup.enter="handleSearch" />
        <el-select v-model="filters.category" placeholder="分类筛选" clearable>
          <el-option label="全部分类" value="" />
          <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
        <el-select v-model="filters.status" placeholder="状态筛选" clearable>
          <el-option label="全部状态" value="" />
          <el-option label="上架中" value="上架中" />
          <el-option label="库存预警" value="库存预警" />
          <el-option label="已下架" value="已下架" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="48" />
        <el-table-column prop="name" label="商品名称" min-width="220" />
        <el-table-column prop="category" label="分类" min-width="140" />
        <el-table-column prop="price" label="售价" width="110">
          <template #default="{ row }">¥ {{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100" />
        <el-table-column prop="sales" label="销量" width="100" />
        <el-table-column prop="tag" label="标签" min-width="120">
          <template #default="{ row }">
            <el-tag effect="light">{{ row.tag }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="light">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditDialog(row)">编辑</el-button>
            <el-button link type="primary" @click="toggleProductStatus(row)">
              {{ row.onSale ? '下架' : '上架' }}
            </el-button>
            <el-button link type="primary" @click="openStockDialog(row)">调库存</el-button>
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

    <el-dialog
      v-model="dialogVisible"
      :title="productForm.id ? '编辑商品' : '新增商品'"
      width="640px"
      destroy-on-close
    >
      <el-form ref="productFormRef" label-width="90px" :model="productForm" :rules="productRules">
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="productForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="productForm.name" maxlength="60" show-word-limit />
        </el-form-item>
        <el-form-item label="商品描述" prop="desc">
          <el-input v-model="productForm.desc" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="售价" prop="price">
            <el-input v-model="productForm.price" placeholder="例如 32.00" />
          </el-form-item>
          <el-form-item label="标签" prop="tag">
            <el-input v-model="productForm.tag" maxlength="20" />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="库存" prop="stock">
            <el-input-number v-model="productForm.stock" :min="0" :step="1" style="width: 100%" />
          </el-form-item>
          <el-form-item label="销量" prop="sales">
            <el-input-number v-model="productForm.sales" :min="0" :step="1" style="width: 100%" />
          </el-form-item>
        </div>
        <el-form-item label="上架状态" prop="onSale">
          <el-switch v-model="productForm.onSale" inline-prompt active-text="上架" inactive-text="下架" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button :loading="saving" type="primary" @click="submitProduct">保存</el-button>
      </template>
    </el-dialog>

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
        <el-button :loading="stockSaving" type="primary" @click="submitStock">更新库存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  fetchCategories,
  fetchProductPage,
  saveProduct,
  updateProductStatus,
  updateProductStock
} from '../api/admin'

const loading = ref(false)
const saving = ref(false)
const stockSaving = ref(false)
const dialogVisible = ref(false)
const stockDialogVisible = ref(false)
const productFormRef = ref()
const stockFormRef = ref()
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const categories = ref([])
const tableData = ref([])
const selectedRows = ref([])

const filters = reactive({
  keyword: '',
  category: '',
  status: ''
})

const productForm = reactive({
  id: '',
  categoryId: '',
  name: '',
  desc: '',
  price: '',
  stock: 0,
  sales: 0,
  tag: '',
  onSale: true
})

const stockForm = reactive({
  id: '',
  name: '',
  stock: 0
})

const productRules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  desc: [{ required: true, message: '请输入商品描述', trigger: 'blur' }],
  price: [
    { required: true, message: '请输入售价', trigger: 'blur' },
    { pattern: /^\d+(\.\d{1,2})?$/, message: '售价格式应为数字，最多两位小数', trigger: 'blur' }
  ],
  stock: [{ required: true, message: '请输入库存', trigger: 'change' }],
  sales: [{ required: true, message: '请输入销量', trigger: 'change' }],
  tag: [{ required: true, message: '请输入标签', trigger: 'blur' }]
}

const stockRules = {
  stock: [{ required: true, message: '请输入库存数量', trigger: 'change' }]
}

function statusTagType(status) {
  if (status === '上架中') {
    return 'success'
  }
  if (status === '库存预警') {
    return 'warning'
  }
  return 'info'
}

function resetProductForm() {
  productForm.id = ''
  productForm.categoryId = ''
  productForm.name = ''
  productForm.desc = ''
  productForm.price = ''
  productForm.stock = 0
  productForm.sales = 0
  productForm.tag = ''
  productForm.onSale = true
}

async function loadCategories() {
  categories.value = await fetchCategories()
}

async function loadProducts() {
  loading.value = true

  try {
    const pageData = await fetchProductPage({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: filters.keyword,
      category: filters.category,
      status: filters.status
    })

    tableData.value = pageData.list
    total.value = pageData.total
  } catch (error) {
    ElMessage.error(error.message || '商品数据加载失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadProducts()
}

function handlePageChange(value) {
  pageNum.value = value
  loadProducts()
}

function handleSizeChange(value) {
  pageSize.value = value
  pageNum.value = 1
  loadProducts()
}

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

function openCreateDialog() {
  resetProductForm()
  dialogVisible.value = true
}

function openEditDialog(row) {
  productForm.id = row.id
  productForm.categoryId = row.categoryId
  productForm.name = row.name
  productForm.desc = row.desc
  productForm.price = row.price
  productForm.stock = row.stock
  productForm.sales = row.sales
  productForm.tag = row.tag
  productForm.onSale = row.onSale
  dialogVisible.value = true
}

function openStockDialog(row) {
  stockForm.id = row.id
  stockForm.name = row.name
  stockForm.stock = row.stock
  stockDialogVisible.value = true
}

async function submitProduct() {
  try {
    await productFormRef.value?.validate()
  } catch {
    return
  }

  saving.value = true

  try {
    const category = categories.value.find(item => item.id === productForm.categoryId)
    await saveProduct({
      id: productForm.id || undefined,
      categoryId: productForm.categoryId,
      category: category?.name || '',
      name: productForm.name.trim(),
      desc: productForm.desc.trim(),
      price: Number(productForm.price).toFixed(2),
      stock: Number(productForm.stock),
      sales: Number(productForm.sales),
      tag: productForm.tag.trim(),
      onSale: Boolean(productForm.onSale)
    })

    ElMessage.success(productForm.id ? '商品已更新' : '商品已创建')
    dialogVisible.value = false
    loadProducts()
  } catch (error) {
    ElMessage.error(error.message || '保存商品失败')
  } finally {
    saving.value = false
  }
}

async function toggleProductStatus(row) {
  try {
    await updateProductStatus({
      id: row.id,
      onSale: !row.onSale
    })
    ElMessage.success(row.onSale ? '商品已下架' : '商品已上架')
    loadProducts()
  } catch (error) {
    ElMessage.error(error.message || '更新商品状态失败')
  }
}

async function submitStock() {
  try {
    await stockFormRef.value?.validate()
  } catch {
    return
  }

  stockSaving.value = true

  try {
    await updateProductStock({
      id: stockForm.id,
      stock: Number(stockForm.stock)
    })
    ElMessage.success('库存已更新')
    stockDialogVisible.value = false
    loadProducts()
  } catch (error) {
    ElMessage.error(error.message || '更新库存失败')
  } finally {
    stockSaving.value = false
  }
}

async function handleBatchOffline() {
  const rows = selectedRows.value.filter(item => item.onSale)

  if (!rows.length) {
    ElMessage.warning('所选商品都已下架')
    return
  }

  try {
    await Promise.all(rows.map(item => updateProductStatus({ id: item.id, onSale: false })))
    ElMessage.success(`已批量下架 ${rows.length} 个商品`)
    loadProducts()
  } catch (error) {
    ElMessage.error(error.message || '批量下架失败')
  }
}

onMounted(async () => {
  try {
    await loadCategories()
  } catch (error) {
    ElMessage.error(error.message || '分类数据加载失败')
  }

  loadProducts()
})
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

.filter-row {
  display: grid;
  grid-template-columns: 1.3fr 0.8fr 0.8fr auto;
  gap: 12px;
  margin-bottom: 18px;
}

.table-footer {
  margin-top: 18px;
  display: flex;
  justify-content: flex-end;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.stock-name {
  font-weight: 600;
  color: #172033;
}

@media (max-width: 1100px) {
  .toolbar-card {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-row,
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
