import { axisStyle, normalizeList } from './chartShared.js'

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
