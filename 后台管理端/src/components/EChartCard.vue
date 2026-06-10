<template>
  <div class="chart-card panel-card">
    <div class="chart-card__head">
      <div>
        <h3 class="chart-card__title">{{ title }}</h3>
        <p v-if="subtitle" class="chart-card__subtitle">{{ subtitle }}</p>
      </div>
      <slot name="extra" />
    </div>
    <div ref="chartRef" class="chart-card__body" :style="{ height }"></div>
  </div>
</template>

<script setup>
import { useEChart } from '../composables/useEChart'

const props = defineProps({
  title: {
    type: String,
    required: true
  },
  subtitle: {
    type: String,
    default: ''
  },
  option: {
    type: Object,
    required: true
  },
  height: {
    type: String,
    default: '320px'
  }
})

const { chartRef } = useEChart(() => props.option)
</script>

<style scoped>
.chart-card {
  padding: 20px 20px 12px;
}

.chart-card__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 10px;
}

.chart-card__title {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #172033;
}

.chart-card__subtitle {
  margin: 6px 0 0;
  font-size: 13px;
  color: #667085;
}
</style>
