function showSubmitLoading() {
  wx.showLoading({
    title: '提交中'
  })
}

function hideSubmitLoading() {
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

function navigateToAddress() {
  wx.navigateTo({
    url: '/pages/address/address'
  })
}

function redirectToOrder(orderNo) {
  wx.redirectTo({
    url: `/pages/order/order?orderNo=${orderNo}`
  })
}

function scheduleOrderRedirect(orderNo) {
  setTimeout(() => {
    redirectToOrder(orderNo)
  }, 500)
}

module.exports = {
  showSubmitLoading,
  hideSubmitLoading,
  showToast,
  showErrorToast,
  navigateToAddress,
  redirectToOrder,
  scheduleOrderRedirect
}
