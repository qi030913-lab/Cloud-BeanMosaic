import { axisStyle, normalizeList } from './chartShared.js'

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
