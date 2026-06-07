const api = require('../../utils/api')
const { authReasons } = require('../../utils/constants')

function showSubmitLoading() {
  wx.showLoading({
    title: '提交中'
  })
}

function hideSubmitLoading() {
  wx.hideLoading()
}

Page({
  data: {
    cartItems: [],
    summaryCount: 0,
    summaryAmount: '0.00',
    address: null,
    loading: false,
    isLoggedIn: false
  },

  onShow() {
    const isLoggedIn = getApp().isLoggedIn()
    this.setData({ isLoggedIn })

    if (!isLoggedIn) {
      this.resetGuestState()
      return
    }

    this.loadPageData()
  },

  resetGuestState() {
    this.setData({
      cartItems: [],
      summaryCount: 0,
      summaryAmount: '0.00',
      address: null,
      loading: false
    })
  },

  async loadPageData() {
    this.setData({ loading: true })

    try {
      const [cart, address] = await Promise.all([
        api.getCart(),
        api.getDefaultAddress().catch(() => null)
      ])

      this.setData({
        cartItems: cart.items || [],
        summaryCount: Number((cart.summary && cart.summary.count) || 0),
        summaryAmount: (cart.summary && cart.summary.amount) || '0.00',
        address
      })
    } catch (error) {
      wx.showToast({
        title: error.message || '购物车加载失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  async ensureActionLogin(reason, redirect = '') {
    const loggedIn = await getApp().requireLogin({ reason, redirect })
    if (!loggedIn) {
      return false
    }

    this.setData({ isLoggedIn: true })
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
    if (!id || Number.isNaN(quantity)) {
      return
    }

    const safeQuantity = Math.max(Number(quantity), 0)

    try {
      const cart = await api.updateCart({
        productId: id,
        quantity: safeQuantity
      })

      this.setData({
        cartItems: cart.items || [],
        summaryCount: Number((cart.summary && cart.summary.count) || 0),
        summaryAmount: (cart.summary && cart.summary.amount) || '0.00'
      })
    } catch (error) {
      wx.showToast({
        title: error.message || '更新购物车失败',
        icon: 'none'
      })
    }
  },

  async goAddress() {
    const loggedIn = await this.ensureActionLogin(authReasons.address, '/pages/address/address')
    if (!loggedIn) {
      return
    }

    wx.navigateTo({
      url: '/pages/address/address'
    })
  },

  async goLogin() {
    await getApp().requireLogin({
      reason: authReasons.cart,
      redirect: '/pages/cart/cart'
    })
  },

  async submitOrder() {
    if (!this.data.isLoggedIn) {
      await this.goLogin()
      return
    }

    if (!this.data.cartItems.length) {
      wx.showToast({
        title: '购物车为空',
        icon: 'none'
      })
      return
    }

    if (!this.data.address) {
      wx.showToast({
        title: '请先填写收货地址',
        icon: 'none'
      })
      return
    }

    showSubmitLoading()

    try {
      const order = await api.createOrder({
        items: this.data.cartItems.map(item => ({
          productId: item.id,
          quantity: item.quantity
        })),
        address: {
          receiverName: this.data.address.receiverName,
          receiverPhone: this.data.address.receiverPhone,
          province: this.data.address.province,
          city: this.data.address.city,
          district: this.data.address.district,
          detailAddress: this.data.address.detailAddress
        },
        remark: ''
      })

      hideSubmitLoading()

      wx.showToast({
        title: '订单已创建',
        icon: 'success'
      })

      setTimeout(() => {
        wx.redirectTo({
          url: `/pages/order/order?orderNo=${order.orderNo || order.id}`
        })
      }, 500)
    } catch (error) {
      hideSubmitLoading()
      wx.showToast({
        title: error.message || '创建订单失败',
        icon: 'none'
      })
    }
  }
})
