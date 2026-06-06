const { mineMenus } = require('../../utils/constants')
const api = require('../../utils/api')

Page({
  data: {
    mineMenus,
    address: null
  },

  onShow() {
    this.loadAddress()
  },

  async loadAddress() {
    try {
      const address = await api.getDefaultAddress()
      this.setData({
        address
      })
    } catch (error) {
      this.setData({
        address: null
      })
    }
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
