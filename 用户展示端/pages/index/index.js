const api = require('../../utils/api')

function showLoginConfirm() {
  return new Promise(resolve => {
    wx.showModal({
      title: '请登录后再购买',
      content: '登录后即可加入购物车并继续下单。',
      confirmText: '微信登录',
      cancelText: '再逛逛',
      success: result => resolve(result.confirm),
      fail: () => resolve(false)
    })
  })
}

Page({
  data: {
    categories: [],
    activeCategoryId: '',
    goodsList: [],
    cartCount: 0,
    cartAmount: '0.00',
    loading: false,
    isLoggedIn: false,
    pendingCartProductId: ''
  },

  onLoad() {
    this.initPage()
  },

  onShow() {
    const isLoggedIn = getApp().isLoggedIn()
    const pendingCartProductId = this.data.pendingCartProductId

    this.setData({ isLoggedIn })

    if (isLoggedIn && pendingCartProductId) {
      this.setData({ pendingCartProductId: '' })
      this.addProductToCart(pendingCartProductId)
      return
    }

    if (!isLoggedIn && pendingCartProductId) {
      this.setData({ pendingCartProductId: '' })
    }

    this.syncCart()
  },

  async initPage() {
    this.setData({ loading: true })

    try {
      const categories = await api.listCategories()
      const activeCategoryId = categories.length ? categories[0].id : ''

      this.setData({
        categories,
        activeCategoryId
      })

      if (activeCategoryId) {
        await this.loadProducts(activeCategoryId)
      }

      await this.syncCart()
    } catch (error) {
      wx.showToast({
        title: error.message || '首页加载失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  async loadProducts(categoryId) {
    const goodsList = await api.listProducts({
      categoryId
    })

    this.setData({
      goodsList
    })
  },

  async selectCategory(event) {
    const { id } = event.currentTarget.dataset

    if (!id || id === this.data.activeCategoryId) {
      return
    }

    this.setData({
      activeCategoryId: id
    })

    wx.showLoading({
      title: '加载中'
    })

    try {
      await this.loadProducts(id)
    } catch (error) {
      wx.showToast({
        title: error.message || '商品加载失败',
        icon: 'none'
      })
    } finally {
      wx.hideLoading()
    }
  },

  async addToCart(event) {
    const { id } = event.currentTarget.dataset

    if (!id) {
      return
    }

    if (!getApp().isLoggedIn()) {
      const shouldLogin = await showLoginConfirm()

      if (!shouldLogin) {
        return
      }

      this.setData({ pendingCartProductId: id })
      await getApp().requireLogin()
      return
    }

    await this.addProductToCart(id)
  },

  async addProductToCart(id) {
    try {
      const cart = await api.addCart({
        productId: id,
        quantity: 1
      })

      this.applyCartSummary(cart.summary)
      wx.showToast({
        title: '已加入购物车',
        icon: 'success'
      })
    } catch (error) {
      wx.showToast({
        title: error.message || '加入购物车失败',
        icon: 'none'
      })
    }
  },

  async syncCart() {
    if (!getApp().isLoggedIn()) {
      this.applyCartSummary({
        count: 0,
        amount: '0.00'
      })
      return
    }

    try {
      const cart = await api.getCart()
      this.applyCartSummary(cart.summary)
    } catch (error) {
      this.applyCartSummary({
        count: 0,
        amount: '0.00'
      })
    }
  },

  applyCartSummary(summary) {
    this.setData({
      cartCount: summary ? Number(summary.count || 0) : 0,
      cartAmount: summary ? summary.amount || '0.00' : '0.00'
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
