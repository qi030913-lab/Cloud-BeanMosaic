<template>
  <div class="summary-grid">
    <div v-for="card in cards" :key="card.label" class="panel-card summary-card">
      <div class="summary-card__label">{{ card.label }}</div>
      <div class="summary-card__value">{{ card.value }}</div>
    </div>
  </div>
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
  margin-top: 10px;
  font-size: 30px;
  font-weight: 700;
}

@media (max-width: 1100px) {
  .summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .summary-grid {
    grid-template-columns: 1fr;
  }
}
</style>
