<template>
  <section class="summary-grid">
    <div v-for="card in cards" :key="card.title" class="summary-card panel-card">
      <div class="summary-card__label">{{ card.title }}</div>
      <div class="summary-card__value">{{ card.value }}</div>
      <el-tag :type="card.type" effect="light" round>{{ card.change }}</el-tag>
    </div>
  </section>
</template>

<script setup>
defineProps({
  cards: {
    type: Array,
    required: true
  }
})
</script>

<style scoped>
.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.summary-card {
  padding: 20px;
}

.summary-card__label {
  color: var(--app-muted);
  font-size: 14px;
}

.summary-card__value {
  margin: 10px 0 16px;
  font-size: 32px;
  font-weight: 700;
}

@media (max-width: 1400px) {
  .summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .summary-grid {
    grid-template-columns: 1fr;
  }
}
</style>
