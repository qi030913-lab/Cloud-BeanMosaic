import { computed, onMounted } from 'vue'
import { useDashboard } from '../useDashboard'
import {
  createCategoryOption,
  createFunnelOption,
  createInventoryOption,
  createOrderTrendOption,
  createSalesTrendOption,
  createSourceOption
} from '../../lib/dashboardChartOptions'

export function useDashboardViewState() {
  const dashboard = useDashboard()

  const orderTrendOption = computed(() => createOrderTrendOption(dashboard.orderTrend.value))
  const salesTrendOption = computed(() => createSalesTrendOption(dashboard.salesTrend.value))
  const sourceOption = computed(() => createSourceOption(dashboard.sourceDistribution.value))
  const categoryOption = computed(() => createCategoryOption(dashboard.categoryRanking.value))
  const inventoryOption = computed(() => createInventoryOption(dashboard.inventoryWarning.value))
  const funnelOption = computed(() => createFunnelOption(dashboard.fulfillmentSteps.value))

  onMounted(dashboard.loadDashboard)

  return {
    loading: dashboard.loading,
    summaryCards: dashboard.summaryCards,
    todoList: dashboard.todoList,
    orderTrendOption,
    salesTrendOption,
    sourceOption,
    categoryOption,
    inventoryOption,
    funnelOption
  }
}
