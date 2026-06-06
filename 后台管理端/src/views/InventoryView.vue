<template>
  <div class="page-space">
    <div class="panel-card toolbar-card">
      <div>
        <h2 class="page-title">库存管理</h2>
        <p class="page-subtitle">集中查看库存预警、在库数量和补货优先级。</p>
      </div>
      <el-button type="primary">批量补货登记</el-button>
    </div>

    <div class="panel-card table-card">
      <el-table :data="productTableData" style="width: 100%">
        <el-table-column prop="name" label="商品名称" min-width="220" />
        <el-table-column prop="category" label="分类" min-width="150" />
        <el-table-column prop="stock" label="当前库存" />
        <el-table-column prop="sales" label="近30日销量" />
        <el-table-column label="库存状态">
          <template #default="{ row }">
            <el-tag :type="row.stock <= 20 ? 'warning' : 'success'" effect="light">
              {{ row.stock <= 20 ? '库存预警' : '库存充足' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180">
          <template #default>
            <el-button link type="primary">增加库存</el-button>
            <el-button link type="primary">调整阈值</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { productTableData } from '../mock/products'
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

@media (max-width: 900px) {
  .toolbar-card {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
