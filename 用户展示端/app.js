App({
  onLaunch() {
    wx.login({
      success: res => {
        console.log('mock login code', res.code)
      }
    })
  },
  globalData: {
    appName: '拼豆商城',
    brandColor: '#16a34a'
  }
})
