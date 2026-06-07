const api = require('../../utils/api')
const { authReasons } = require('../../utils/constants')

const tabs = [
  { key: '全部', label: '全部' },
  { key: '待支付', label: '待支付' },
  { key: '待发货', label: '待发货' },
  { key: '待收货', label: '待收货' },
  { key: '已完成', label: '已完成' }
]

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

function requestPayment(payInfo) {
  return new Promise((resolve, reject) => {
    wx.requestPayment({
      timeStamp: payInfo.timeStamp,
      nonceStr: payInfo.nonceStr,
      package: payInfo.packageValue,
      signType: payInfo.signType,
      paySign: payInfo.paySign,
      success: resolve,
      fail: reject
    })
  })
}

Page({
  data: {
    tabs,
    activeTab: '全部',
    orderList: [],
    highlightOrderNo: '',
    loading: false,
    isLoggedIn: false
  },

  onLoad(options) {
    this.setData({
      highlightOrderNo: options.orderNo || ''
    })
  },

  onShow() {
    const isLoggedIn = getApp().isLoggedIn()
    this.setData({ isLoggedIn })

    if (!isLoggedIn) {
      this.setData({
        orderList: [],
        loading: false
      })
      return
    }

    this.loadOrders()
  },

  async goLogin() {
    await getApp().requireLogin({
      reason: authReasons.order,
      redirect: '/pages/order/order'
    })
  },

  selectTab(event) {
    if (!this.data.isLoggedIn) {
      this.goLogin()
      return
    }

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

      this.setData({ orderList })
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
        const payInfo = await api.unifiedOrder({ orderId: id })
        await requestPayment(payInfo)
        wx.showToast({ title: '支付结果确认中', icon: 'none' })
      } else if (status === '待收货') {
        await api.updateOrderStatus({ orderId: id, status: '已完成' })
        wx.showToast({ title: '已确认收货', icon: 'success' })
      } else {
        wx.redirectTo({ url: '/pages/index/index' })
        return
      }

      setTimeout(() => {
        this.loadOrders()
      }, 1200)
    } catch (error) {
      const errMsg = error && error.errMsg ? error.errMsg : error.message
      if (typeof errMsg === 'string' && errMsg.includes('cancel')) {
        wx.showToast({ title: '已取消支付', icon: 'none' })
        return
      }
      wx.showToast({
        title: errMsg || '操作失败',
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
