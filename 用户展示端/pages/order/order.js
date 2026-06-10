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
  requestPayment,
  scheduleOrderRefresh,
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
      const status = activeTab === '全部' ? undefined : activeTab
      const orders = decorateOrders(await api.listOrders({ status }))
      const orderList = sortOrdersByHighlight(orders, highlightOrderNo)

      this.setData(createOrderListState(orderList))
    } catch (error) {
      showErrorToast(error.message, '订单加载失败')
    } finally {
      this.setData(createLoadingState(false))
    }
  },

  async handlePrimaryAction(event) {
    const { orderNo, status } = event.currentTarget.dataset

    try {
      if (status === '待支付') {
        const payInfo = await api.unifiedOrder({ orderNo })
        await requestPayment(payInfo)
        showToast('支付结果确认中')
      } else if (status === '待收货') {
        await api.updateOrderStatus({ orderNo, status: '已完成' })
        showToast('已确认收货', 'success')
      } else {
        redirectToHome()
        return
      }

      scheduleOrderRefresh(() => this.loadOrders())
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
