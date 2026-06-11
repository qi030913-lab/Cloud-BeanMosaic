<template>
  <section class="summary-grid">
    <div v-for="card in cards" :key="card.title" class="summary-card panel-card">
      <div class="summary-card__head">
        <div class="summary-card__label">{{ card.title }}</div>
        <el-tag :type="card.type" effect="plain">{{ card.change }}</el-tag>
      </div>
      <div class="summary-card__value">{{ card.value }}</div>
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
  gap: 16px;
}

.summary-card {
  padding: 16px 18px;
}

.summary-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.summary-card__label {
  color: var(--app-muted);
  font-size: 13px;
}

.summary-card__value {
  margin: 12px 0 0;
  font-size: 30px;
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
