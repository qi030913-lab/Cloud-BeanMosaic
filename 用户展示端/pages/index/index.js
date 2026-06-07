const api = require('../../utils/api')
const { authReasons } = require('../../utils/constants')

Page({
  data: {
    categories: [],
    activeCategoryId: '',
    goodsList: [],
    cartCount: 0,
    cartAmount: '0.00',
    loading: false,
    isLoggedIn: false
  },

  onLoad() {
    this.initPage()
  },

  onShow() {
    this.setData({
      isLoggedIn: getApp().isLoggedIn()
    })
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

    const loggedIn = await getApp().requireLogin({
      reason: authReasons.addCart,
      redirect: '/pages/index/index'
    })

    if (!loggedIn) {
      return
    }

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
