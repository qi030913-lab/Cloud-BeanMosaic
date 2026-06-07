Page({
  data: {
    submitting: false,
    agreed: false,
    redirect: '',
    reason: '',
    statusBarHeight: 20,
    navigationBarHeight: 44
  },

  onLoad(options) {
    let statusBarHeight = 20
    let navigationBarHeight = 44

    try {
      const windowInfo = wx.getWindowInfo
        ? wx.getWindowInfo()
        : wx.getSystemInfoSync()
      const menuButton = wx.getMenuButtonBoundingClientRect()

      statusBarHeight = windowInfo.statusBarHeight || statusBarHeight
      navigationBarHeight = (menuButton.top - statusBarHeight) * 2 + menuButton.height
    } catch (error) {
      // Use stable defaults when device metrics are unavailable.
    }

    this.setData({
      redirect: decodeURIComponent(options.redirect || ''),
      reason: decodeURIComponent(options.reason || ''),
      statusBarHeight,
      navigationBarHeight
    })
  },

  goBack() {
    if (getCurrentPages().length > 1) {
      wx.navigateBack()
      return
    }

    wx.reLaunch({
      url: '/pages/index/index'
    })
  },

  toggleAgreement() {
    this.setData({
      agreed: !this.data.agreed
    })
  },

  showAgreement(event) {
    wx.showToast({
      title: `${event.currentTarget.dataset.title}内容完善中`,
      icon: 'none'
    })
  },

  async handleLogin() {
    if (this.data.submitting) {
      return
    }

    if (!this.data.agreed) {
      wx.showToast({
        title: '请先阅读并同意用户协议和隐私政策',
        icon: 'none'
      })
      return
    }

    this.setData({ submitting: true })

    try {
      await getApp().ensureLogin(true)
      wx.showToast({
        title: '登录成功',
        icon: 'success'
      })

      const pages = getCurrentPages()
      const redirect = this.data.redirect

      setTimeout(() => {
        if (redirect) {
          wx.redirectTo({ url: redirect })
          return
        }

        if (pages.length > 1) {
          wx.navigateBack()
          return
        }

        wx.reLaunch({
          url: '/pages/index/index'
        })
      }, 300)
    } catch (error) {
      wx.showToast({
        title: error.message || '登录失败',
        icon: 'none'
      })
    } finally {
      this.setData({ submitting: false })
    }
  }
})
