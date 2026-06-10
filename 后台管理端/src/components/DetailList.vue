<template>
  <div class="detail-grid">
    <div v-for="item in items" :key="item.label">
      <span>{{ item.label }}：</span>{{ item.value }}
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
.detail-grid {
  display: grid;
  gap: 12px;
  line-height: 1.7;
  color: #475467;
}

.detail-grid span {
  color: #172033;
  font-weight: 600;
}
</style>
