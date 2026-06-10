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

function showLoading(title = '加载中') {
  wx.showLoading({ title })
}

function hideLoading() {
  wx.hideLoading()
}

function showToast(title, icon = 'none') {
  wx.showToast({
    title,
    icon
  })
}

function showErrorToast(message, fallback) {
  wx.showToast({
    title: message || fallback,
    icon: 'none'
  })
}

function navigateToCart() {
  wx.navigateTo({
    url: '/pages/cart/cart'
  })
}

function redirectToOrder() {
  wx.redirectTo({
    url: '/pages/order/order'
  })
}

function redirectToMine() {
  wx.redirectTo({
    url: '/pages/mine/mine'
  })
}

module.exports = {
  showLoginConfirm,
  showLoading,
  hideLoading,
  showToast,
  showErrorToast,
  navigateToCart,
  redirectToOrder,
  redirectToMine
}
