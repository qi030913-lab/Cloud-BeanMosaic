const { categories, goodsMap } = require('../../utils/mock')
const store = require('../../utils/store')

Page({
  data: {
    categories,
    activeCategoryId: categories[0].id,
    goodsList: goodsMap[categories[0].id],
    cartCount: 0,
    cartAmount: '0.00'
  },

  onShow() {
    this.syncCart()
  },

  selectCategory(event) {
    const { id } = event.currentTarget.dataset

    this.setData({
      activeCategoryId: id,
      goodsList: goodsMap[id] || []
    })
  },

  addToCart(event) {
    const { id } = event.currentTarget.dataset
    const product = this.data.goodsList.find(item => item.id === id)

    if (!product) {
      return
    }

    store.addCartProduct(product)
    this.syncCart()
    wx.showToast({
      title: '已加入购物车',
      icon: 'success'
    })
  },

  syncCart() {
    const summary = store.getCartSummary()
    this.setData({
      cartCount: summary.count,
      cartAmount: summary.amount.toFixed(2)
    })
  },

  goCart() {
    wx.navigateTo({
      url: '/pages/cart/cart'
    })
  },

  goOrder() {
    wx.redirectTo({
      url: '/pages/order/order'
    })
  },

  goMine() {
    wx.redirectTo({
      url: '/pages/mine/mine'
    })
  }
})
