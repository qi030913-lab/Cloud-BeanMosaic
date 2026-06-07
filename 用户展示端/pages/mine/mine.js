const { mineMenus, authReasons } = require('../../utils/constants')
const api = require('../../utils/api')

Page({
  data: {
    mineMenus,
    address: null,
    isLoggedIn: false,
    userInfo: null
  },

  onShow() {
    const app = getApp()
    const isLoggedIn = app.isLoggedIn()

    this.setData({
      isLoggedIn,
      userInfo: app.getUserInfo()
    })

    if (!isLoggedIn) {
      this.setData({ address: null })
      return
    }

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

  async handleMenuTap(event) {
    const { key } = event.currentTarget.dataset

    if (key === 'orders') {
      const loggedIn = await getApp().requireLogin({
        reason: authReasons.order,
        redirect: '/pages/order/order'
      })
      if (loggedIn) {
        wx.redirectTo({ url: '/pages/order/order' })
      }
      return
    }

    if (key === 'address') {
      const loggedIn = await getApp().requireLogin({
        reason: authReasons.address,
        redirect: '/pages/address/address'
      })
      if (loggedIn) {
        wx.navigateTo({ url: '/pages/address/address' })
      }
      return
    }

    wx.showToast({
      title: '功能持续完善中',
      icon: 'none'
    })
  },

  async goLogin() {
    await getApp().requireLogin({
      reason: authReasons.profile,
      redirect: '/pages/mine/mine'
    })
  },

  logout() {
    getApp().clearSession()
    this.setData({
      isLoggedIn: false,
      userInfo: null,
      address: null
    })
    wx.showToast({
      title: '已退出登录',
      icon: 'success'
    })
  },

  goHome() {
    wx.redirectTo({
      url: '/pages/index/index'
    })
  },

  async goOrder() {
    const loggedIn = await getApp().requireLogin({
      reason: authReasons.order,
      redirect: '/pages/order/order'
    })
    if (loggedIn) {
      wx.redirectTo({
        url: '/pages/order/order'
      })
    }
  }
})
