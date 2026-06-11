const api = require('../../utils/api')
const { showErrorToast, showLoginConfirm, showToast } = require('../index/index-actions')

function buildDefaultProduct(productId) {
  return {
    id: productId || '',
    categoryId: '',
    categoryName: '',
    name: '',
    desc: '',
    detailImageUrl: '',
    detailContent: '',
    price: '0.00',
    stock: 0,
    sales: 0,
    tag: '',
    status: ''
  }
}

Page({
  data: {
    loading: false,
    productId: '',
    product: buildDefaultProduct()
  },

  onLoad(options) {
    const productId = options?.id || ''

    this.setData({
      productId,
      product: buildDefaultProduct(productId)
    })

    if (!productId) {
      showErrorToast('', '商品信息不完整')
      return
    }

    this.loadProductDetail(productId)
  },

  async loadProductDetail(productId) {
    this.setData({ loading: true })

    try {
      const product = await api.getProductDetail({ productId })
      this.setData({
        product: {
          ...buildDefaultProduct(productId),
          ...product,
          detailContent: product.detailContent || product.desc || '暂无商品详情'
        }
      })
    } catch (error) {
      showErrorToast(error.message, '商品详情加载失败')
    } finally {
      this.setData({ loading: false })
    }
  },

  async addToCart() {
    const productId = this.data.productId

    if (!productId) {
      return
    }

    if (!getApp().isLoggedIn()) {
      const shouldLogin = await showLoginConfirm()

      if (!shouldLogin) {
        return
      }

      const loggedIn = await getApp().requireLogin()

      if (!loggedIn) {
        return
      }
    }

    try {
      await api.addCart({
        productId,
        quantity: 1
      })
      showToast('已加入购物车', 'success')
    } catch (error) {
      showErrorToast(error.message, '加入购物车失败')
    }
  },

  handleShareGuide() {
    const product = this.data.product

    wx.showShareMenu({
      withShareTicket: true,
      menus: ['shareAppMessage', 'shareTimeline']
    })

    showToast(`可通过右上角分享 ${product.name || '当前商品'}`)
  },

  onShareAppMessage() {
    const product = this.data.product
    const path = `/pages/product-detail/product-detail?id=${this.data.productId}`

    if (!product?.name) {
      return {
        title: '手作拼豆商城',
        path
      }
    }

    return {
      title: `${product.name} - ￥${product.price}`,
      path
    }
  }
})
