import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  fetchCategoryRanking,
  fetchDashboardOrderTrend,
  fetchDashboardSalesTrend,
  fetchDashboardSummary,
  fetchFulfillmentFunnel,
  fetchInventoryWarning,
  fetchSourceDistribution,
  fetchTodoList
} from '../../api/admin'

export function useDashboardLoader(state) {
  const loading = ref(false)

  async function loadDashboard() {
    loading.value = true

    try {
      const [
        summary,
        orderTrendData,
        salesTrendData,
        sourceData,
        categoryData,
        inventoryData,
        funnelData,
        todoData
      ] = await Promise.all([
        fetchDashboardSummary(),
        fetchDashboardOrderTrend(),
        fetchDashboardSalesTrend(),
        fetchSourceDistribution(),
        fetchCategoryRanking(),
        fetchInventoryWarning(),
        fetchFulfillmentFunnel(),
        fetchTodoList()
      ])

      state.summaryCards.value = summary
      state.orderTrend.value = orderTrendData
      state.salesTrend.value = salesTrendData
      state.sourceDistribution.value = sourceData
      state.categoryRanking.value = categoryData
      state.inventoryWarning.value = inventoryData
      state.fulfillmentSteps.value = funnelData
      state.todoList.value = todoData
    } catch (error) {
      ElMessage.error(error.message || '看板数据加载失败')
    } finally {
      loading.value = false
    }
  }

  return {
    loading,
    loadDashboard
  }
}
