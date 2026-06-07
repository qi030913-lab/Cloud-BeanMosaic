const api = require('./utils/api')
const { getToken, setToken, clearToken } = require('./utils/request')

App({
  onLaunch() {
    this.ensureLogin().catch(error => {
      console.error('mini login failed', error)
    })
  },

  async ensureLogin(force = false) {
    const cachedToken = getToken()
    if (cachedToken && !force) {
      return cachedToken
    }

    clearToken()
    const code = await this.getLoginCode()
    const loginInfo = await api.login({ code })
    setToken(loginInfo.token)
    this.globalData.userInfo = loginInfo
    return loginInfo.token
  },

  getLoginCode() {
    return new Promise((resolve, reject) => {
      wx.login({
        success: res => {
          if (!res.code) {
            reject(new Error('微信登录失败'))
            return
          }
          resolve(res.code)
        },
        fail: error => {
          reject(new Error(error.errMsg || '微信登录失败'))
        }
      })
    })
  },

  globalData: {
    appName: '微信商城',
    brandColor: '#16a34a',
    userInfo: null
  }
})
