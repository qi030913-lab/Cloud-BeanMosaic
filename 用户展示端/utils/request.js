const BASE_URL = 'http://127.0.0.1:8080'

function request({ url, method = 'GET', data }) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: `${BASE_URL}${url}`,
      method,
      data,
      header: {
        'content-type': 'application/json'
      },
      success(res) {
        const payload = res.data

        if (res.statusCode !== 200) {
          reject(new Error((payload && payload.message) || `请求失败（${res.statusCode}）`))
          return
        }

        if (!payload || typeof payload !== 'object') {
          reject(new Error('接口返回格式异常'))
          return
        }

        if (payload.code !== 0) {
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
  request
}
