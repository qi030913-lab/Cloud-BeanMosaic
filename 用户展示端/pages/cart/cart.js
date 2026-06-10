const api = require('../../utils/api')
const { authReasons } = require('../../utils/constants')
const {
  buildCartState,
  buildCartSummaryState,
  buildCreateOrderPayload,
  buildPageState,
  createGuestState,
  createLoadingState,
  createLoginState,
  normalizeQuantity,
  shouldSkipQuantityChange
} = require('./cart-state')
const {
  hideSubmitLoading,
  navigateToAddress,
  scheduleOrderRedirect,
  showErrorToast,
  showSubmitLoading,
  showToast
} = require('./cart-actions')

Page({
  data: buildPageState(),

  onShow() {
    const isLoggedIn = getApp().isLoggedIn()
    this.setData(createLoginState(isLoggedIn))

    if (!isLoggedIn) {
      this.resetGuestState()
      return
    }

    this.loadPageData()
  },

  resetGuestState() {
    this.setData(createGuestState())
  },

  async loadPageData() {
    this.setData(createLoadingState(true))

    try {
      const [cart, address] = await Promise.all([
        api.getCart(),
        api.getDefaultAddress().catch(() => null)
      ])

      this.setData(buildCartState(cart, address))
    } catch (error) {
      showErrorToast(error.message, '购物车加载失败')
    } finally {
      this.setData(createLoadingState(false))
    }
  },

  async ensureActionLogin(reason, redirect = '') {
    const loggedIn = await getApp().requireLogin({ reason, redirect })
    if (!loggedIn) {
      return false
    }

    this.setData(createLoginState(true))
    return true
  },

  async increaseItem(event) {
    const { id, quantity } = event.currentTarget.dataset
    await this.changeItemQuantity(id, Number(quantity) + 1)
  },

  async decreaseItem(event) {
    const { id, quantity } = event.currentTarget.dataset
    await this.changeItemQuantity(id, Number(quantity) - 1)
  },

  async changeItemQuantity(id, quantity) {
    if (shouldSkipQuantityChange(id, quantity)) {
      return
    }

    const safeQuantity = normalizeQuantity(quantity)

    try {
      const cart = await api.updateCart({
        productId: id,
        quantity: safeQuantity
      })

      this.setData(buildCartSummaryState(cart))
    } catch (error) {
      showErrorToast(error.message, '更新购物车失败')
    }
  },

  async goAddress() {
    const loggedIn = await this.ensureActionLogin(authReasons.address, '/pages/address/address')
    if (!loggedIn) {
      return
    }

    navigateToAddress()
  },

  async goLogin() {
    await getApp().requireLogin({
      reason: authReasons.cart
    })
  },

  async submitOrder() {
    if (!this.data.isLoggedIn) {
      await this.goLogin()
      return
    }

    if (!this.data.cartItems.length) {
      showToast('购物车为空')
      return
    }

    if (!this.data.address) {
      showToast('请先填写收货地址')
      return
    }

    showSubmitLoading()

    try {
      const order = await api.createOrder(buildCreateOrderPayload(this.data.cartItems, this.data.address))

      hideSubmitLoading()

      showToast('订单已创建', 'success')
      scheduleOrderRedirect(order.orderNo || order.id)
    } catch (error) {
      hideSubmitLoading()
      showErrorToast(error.message, '创建订单失败')
    }
  }
})
