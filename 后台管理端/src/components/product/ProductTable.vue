<template>
  <div class="panel-card table-card">
    <el-table
      v-loading="loading"
      :data="tableData"
      style="width: 100%"
      @selection-change="rows => $emit('selection-change', rows)"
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
          <el-button link type="primary" @click="$emit('edit', row)">编辑</el-button>
          <el-button link type="primary" @click="$emit('toggle-status', row)">
            {{ row.onSale ? '下架' : '上架' }}
          </el-button>
          <el-button link type="primary" @click="$emit('open-stock', row)">调库存</el-button>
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
        @current-change="value => $emit('page-change', value)"
        @size-change="value => $emit('size-change', value)"
      />
    </div>
  </div>
</template>

<script setup>
import { getProductStatusTagType } from '../../lib/productManagement'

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

defineEmits(['selection-change', 'edit', 'toggle-status', 'open-stock', 'page-change', 'size-change'])

const statusTagType = getProductStatusTagType
</script>

<style scoped>
.table-card {
  padding: 20px;
}

.table-footer {
  margin-top: 18px;
  display: flex;
  justify-content: flex-end;
}
</style>
