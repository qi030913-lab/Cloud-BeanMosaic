import { axisStyle, normalizeList } from './chartShared.js'

export function createOrderTrendOption(orderTrend = {}) {
  return {
    tooltip: { trigger: 'axis' },
    legend: {
      top: 0,
      textStyle: { color: '#667085' }
    },
    grid: { left: 30, right: 20, top: 50, bottom: 24, containLabel: true },
    xAxis: {
      type: 'category',
      data: normalizeList(orderTrend.days),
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
        data: normalizeList(orderTrend.orderTrendData)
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
        data: normalizeList(orderTrend.paidOrderTrendData)
      }
    ]
  }
}

export function createSalesTrendOption(salesTrend = {}) {
  return {
    tooltip: {
      trigger: 'axis',
      valueFormatter: value => `¥ ${value}`
    },
    grid: { left: 30, right: 20, top: 24, bottom: 24, containLabel: true },
    xAxis: {
      type: 'category',
      data: normalizeList(salesTrend.days),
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
        data: normalizeList(salesTrend.salesTrendData)
      }
    ]
  }
}
