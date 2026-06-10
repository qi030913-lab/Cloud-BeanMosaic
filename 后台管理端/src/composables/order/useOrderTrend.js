import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchOrderTrend } from '../../api/admin'
import { createDefaultOrderTrend, createOrderTrendOption } from '../../lib/orderManagement'

export function useOrderTrend() {
  const trendData = ref(createDefaultOrderTrend())
  const statusTrendOption = computed(() => createOrderTrendOption(trendData.value))

  async function loadTrend() {
    try {
      trendData.value = await fetchOrderTrend()
    } catch (error) {
      ElMessage.error(error.message || '订单趋势加载失败')
    }
  }

  return {
    statusTrendOption,
    loadTrend
  }
}
