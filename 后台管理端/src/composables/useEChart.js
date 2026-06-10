import echarts from '../lib/echarts'
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'

export function useEChart(getOption) {
  const chartRef = ref(null)
  let chartInstance = null

  function renderChart() {
    if (!chartRef.value) {
      return
    }

    if (!chartInstance) {
      chartInstance = echarts.init(chartRef.value)
    }

    chartInstance.setOption(getOption(), true)
    chartInstance.resize()
  }

  function handleResize() {
    if (chartInstance) {
      chartInstance.resize()
    }
  }

  onMounted(async () => {
    await nextTick()
    renderChart()
    window.addEventListener('resize', handleResize)
  })

  watch(
    getOption,
    async () => {
      await nextTick()
      renderChart()
    },
    { deep: true }
  )

  onBeforeUnmount(() => {
    window.removeEventListener('resize', handleResize)
    if (chartInstance) {
      chartInstance.dispose()
      chartInstance = null
    }
  })

  return {
    chartRef
  }
}
