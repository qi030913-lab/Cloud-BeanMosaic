import { ref } from 'vue'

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

export function useDashboardState() {
  const summaryCards = ref([])
  const orderTrend = ref(createDefaultOrderTrend())
  const salesTrend = ref(createDefaultSalesTrend())
  const sourceDistribution = ref([])
  const categoryRanking = ref([])
  const inventoryWarning = ref([])
  const fulfillmentSteps = ref([])
  const todoList = ref([])

  return {
    summaryCards,
    orderTrend,
    salesTrend,
    sourceDistribution,
    categoryRanking,
    inventoryWarning,
    fulfillmentSteps,
    todoList
  }
}
