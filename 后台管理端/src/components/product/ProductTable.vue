<template>
  <div class="panel-card table-card">
    <el-table
      v-loading="loading"
      :data="tableData"
      style="width: 100%"
      @selection-change="rows => $emit('selection-change', rows)"
    >
      <el-table-column type="selection" width="48" />
      <el-table-column label="详情图" width="108" align="center">
        <template #default="{ row }">
          <div v-if="row.detailImageUrl" class="product-thumb">
            <img :src="row.detailImageUrl" :alt="row.name" class="product-thumb-image" />
          </div>
          <div v-else class="product-thumb product-thumb-empty">无图</div>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" min-width="220">
        <template #default="{ row }">
          <el-button link type="primary" class="product-name-link" @click="$emit('preview', row)">
            {{ row.name }}
          </el-button>
        </template>
      </el-table-column>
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
          <el-tag :type="getProductTableStatusTagType(row.status)" effect="light">
            {{ row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$emit('edit', row)">编辑</el-button>
          <el-button link type="primary" @click="$emit('toggle-status', row)">
            {{ getProductSaleActionText(row) }}
          </el-button>
          <el-button link type="primary" @click="$emit('open-stock', row)">调库存</el-button>
        </template>
      </el-table-column>
    </el-table>

    <TablePagination
      :page-num="pageNum"
      :page-size="pageSize"
      :total="total"
      @page-change="value => $emit('page-change', value)"
      @size-change="value => $emit('size-change', value)"
    />
  </div>
</template>

<script setup>
import TablePagination from '../TablePagination.vue'
import { getProductSaleActionText, getProductTableStatusTagType } from './productTableState'

defineProps({
  loading: {
    type: Boolean,
    required: true
  },
  tableData: {
    type: Array,
    required: true
  },
  pageNum: {
    type: Number,
    required: true
  },
  pageSize: {
    type: Number,
    required: true
  },
  total: {
    type: Number,
    required: true
  }
})

defineEmits(['selection-change', 'preview', 'edit', 'toggle-status', 'open-stock', 'page-change', 'size-change'])
</script>

<style scoped>
.table-card {
  padding: 8px 12px 14px;
}

.table-card :deep(.el-table th.el-table__cell) {
  padding: 10px 0;
}

.table-card :deep(.el-table td.el-table__cell) {
  padding: 12px 0;
}

.product-name-link {
  padding: 0;
  font-weight: 700;
}

.product-thumb {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f7fb;
  box-shadow: inset 0 0 0 1px rgba(15, 23, 42, 0.06);
}

.product-thumb-image {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-thumb-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #98a2b3;
  font-size: 12px;
  font-weight: 600;
}
</style>
