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

function showLoading(title = '订单状态确认中') {
  if (typeof wx.showLoading !== 'function') {
    return
  }

  wx.showLoading({
    title,
    mask: true
  })
}

function hideLoading() {
  if (typeof wx.hideLoading !== 'function') {
    return
  }

  wx.hideLoading()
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

function wait(duration) {
  return new Promise(resolve => {
    setTimeout(resolve, duration)
  })
}

async function confirmOrderStatus(fetchOrder, options = {}) {
  const {
    interval = 800,
    maxAttempts = 6,
    isConfirmed = order => Boolean(order && order.status && order.status !== '待支付')
  } = options
  let lastError = null

  for (let attempt = 0; attempt < maxAttempts; attempt += 1) {
    try {
      const order = await fetchOrder()
      if (isConfirmed(order)) {
        return order
      }
      lastError = null
    } catch (error) {
      lastError = error
    }

    if (attempt < maxAttempts - 1) {
      await wait(interval)
    }
  }

  if (lastError) {
    throw lastError
  }

  return null
}

module.exports = {
  requestPayment,
  showErrorToast,
  showToast,
  showLoading,
  hideLoading,
  redirectToHome,
  redirectToMine,
  confirmOrderStatus
}
