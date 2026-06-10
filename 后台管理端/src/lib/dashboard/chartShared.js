export const axisStyle = {
  axisLine: { show: false },
  axisTick: { show: false },
  axisLabel: { color: '#667085' },
  splitLine: { lineStyle: { color: '#eef2f7' } }
}

export function normalizeList(value) {
  return Array.isArray(value) ? value : []
}
