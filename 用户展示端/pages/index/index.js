const api = require('../../utils/api')
const {
  buildCategoryState,
  buildPageState,
  createActiveCategoryState,
  createCartSummaryState,
  createEmptyCartSummary,
  createGoodsListState,
  createLoadingState,
  createLoginState,
  createPendingCartState,
  createProductDetailState,
  createProductDetailViewModel,
  resolveInitialCategoryId
} = require('./index-state')
const {
  hideLoading,
  navigateToCart,
  redirectToMine,
  redirectToOrder,
  showErrorToast,
  showLoading,
  showLoginConfirm,
  showToast
} = require('./index-actions')

Page({
  data: buildPageState(),

  onLoad() {
    this.initPage()
  },

  onShow() {
    const isLoggedIn = getApp().isLoggedIn()
    const pendingCartProductId = this.data.pendingCartProductId

    this.setData(createLoginState(isLoggedIn))

    if (isLoggedIn && pendingCartProductId) {
      this.setData(createPendingCartState(''))
      this.addProductToCart(pendingCartProductId)
      return
    }

    if (!isLoggedIn && pendingCartProductId) {
      this.setData(createPendingCartState(''))
    }

    this.syncCart()
  },

  async initPage() {
    this.setData(createLoadingState(true))

    try {
      const categories = await api.listCategories()
      const activeCategoryId = resolveInitialCategoryId(categories)

      this.setData(buildCategoryState(categories))

      if (activeCategoryId) {
        await this.loadProducts(activeCategoryId)
      }

      await this.syncCart()
    } catch (error) {
      showErrorToast(error.message, '首页加载失败')
    } finally {
      this.setData(createLoadingState(false))
    }
  },

  async loadProducts(categoryId) {
    const goodsList = await api.listProducts({
      categoryId
    })

    this.setData(createGoodsListState(goodsList))
  },

  async selectCategory(event) {
    const { id } = event.currentTarget.dataset

    if (!id || id === this.data.activeCategoryId) {
      return
    }

    this.setData(createActiveCategoryState(id))

    showLoading()

    try {
      await this.loadProducts(id)
    } catch (error) {
      showErrorToast(error.message, '商品加载失败')
    } finally {
      hideLoading()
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

      this.setData(createPendingCartState(id))
      await getApp().requireLogin()
      return
    }

    await this.addProductToCart(id)
  },

  openProductDetail(event) {
    const { id } = event.currentTarget.dataset
    const product = this.data.goodsList.find(item => item.id === id)

    if (!product) {
      return
    }

    this.setData(createProductDetailState(createProductDetailViewModel(product)))
  },

  closeProductDetail() {
    if (!this.data.showProductDetail) {
      return
    }

    this.setData(createProductDetailState(null))
  },

  stopDetailClose() {},

  handleShareProduct() {
    const product = this.data.selectedProduct

    if (!product) {
      return
    }

    wx.showShareMenu({
      withShareTicket: true,
      menus: ['shareAppMessage', 'shareTimeline']
    })

    showToast(`可通过右上角分享 ${product.name}`)
  },

  onShareAppMessage() {
    const product = this.data.selectedProduct

    if (!product) {
      return {
        title: '手作拼豆商城',
        path: '/pages/index/index'
      }
    }

    return {
      title: `${product.name} - ￥${product.price}`,
      path: '/pages/index/index'
    }
  },

  async addProductToCart(id) {
    try {
      const cart = await api.addCart({
        productId: id,
        quantity: 1
      })

      this.applyCartSummary(cart.summary)
      showToast('已加入购物车', 'success')
    } catch (error) {
      showErrorToast(error.message, '加入购物车失败')
    }
  },

  async syncCart() {
    if (!getApp().isLoggedIn()) {
      this.applyCartSummary()
      return
    }

    try {
      const cart = await api.getCart()
      this.applyCartSummary(cart.summary)
    } catch (error) {
      this.applyCartSummary()
    }
  },

  applyCartSummary(summary) {
    this.setData(summary ? createCartSummaryState(summary) : createEmptyCartSummary())
  },

  goCart() {
    navigateToCart()
  },

  goOrder() {
    redirectToOrder()
  },

  goMine() {
    redirectToMine()
  }
})
