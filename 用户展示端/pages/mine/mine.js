const { mineMenus } = require('../../utils/mock')
const store = require('../../utils/store')

Page({
  data: {
    mineMenus,
    address: null
  },

  onShow() {
    this.setData({
      address: store.getDefaultAddress()
    })
  },

  handleMenuTap(event) {
    const { key } = event.currentTarget.dataset

    if (key === 'orders') {
      wx.redirectTo({ url: '/pages/order/order' })
      return
    }

    if (key === 'address') {
      wx.navigateTo({ url: '/pages/address/address' })
      return
    }

    wx.showToast({
      title: '功能持续完善中',
      icon: 'none'
    })
  },

  goHome() {
    wx.redirectTo({
      url: '/pages/index/index'
    })
  },

  goOrder() {
    wx.redirectTo({
      url: '/pages/order/order'
    })
  }
})
