const api = require('../../utils/api')

const tabs = [
  { key: '全部', label: '全部' },
  { key: '待支付', label: '待支付' },
  { key: '待发货', label: '待发货' },
  { key: '待收货', label: '待收货' },
  { key: '已完成', label: '已完成' }
]

function decorateOrders(list) {
  return (list || []).map(order => {
    const decorated = {}
    const items = order.items || []

    Object.keys(order).forEach(key => {
      decorated[key] = order[key]
    })

    decorated.summary = items.map(item => `${item.name} x${item.quantity}`).join('，')
    decorated.tagClass = order.status === '待支付' ? 'order-tag-pending' : 'order-tag-success'
    decorated.secondaryActionText = order.status === '待支付' ? '关闭订单' : '查看物流'

    if (order.status === '待支付') {
      decorated.primaryActionText = '去支付'
    } else if (order.status === '待收货') {
      decorated.primaryActionText = '确认收货'
    } else {
      decorated.primaryActionText = '再次购买'
    }

    return decorated
  })
}

Page({
  data: {
    tabs,
    activeTab: '全部',
    orderList: [],
    highlightOrderNo: '',
    loading: false
  },

  onLoad(options) {
    this.setData({
      highlightOrderNo: options.orderNo || ''
    })
  },

  onShow() {
    this.loadOrders()
  },

  selectTab(event) {
    this.setData({
      activeTab: event.currentTarget.dataset.key
    })
    this.loadOrders()
  },

  async loadOrders() {
    const { activeTab, highlightOrderNo } = this.data

    this.setData({ loading: true })

    try {
      const status = activeTab === '全部' ? undefined : activeTab
      const orders = decorateOrders(await api.listOrders({ status }))
      const orderList = highlightOrderNo
        ? orders.sort((a, b) => (a.orderNo === highlightOrderNo ? -1 : b.orderNo === highlightOrderNo ? 1 : 0))
        : orders

      this.setData({
        orderList
      })
    } catch (error) {
      wx.showToast({
        title: error.message || '订单加载失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  async handlePrimaryAction(event) {
    const { id, status } = event.currentTarget.dataset

    try {
      if (status === '待支付') {
        await api.unifiedOrder({ orderId: id })
        await api.mockPaySuccess({ orderId: id })
        wx.showToast({ title: '模拟支付成功', icon: 'success' })
      } else if (status === '待收货') {
        await api.updateOrderStatus({ orderId: id, status: '已完成' })
        wx.showToast({ title: '已确认收货', icon: 'success' })
      } else {
        wx.redirectTo({
          url: '/pages/index/index'
        })
        return
      }

      this.loadOrders()
    } catch (error) {
      wx.showToast({
        title: error.message || '操作失败',
        icon: 'none'
      })
    }
  },

  async handleSecondaryAction(event) {
    const { id, status } = event.currentTarget.dataset

    try {
      if (status === '待支付') {
        await api.updateOrderStatus({ orderId: id, status: '已关闭' })
        wx.showToast({ title: '订单已关闭', icon: 'none' })
        this.loadOrders()
        return
      }

      wx.showToast({
        title: '物流信息同步中',
        icon: 'none'
      })
    } catch (error) {
      wx.showToast({
        title: error.message || '操作失败',
        icon: 'none'
      })
    }
  },

  goHome() {
    wx.redirectTo({
      url: '/pages/index/index'
    })
  },

  goMine() {
    wx.redirectTo({
      url: '/pages/mine/mine'
    })
  }
})
