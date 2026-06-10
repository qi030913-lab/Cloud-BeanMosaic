const tabs = [
  { key: '全部', label: '全部' },
  { key: '待支付', label: '待支付' },
  { key: '待发货', label: '待发货' },
  { key: '待收货', label: '待收货' },
  { key: '已完成', label: '已完成' }
]

function buildPageState(overrides = {}) {
  return {
    tabs,
    activeTab: '全部',
    orderList: [],
    highlightOrderNo: '',
    loading: false,
    isLoggedIn: false,
    ...overrides
  }
}

function createLoginState(isLoggedIn) {
  return {
    isLoggedIn
  }
}

function createGuestState() {
  return {
    orderList: [],
    loading: false
  }
}

function createHighlightState(highlightOrderNo) {
  return {
    highlightOrderNo: highlightOrderNo || ''
  }
}

function createActiveTabState(activeTab) {
  return {
    activeTab
  }
}

function createLoadingState(loading) {
  return {
    loading
  }
}

function createOrderListState(orderList) {
  return {
    orderList
  }
}

function decorateOrders(list) {
  return (list || []).map(order => {
    const decorated = { ...order }
    const items = order.items || []
    const isPendingPay = order.status === '待支付'
    const isPendingReceive = order.status === '待收货'
    const isClosed = order.status === '已关闭'

    decorated.summary = items.map(item => `${item.name} x${item.quantity}`).join('，')
    decorated.tagClass = isPendingPay ? 'order-tag-pending' : isClosed ? 'order-tag-closed' : 'order-tag-success'
    decorated.secondaryActionText = isPendingPay ? '关闭订单' : isClosed ? '查看详情' : '查看物流'

    if (isPendingPay) {
      decorated.primaryActionText = '去支付'
    } else if (isPendingReceive) {
      decorated.primaryActionText = '确认收货'
    } else {
      decorated.primaryActionText = '再次购买'
    }

    return decorated
  })
}

function sortOrdersByHighlight(orderList, highlightOrderNo) {
  if (!highlightOrderNo) {
    return orderList
  }

  return [...(orderList || [])].sort((a, b) => (
    a.orderNo === highlightOrderNo ? -1 : b.orderNo === highlightOrderNo ? 1 : 0
  ))
}

module.exports = {
  tabs,
  buildPageState,
  createLoginState,
  createGuestState,
  createHighlightState,
  createActiveTabState,
  createLoadingState,
  createOrderListState,
  decorateOrders,
  sortOrdersByHighlight
}
