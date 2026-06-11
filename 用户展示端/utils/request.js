const { baseUrl: BASE_URL } = require('../config/index')

const TOKEN_STORAGE_KEY = 'mini_token'
const USER_INFO_STORAGE_KEY = 'mini_user_info'

function getToken() {
  return wx.getStorageSync(TOKEN_STORAGE_KEY) || ''
}

function setToken(token) {
  if (token) {
    wx.setStorageSync(TOKEN_STORAGE_KEY, token)
  }
}

function clearToken() {
  wx.removeStorageSync(TOKEN_STORAGE_KEY)
}

function getUserInfo() {
  return wx.getStorageSync(USER_INFO_STORAGE_KEY) || null
}

function setUserInfo(userInfo) {
  if (userInfo) {
    wx.setStorageSync(USER_INFO_STORAGE_KEY, userInfo)
  }
}

function clearUserInfo() {
  wx.removeStorageSync(USER_INFO_STORAGE_KEY)
}

function handleSessionExpired() {
  clearToken()
  clearUserInfo()

  if (typeof getApp !== 'function') {
    return
  }

  try {
    const app = getApp()
    if (!app || typeof app.handleSessionExpired !== 'function') {
      return
    }

    const pages = typeof getCurrentPages === 'function' ? getCurrentPages() : []
    const currentPage = pages.length ? pages[pages.length - 1] : null
    const route = currentPage && currentPage.route ? `/${currentPage.route}` : ''

    app.handleSessionExpired({
      redirect: route
    })
  } catch {
    // Ignore navigation errors in non-runtime environments.
  }
}

function request({ url, method = 'GET', data, header = {} }) {
  return new Promise((resolve, reject) => {
    const token = getToken()
    const normalizedData = data && typeof data === 'object' && !Array.isArray(data)
      ? Object.fromEntries(Object.entries(data).filter(([, value]) => value !== undefined))
      : data
    const finalHeader = {
      'content-type': 'application/json',
      ...header
    }

    if (token) {
      finalHeader.Authorization = `Bearer ${token}`
    }

    wx.request({
      url: `${BASE_URL}${url}`,
      method,
      data: normalizedData,
      header: finalHeader,
      success(res) {
        const payload = res.data

        if (res.statusCode !== 200) {
          reject(new Error((payload && payload.message) || `请求失败：${res.statusCode}`))
          return
        }

        if (!payload || typeof payload !== 'object') {
          reject(new Error('接口返回格式异常'))
          return
        }

        if (payload.code !== 0) {
          if (payload.code === 401) {
            handleSessionExpired()
          }
          reject(new Error(payload.message || '请求失败'))
          return
        }

        resolve(payload.data)
      },
      fail(error) {
        reject(new Error(error.errMsg || '网络请求失败'))
      }
    })
  })
}

module.exports = {
  BASE_URL,
  TOKEN_STORAGE_KEY,
  USER_INFO_STORAGE_KEY,
  getToken,
  setToken,
  clearToken,
  getUserInfo,
  setUserInfo,
  clearUserInfo,
  handleSessionExpired,
  request
}
