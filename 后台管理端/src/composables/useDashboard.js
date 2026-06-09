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
} from '../api/admin'

function createDefaultOrderTrend() {
  return {
    days: [],
    orderTrendData: [],
    paidOrderTrendData: []
  }
}

function createDefaultSalesTrend() {
  return {
    days: [],
    salesTrendData: []
  }
}

export function useDashboard() {
  const loading = ref(false)
  const summaryCards = ref([])
  const orderTrend = ref(createDefaultOrderTrend())
  const salesTrend = ref(createDefaultSalesTrend())
  const sourceDistribution = ref([])
  const categoryRanking = ref([])
  const inventoryWarning = ref([])
  const fulfillmentSteps = ref([])
  const todoList = ref([])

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

      summaryCards.value = summary
      orderTrend.value = orderTrendData
      salesTrend.value = salesTrendData
      sourceDistribution.value = sourceData
      categoryRanking.value = categoryData
      inventoryWarning.value = inventoryData
      fulfillmentSteps.value = funnelData
      todoList.value = todoData
    } catch (error) {
      ElMessage.error(error.message || '看板数据加载失败')
    } finally {
      loading.value = false
    }
  }

  return {
    loading,
    summaryCards,
    orderTrend,
    salesTrend,
    sourceDistribution,
    categoryRanking,
    inventoryWarning,
    fulfillmentSteps,
    todoList,
    loadDashboard
  }
}
