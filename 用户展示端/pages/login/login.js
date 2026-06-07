Page({
  data: {
    submitting: false,
    redirect: '',
    reason: ''
  },

  onLoad(options) {
    this.setData({
      redirect: decodeURIComponent(options.redirect || ''),
      reason: decodeURIComponent(options.reason || '')
    })
  },

  async handleLogin() {
    if (this.data.submitting) {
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
  },

  continueBrowse() {
    if (getCurrentPages().length > 1) {
      wx.navigateBack()
      return
    }

    wx.reLaunch({
      url: '/pages/index/index'
    })
  }
})
