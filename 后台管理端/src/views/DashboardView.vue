<template>
  <div v-loading="loading" class="dashboard-page">
    <DashboardSummaryGrid :cards="summaryCards" />

    <section class="chart-grid chart-grid--hero">
      <EChartCard
        title="近14日订单趋势"
        subtitle="订单量和支付成功订单同步观察"
        :option="orderTrendOption"
        height="360px"
      />
      <EChartCard
        title="近14日成交金额"
        subtitle="按日观察经营波峰和活动贡献"
        :option="salesTrendOption"
        height="360px"
      />
    </section>

    <section class="chart-grid chart-grid--triple">
      <EChartCard
        title="订单来源分布"
        subtitle="看清首页、搜索和复购贡献"
        :option="sourceOption"
        height="320px"
      />
      <EChartCard
        title="分类销量排行"
        subtitle="定位高销量和高复购品类"
        :option="categoryOption"
        height="320px"
      />
      <EChartCard
        title="库存预警 Top 5"
        subtitle="越靠前越需要优先补货"
        :option="inventoryOption"
        height="320px"
      />
    </section>

    <section class="chart-grid chart-grid--double">
      <EChartCard
        title="履约转化漏斗"
        subtitle="从下单到签收的流程转化"
        :option="funnelOption"
        height="340px"
      />
      <DashboardTodoCard :items="todoList" />
    </section>
  </div>
</template>

<script setup>
import DashboardSummaryGrid from '../components/dashboard/DashboardSummaryGrid.vue'
import DashboardTodoCard from '../components/dashboard/DashboardTodoCard.vue'
import EChartCard from '../components/EChartCard.vue'
import { useDashboardViewState } from '../composables/dashboard/useDashboardViewState'

const dashboardView = useDashboardViewState()
const loading = dashboardView.loading
const summaryCards = dashboardView.summaryCards
const todoList = dashboardView.todoList
const orderTrendOption = dashboardView.orderTrendOption
const salesTrendOption = dashboardView.salesTrendOption
const sourceOption = dashboardView.sourceOption
const categoryOption = dashboardView.categoryOption
const inventoryOption = dashboardView.inventoryOption
const funnelOption = dashboardView.funnelOption
</script>

<style scoped>
.dashboard-page {
  display: grid;
  gap: 18px;
}

.chart-grid {
  display: grid;
  gap: 18px;
}

.chart-grid--hero {
  grid-template-columns: 1.2fr 1fr;
}

.chart-grid--triple {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.chart-grid--double {
  grid-template-columns: 1fr 1fr;
}

@media (max-width: 1400px) {
  .chart-grid--triple {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .chart-grid--hero,
  .chart-grid--double {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 900px) {
  .chart-grid--triple {
    grid-template-columns: 1fr;
  }
}
</style>
