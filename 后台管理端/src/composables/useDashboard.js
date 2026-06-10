import { useDashboardLoader } from './dashboard/useDashboardLoader'
import { useDashboardState } from './dashboard/useDashboardState'

export function useDashboard() {
  const state = useDashboardState()
  const loader = useDashboardLoader(state)

  return {
    loading: loader.loading,
    summaryCards: state.summaryCards,
    orderTrend: state.orderTrend,
    salesTrend: state.salesTrend,
    sourceDistribution: state.sourceDistribution,
    categoryRanking: state.categoryRanking,
    inventoryWarning: state.inventoryWarning,
    fulfillmentSteps: state.fulfillmentSteps,
    todoList: state.todoList,
    loadDashboard: loader.loadDashboard
  }
}
