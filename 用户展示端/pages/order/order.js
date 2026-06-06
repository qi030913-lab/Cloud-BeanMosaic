const store = require('../../utils/store')

const tabs = [
  { key: '全部', label: '全部' },
  { key: '待支付', label: '待支付' },
  { key: '待发货', label: '待发货' },
  { key: '待收货', label: '待收货' },
  { key: '已完成', label: '已完成' }
]

function decorateOrders(list) {
  return list.map(order => ({
    ...order,
    summary: order.items.map(item => `${item.name} x${item.quantity}`).join('，'),
    tagClass: order.status === '待支付' ? 'order-tag-pending' : 'order-tag-success'
  }))
}

Page({
  data: {
    tabs,
    activeTab: '全部',
    orderList: []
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

  loadOrders() {
    const orders = decorateOrders(store.getOrders())
    const { activeTab } = this.data
    const orderList = activeTab === '全部'
      ? orders
      : orders.filter(order => order.status === activeTab)

    this.setData({
      orderList
    })
  },

  handlePrimaryAction(event) {
    const { id, status } = event.currentTarget.dataset

    if (status === '待支付') {
      store.updateOrderStatus(id, '待发货')
      wx.showToast({ title: '模拟支付成功', icon: 'success' })
    } else if (status === '待收货') {
      store.updateOrderStatus(id, '已完成')
      wx.showToast({ title: '已确认收货', icon: 'success' })
    } else {
      wx.redirectTo({
        url: '/pages/index/index'
      })
      return
    }

    this.loadOrders()
  },

  handleSecondaryAction(event) {
    const { id, status } = event.currentTarget.dataset

    if (status === '待支付') {
      store.updateOrderStatus(id, '已完成')
      wx.showToast({ title: '订单已关闭', icon: 'none' })
      this.loadOrders()
      return
    }

    wx.showToast({
      title: '物流信息同步中',
      icon: 'none'
    })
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
