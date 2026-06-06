<template>
  <div class="page-space">
    <div class="panel-card toolbar-card">
      <div>
        <h2 class="page-title">商品管理</h2>
        <p class="page-subtitle">支持新增商品、上下架、分类维护和库存同步。</p>
      </div>
      <div class="toolbar-actions">
        <el-button>批量下架</el-button>
        <el-button type="primary">新增商品</el-button>
      </div>
    </div>

    <div class="panel-card table-card">
      <div class="filter-row">
        <el-input placeholder="搜索商品名称" clearable />
        <el-select placeholder="分类筛选">
          <el-option label="全部分类" value="all" />
          <el-option label="9大色系补装" value="tone" />
          <el-option label="豆针工具" value="tool" />
        </el-select>
        <el-select placeholder="状态筛选">
          <el-option label="全部" value="all" />
          <el-option label="上架中" value="on" />
          <el-option label="库存预警" value="warn" />
        </el-select>
        <el-button type="primary">查询</el-button>
      </div>

      <el-table :data="productTableData" style="width: 100%">
        <el-table-column prop="name" label="商品名称" min-width="220" />
        <el-table-column prop="category" label="分类" min-width="160" />
        <el-table-column prop="price" label="售价">
          <template #default="{ row }">¥ {{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" />
        <el-table-column prop="sales" label="销量" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '上架中' ? 'success' : 'warning'" effect="light">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="220">
          <template #default>
            <el-button link type="primary">编辑</el-button>
            <el-button link type="primary">上下架</el-button>
            <el-button link type="primary">调库存</el-button>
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
