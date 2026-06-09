<template>
  <div class="panel-card table-card">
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
          <el-button link type="primary" @click="$emit('open-stock', row)">调整库存</el-button>
          <el-button link type="primary" @click="$emit('quick-restock', row)">补到 100</el-button>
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
  },
  statusText: {
    type: Function,
    required: true
  },
  statusTagType: {
    type: Function,
    required: true
  }
})

defineEmits(['open-stock', 'quick-restock', 'page-change', 'size-change'])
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
