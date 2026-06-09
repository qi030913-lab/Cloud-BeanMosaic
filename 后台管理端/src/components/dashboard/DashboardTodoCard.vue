<template>
  <div class="todo-card panel-card">
    <div class="todo-card__head">
      <h3>今日待处理事项</h3>
      <el-tag type="warning" effect="light">实时提醒</el-tag>
    </div>
    <div class="todo-list">
      <div v-for="item in items" :key="item.label" class="todo-item">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  items: {
    type: Array,
    required: true
  }
})
</script>

<style scoped>
.todo-card {
  padding: 20px;
}

.todo-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.todo-card__head h3 {
  margin: 0;
  font-size: 18px;
}

.todo-list {
  margin-top: 16px;
  display: grid;
  gap: 12px;
}

.todo-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  border-radius: 14px;
  background: #f8fafc;
  color: #475467;
}

.todo-item strong {
  font-size: 20px;
  color: #172033;
}
</style>
