<template>
  <div class="dashboard-page">
    <section class="summary-grid">
      <div v-for="card in summaryCards" :key="card.title" class="summary-card panel-card">
        <div class="summary-card__label">{{ card.title }}</div>
        <div class="summary-card__value">{{ card.value }}</div>
        <el-tag :type="card.type" effect="light" round>{{ card.change }}</el-tag>
      </div>
    </section>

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
      <div class="todo-card panel-card">
        <div class="todo-card__head">
          <h3>今日待处理事项</h3>
          <el-tag type="warning" effect="light">实时提醒</el-tag>
        </div>
        <div class="todo-list">
          <div class="todo-item">
            <span>待支付超时订单</span>
            <strong>14</strong>
          </div>
          <div class="todo-item">
            <span>待发货订单</span>
            <strong>46</strong>
          </div>
          <div class="todo-item">
            <span>库存低于 20 的商品</span>
            <strong>9</strong>
          </div>
          <div class="todo-item">
            <span>客服待跟进留言</span>
            <strong>6</strong>
          </div>
          <div class="todo-item">
            <span>今日新增用户</span>
            <strong>39</strong>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import EChartCard from '../components/EChartCard.vue'
import {
  categoryRanking,
  fulfillmentSteps,
  inventoryWarning,
  orderTrendData,
  paidOrderTrendData,
  salesTrendData,
  sourceDistribution,
  summaryCards,
  trendDays
} from '../mock/dashboard'

const axisStyle = {
  axisLine: { show: false },
  axisTick: { show: false },
  axisLabel: { color: '#667085' },
  splitLine: { lineStyle: { color: '#eef2f7' } }
}

const orderTrendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: {
    top: 0,
    textStyle: { color: '#667085' }
  },
  grid: { left: 30, right: 20, top: 50, bottom: 24, containLabel: true },
  xAxis: {
    type: 'category',
    data: trendDays,
    axisLine: axisStyle.axisLine,
    axisTick: axisStyle.axisTick,
    axisLabel: axisStyle.axisLabel
  },
  yAxis: {
    type: 'value',
    ...axisStyle
  },
  series: [
    {
      name: '订单量',
      type: 'bar',
      barWidth: 16,
      itemStyle: {
        borderRadius: [8, 8, 0, 0],
        color: '#93c5fd'
      },
      data: orderTrendData
    },
    {
      name: '支付成功',
      type: 'line',
      smooth: true,
      symbolSize: 8,
      lineStyle: { width: 3, color: '#2563eb' },
      itemStyle: { color: '#2563eb' },
      areaStyle: {
        color: 'rgba(37, 99, 235, 0.12)'
      },
      data: paidOrderTrendData
    }
  ]
}))

const salesTrendOption = computed(() => ({
  tooltip: { trigger: 'axis', valueFormatter: value => `¥ ${value}` },
  grid: { left: 30, right: 20, top: 24, bottom: 24, containLabel: true },
  xAxis: {
    type: 'category',
    data: trendDays,
    axisLine: axisStyle.axisLine,
    axisTick: axisStyle.axisTick,
    axisLabel: axisStyle.axisLabel
  },
  yAxis: {
    type: 'value',
    ...axisStyle
  },
  series: [
    {
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 7,
      itemStyle: { color: '#16a34a' },
      lineStyle: { width: 3, color: '#16a34a' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(34, 197, 94, 0.28)' },
            { offset: 1, color: 'rgba(34, 197, 94, 0.02)' }
          ]
        }
      },
      data: salesTrendData
    }
  ]
}))

const sourceOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: {
    bottom: 0,
    textStyle: { color: '#667085' }
  },
  series: [
    {
      type: 'pie',
      radius: ['45%', '72%'],
      center: ['50%', '45%'],
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 4 },
      label: { formatter: '{b}\n{d}%' },
      data: sourceDistribution
    }
  ]
}))

const categoryOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 10, right: 10, top: 16, bottom: 10, containLabel: true },
  xAxis: {
    type: 'value',
    ...axisStyle
  },
  yAxis: {
    type: 'category',
    data: categoryRanking.map(item => item.name),
    axisLine: axisStyle.axisLine,
    axisTick: axisStyle.axisTick,
    axisLabel: axisStyle.axisLabel
  },
  series: [
    {
      type: 'bar',
      barWidth: 16,
      itemStyle: {
        borderRadius: 999,
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 1,
          y2: 0,
          colorStops: [
            { offset: 0, color: '#3b82f6' },
            { offset: 1, color: '#60a5fa' }
          ]
        }
      },
      data: categoryRanking.map(item => item.value)
    }
  ]
}))

const inventoryOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 12, right: 12, top: 20, bottom: 40, containLabel: true },
  xAxis: {
    type: 'category',
    data: inventoryWarning.map(item => item.name),
    axisLine: axisStyle.axisLine,
    axisTick: axisStyle.axisTick,
    axisLabel: {
      color: '#667085',
      rotate: 18
    }
  },
  yAxis: {
    type: 'value',
    ...axisStyle
  },
  series: [
    {
      type: 'bar',
      barWidth: 20,
      itemStyle: {
        borderRadius: [8, 8, 0, 0],
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: '#f97316' },
            { offset: 1, color: '#fdba74' }
          ]
        }
      },
      data: inventoryWarning.map(item => item.value)
    }
  ]
}))

const funnelOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c}' },
  series: [
    {
      type: 'funnel',
      left: '10%',
      top: 20,
      bottom: 20,
      width: '80%',
      sort: 'descending',
      gap: 8,
      label: {
        show: true,
        position: 'inside',
        formatter: '{b}  {c}'
      },
      itemStyle: {
        borderColor: '#fff',
        borderWidth: 2
      },
      data: fulfillmentSteps
    }
  ]
}))
</script>

<style scoped>
.dashboard-page {
  display: grid;
  gap: 18px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.summary-card {
  padding: 20px;
}

.summary-card__label {
  color: var(--app-muted);
  font-size: 14px;
}

.summary-card__value {
  margin: 10px 0 16px;
  font-size: 32px;
  font-weight: 700;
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

.todo-card {
  padding: 20px;
}

.todo-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.todo-card__head h3 {
  margin: 0;
  font-size: 18px;
}

.todo-list {
  margin-top: 16px;
  display: grid;
  gap: 12px;
}

.todo-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  border-radius: 14px;
  background: #f8fafc;
  color: #475467;
}

.todo-item strong {
  font-size: 20px;
  color: #172033;
}

@media (max-width: 1400px) {
  .summary-grid,
  .chart-grid--triple {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .chart-grid--hero,
  .chart-grid--double {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 900px) {
  .summary-grid,
  .chart-grid--triple {
    grid-template-columns: 1fr;
  }
}
</style>
