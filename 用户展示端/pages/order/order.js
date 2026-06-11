const api = require('../../utils/api')
const { authReasons } = require('../../utils/constants')
const {
  buildPageState,
  createActiveTabState,
  createGuestState,
  createHighlightState,
  createLoadingState,
  createLoginState,
  createOrderListState,
  decorateOrders,
  sortOrdersByHighlight
} = require('./order-state')
const {
  redirectToHome,
  redirectToMine,
  hideLoading,
  confirmOrderStatus,
  requestPayment,
  showLoading,
  showErrorToast,
  showToast
} = require('./order-actions')

Page({
  data: buildPageState(),

  onLoad(options) {
    this.setData(createHighlightState(options.orderNo))
  },

  onShow() {
    const isLoggedIn = getApp().isLoggedIn()
    this.setData(createLoginState(isLoggedIn))

    if (!isLoggedIn) {
      this.setData(createGuestState())
      return
    }

    this.loadOrders()
  },

  async goLogin() {
    await getApp().requireLogin({
      reason: authReasons.guest
    })
  },

  selectTab(event) {
    if (!this.data.isLoggedIn) {
      this.goLogin()
      return
    }

    this.setData(createActiveTabState(event.currentTarget.dataset.key))
    this.loadOrders()
  },

  async loadOrders() {
    const { activeTab, highlightOrderNo } = this.data
    this.setData(createLoadingState(true))

    try {
      const orders = await this.loadOrdersByStatus(activeTab)
      const orderList = sortOrdersByHighlight(orders, highlightOrderNo)

      this.setData(createOrderListState(orderList))
    } catch (error) {
      showErrorToast(error.message, '订单加载失败')
    } finally {
      this.setData(createLoadingState(false))
    }
  },

  async loadOrdersByStatus(status) {
    return decorateOrders(await api.listOrders({
      status: status === '全部' ? undefined : status
    }))
  },

  async refreshOrderList(status) {
    const { highlightOrderNo } = this.data
    const orderList = sortOrdersByHighlight(await this.loadOrdersByStatus(status), highlightOrderNo)
    this.setData({
      activeTab: status,
      ...createOrderListState(orderList)
    })
    return orderList
  },

  async confirmPaidOrder(orderNo) {
    showLoading('支付结果确认中')

    try {
      const confirmedOrder = await confirmOrderStatus(async () => {
        const orders = await this.loadOrdersByStatus('全部')
        return orders.find(item => item.orderNo === orderNo) || null
      })

      const nextTab = confirmedOrder ? confirmedOrder.status : '全部'
      await this.refreshOrderList(nextTab)

      if (confirmedOrder) {
        showToast('支付成功', 'success')
        return
      }

      showToast('支付已提交，请稍后刷新订单')
    } finally {
      hideLoading()
    }
  },

  async handlePrimaryAction(event) {
    const { orderNo, status } = event.currentTarget.dataset

    try {
      if (status === '待支付') {
        const payInfo = await api.unifiedOrder({ orderNo })
        await requestPayment(payInfo)
        await this.confirmPaidOrder(orderNo)
        return
      }

      if (status === '待收货') {
        await api.updateOrderStatus({ orderNo, status: '已完成' })
        showToast('已确认收货', 'success')
        this.loadOrders()
        return
      }

      redirectToHome()
    } catch (error) {
      const errMsg = error && error.errMsg ? error.errMsg : error.message
      if (typeof errMsg === 'string' && errMsg.includes('cancel')) {
        showToast('已取消支付')
        return
      }
      showErrorToast(errMsg)
    }
  },

  async handleSecondaryAction(event) {
    const { orderNo, status } = event.currentTarget.dataset

    try {
      if (status === '待支付') {
        await api.updateOrderStatus({ orderNo, status: '已关闭' })
        showToast('订单已关闭')
        this.loadOrders()
        return
      }

      showToast('物流信息同步中')
    } catch (error) {
      showErrorToast(error.message)
    }
  },

  goHome() {
    redirectToHome()
  },

  goMine() {
    redirectToMine()
  }
})
