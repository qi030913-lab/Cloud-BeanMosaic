const axisStyle = {
  axisLine: { show: false },
  axisTick: { show: false },
  axisLabel: { color: '#667085' },
  splitLine: { lineStyle: { color: '#eef2f7' } }
}

function normalizeList(value) {
  return Array.isArray(value) ? value : []
}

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

export function createSourceOption(sourceDistribution = []) {
  return {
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
        data: normalizeList(sourceDistribution)
      }
    ]
  }
}

export function createCategoryOption(categoryRanking = []) {
  const data = normalizeList(categoryRanking)

  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 10, right: 10, top: 16, bottom: 10, containLabel: true },
    xAxis: {
      type: 'value',
      ...axisStyle
    },
    yAxis: {
      type: 'category',
      data: data.map(item => item.name),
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
        data: data.map(item => item.value)
      }
    ]
  }
}

export function createInventoryOption(inventoryWarning = []) {
  const data = normalizeList(inventoryWarning)

  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 12, right: 12, top: 20, bottom: 40, containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(item => item.name),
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
        data: data.map(item => item.value)
      }
    ]
  }
}

export function createFunnelOption(fulfillmentSteps = []) {
  return {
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
        data: normalizeList(fulfillmentSteps)
      }
    ]
  }
}
