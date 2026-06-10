function requestPayment(payInfo) {
  return new Promise((resolve, reject) => {
    wx.requestPayment({
      timeStamp: payInfo.timeStamp,
      nonceStr: payInfo.nonceStr,
      package: payInfo.packageValue,
      signType: payInfo.signType,
      paySign: payInfo.paySign,
      success: resolve,
      fail: reject
    })
  })
}

function showErrorToast(message, fallback = '操作失败') {
  wx.showToast({
    title: message || fallback,
    icon: 'none'
  })
}

function showToast(title, icon = 'none') {
  wx.showToast({
    title,
    icon
  })
}

function redirectToHome() {
  wx.redirectTo({
    url: '/pages/index/index'
  })
}

function redirectToMine() {
  wx.redirectTo({
    url: '/pages/mine/mine'
  })
}

function scheduleOrderRefresh(refresh) {
  setTimeout(() => {
    refresh()
  }, 1200)
}

module.exports = {
  requestPayment,
  showErrorToast,
  showToast,
  redirectToHome,
  redirectToMine,
  scheduleOrderRefresh
}
