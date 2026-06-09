const trendAxisStyle = {
  axisLine: { show: false },
  axisTick: { show: false },
  axisLabel: { color: '#667085' },
  splitLine: { lineStyle: { color: '#edf2f7' } }
}

function normalizeList(value) {
  return Array.isArray(value) ? value : []
}

export const payStatusFilterOptions = [
  { label: '全部', value: '' },
  { label: '已支付', value: '已支付' },
  { label: '未支付', value: '未支付' }
]

export const orderStatusFilterOptions = [
  { label: '全部', value: '' },
  { label: '待支付', value: '待支付' },
  { label: '待发货', value: '待发货' },
  { label: '待收货', value: '待收货' },
  { label: '已完成', value: '已完成' },
  { label: '已关闭', value: '已关闭' }
]

export function createDefaultOrderTrend() {
  return {
    days: [],
    pendingPay: [],
    pendingShip: [],
    pendingReceive: [],
    completed: []
  }
}

export function createEmptyDeliverForm() {
  return {
    orderNo: '',
    logisticsCompany: '顺丰速运',
    logisticsNo: ''
  }
}

export function fillDeliverForm(form, row) {
  Object.assign(form, {
    orderNo: row?.orderNo ?? '',
    logisticsCompany: '顺丰速运',
    logisticsNo: ''
  })
}

export function createDeliverPayload(form) {
  return {
    orderNo: form.orderNo,
    logisticsCompany: form.logisticsCompany.trim(),
    logisticsNo: form.logisticsNo.trim()
  }
}

export function getOrderStatusTagType(status) {
  if (status === '已完成') {
    return 'success'
  }
  if (status === '待支付') {
    return 'warning'
  }
  if (status === '已关闭') {
    return 'info'
  }
  return 'primary'
}

export function getPayStatusTagType(status) {
  return status === '已支付' ? 'success' : 'warning'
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
