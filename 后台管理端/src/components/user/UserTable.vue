<template>
  <div class="panel-card table-card">
    <el-table v-loading="loading" :data="tableData" style="width: 100%">
      <el-table-column prop="nickname" label="用户昵称" min-width="180" />
      <el-table-column prop="phone" label="手机号" min-width="150" />
      <el-table-column prop="city" label="城市" min-width="120" />
      <el-table-column prop="orderCount" label="订单数" width="100" />
      <el-table-column prop="level" label="用户标签" min-width="140">
        <template #default="{ row }">
          <el-tag effect="light" :type="row.level === '核心客户' ? 'success' : 'primary'">
            {{ row.level }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$emit('show-detail', row)">查看资料</el-button>
          <el-button link type="primary" @click="$emit('view-orders', row)">查看订单</el-button>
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
  }
})

defineEmits(['show-detail', 'view-orders', 'page-change', 'size-change'])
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
