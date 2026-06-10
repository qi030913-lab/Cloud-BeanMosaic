export const trendAxisStyle = {
  axisLine: { show: false },
  axisTick: { show: false },
  axisLabel: { color: '#667085' },
  splitLine: { lineStyle: { color: '#edf2f7' } }
}

export function normalizeList(value) {
  return Array.isArray(value) ? value : []
}
