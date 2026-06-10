import { normalizeList, trendAxisStyle } from './shared.js'

export function createDefaultOrderTrend() {
  return {
    days: [],
    pendingPay: [],
    pendingShip: [],
    pendingReceive: [],
    completed: []
  }
}

export function createOrderTrendOption(trendData = {}) {
  return {
    tooltip: { trigger: 'axis' },
    legend: {
      top: 0,
      textStyle: { color: '#667085' }
    },
    grid: { left: 24, right: 20, top: 46, bottom: 18, containLabel: true },
    xAxis: {
      type: 'category',
      data: normalizeList(trendData.days),
      axisLine: trendAxisStyle.axisLine,
      axisTick: trendAxisStyle.axisTick,
      axisLabel: trendAxisStyle.axisLabel
    },
    yAxis: {
      type: 'value',
      ...trendAxisStyle
    },
    series: [
      {
        name: '待支付',
        type: 'line',
        smooth: true,
        data: normalizeList(trendData.pendingPay)
      },
      {
        name: '待发货',
        type: 'line',
        smooth: true,
        data: normalizeList(trendData.pendingShip)
      },
      {
        name: '待收货',
        type: 'line',
        smooth: true,
        data: normalizeList(trendData.pendingReceive)
      },
      {
        name: '已完成',
        type: 'line',
        smooth: true,
        data: normalizeList(trendData.completed)
      }
    ]
  }
}
