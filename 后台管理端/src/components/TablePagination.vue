<template>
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
</template>

<script setup>
defineProps({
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

defineEmits(['page-change', 'size-change'])
</script>

<style scoped>
.table-footer {
  margin-top: 18px;
  display: flex;
  justify-content: flex-end;
}
</style>
