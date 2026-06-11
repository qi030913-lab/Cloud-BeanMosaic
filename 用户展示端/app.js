const api = require('./utils/api')
const {
  getToken,
  setToken,
  clearToken,
  getUserInfo,
  setUserInfo,
  clearUserInfo
} = require('./utils/request')

App({
  onLaunch() {
    this.restoreSession()
  },

  async ensureLogin(force = false) {
    const cachedToken = getToken()
    if (cachedToken && !force) {
      return cachedToken
    }

    this.clearSession()
    const code = await this.getLoginCode()
    const loginInfo = await api.login({ code })
    setToken(loginInfo.token)
    setUserInfo(loginInfo)
    this.globalData.userInfo = loginInfo
    return loginInfo.token
  },

  restoreSession() {
    this.globalData.userInfo = getUserInfo()
  },

  clearSession() {
    clearToken()
    clearUserInfo()
    this.globalData.userInfo = null
    this.globalData.loginRedirecting = false
  },

  isLoggedIn() {
    return Boolean(getToken())
  },

  getUserInfo() {
    return this.globalData.userInfo || getUserInfo()
  },

  async requireLogin(options = {}) {
    if (this.isLoggedIn()) {
      return true
    }

    this.openLoginPage(options)
    return false
  },

  openLoginPage(options = {}) {
    if (this.globalData.loginRedirecting) {
      return
    }

    this.globalData.loginRedirecting = true
    wx.navigateTo({
      url: buildLoginUrl(options)
    })
  },

  handleSessionExpired(options = {}) {
    this.clearSession()
    this.openLoginPage({
      ...options,
      reason: options.reason || '登录已过期，请重新登录'
    })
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
    appName: '拼豆商城',
    brandColor: '#16a34a',
    userInfo: null,
    loginRedirecting: false
  }
})

function buildLoginUrl(options = {}) {
  const redirect = encodeURIComponent(options.redirect || '')
  const reason = encodeURIComponent(options.reason || '')
  let url = '/pages/login/login'

  if (redirect || reason) {
    url += `?redirect=${redirect}&reason=${reason}`
  }

  return url
}
