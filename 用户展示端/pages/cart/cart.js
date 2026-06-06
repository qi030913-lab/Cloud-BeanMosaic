const store = require('../../utils/store')

Page({
  data: {
    cartItems: [],
    summaryCount: 0,
    summaryAmount: '0.00',
    address: null
  },

  onShow() {
    this.loadPageData()
  },

  loadPageData() {
    const cartItems = store.getCartItems()
    const summary = store.getCartSummary()
    const address = store.getDefaultAddress()

    this.setData({
      cartItems,
      summaryCount: summary.count,
      summaryAmount: summary.amount.toFixed(2),
      address
    })
  },

  increaseItem(event) {
    const { id, quantity } = event.currentTarget.dataset
    store.updateCartQuantity(id, Number(quantity) + 1)
    this.loadPageData()
  },

  decreaseItem(event) {
    const { id, quantity } = event.currentTarget.dataset
    store.updateCartQuantity(id, Number(quantity) - 1)
    this.loadPageData()
  },

  goAddress() {
    wx.navigateTo({
      url: '/pages/address/address'
    })
  },

  submitOrder() {
    const order = store.createOrderFromCart(this.data.address)

    if (!order) {
      wx.showToast({
        title: '购物车为空',
        icon: 'none'
      })
      return
    }

    wx.showToast({
      title: '订单已创建',
      icon: 'success'
    })

    setTimeout(() => {
      wx.redirectTo({
        url: '/pages/order/order'
      })
    }, 600)
  }
})
