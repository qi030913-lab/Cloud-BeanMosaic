const assert = require('node:assert/strict')
const path = require('node:path')

const projectRoot = path.resolve(__dirname, '..')

function clearModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  delete require.cache[require.resolve(fullPath)]
}

function createStorage(initial = {}) {
  const store = new Map(Object.entries(initial))
  return {
    getStorageSync(key) {
      return store.has(key) ? store.get(key) : ''
    },
    setStorageSync(key, value) {
      store.set(key, value)
    },
    removeStorageSync(key) {
      store.delete(key)
    },
    snapshot() {
      return new Map(store)
    }
  }
}

async function testMiniRequestClearsSessionOn401() {
  const wxStub = createStorage({
    mini_token: 'mini-token',
    mini_user_info: { nickname: 'tester' }
  })
  const calls = []

  global.wx = {
    ...wxStub,
    request(options) {
      options.success({
        statusCode: 200,
        data: {
          code: 401,
          message: '登录已过期'
        }
      })
    }
  }
  global.getCurrentPages = () => [{ route: 'pages/order/order' }]
  global.getApp = () => ({
    handleSessionExpired(options) {
      calls.push(options)
    }
  })

  clearModule(path.join('utils', 'request.js'))
  const requestModule = require(path.join(projectRoot, 'utils', 'request.js'))

  await assert.rejects(
    () => requestModule.request({ url: '/api/mini/cart/list' }),
    error => error.message === '登录已过期'
  )

  assert.equal(global.wx.getStorageSync('mini_token'), '')
  assert.equal(global.wx.getStorageSync('mini_user_info'), '')
  assert.deepEqual(calls[0], {
    redirect: '/pages/order/order'
  })
}

async function testAppEnsureLoginPersistsSessionAndRequireLoginRedirects() {
  const storage = createStorage()
  const calls = []

  const requestPath = path.join(projectRoot, 'utils', 'request.js')
  clearModule(path.join('utils', 'request.js'))
  require.cache[require.resolve(requestPath)] = {
    id: require.resolve(requestPath),
    filename: require.resolve(requestPath),
    loaded: true,
    exports: {
      getToken: () => storage.getStorageSync('mini_token'),
      setToken: token => storage.setStorageSync('mini_token', token),
      clearToken: () => storage.removeStorageSync('mini_token'),
      getUserInfo: () => storage.getStorageSync('mini_user_info') || null,
      setUserInfo: user => storage.setStorageSync('mini_user_info', user),
      clearUserInfo: () => storage.removeStorageSync('mini_user_info')
    }
  }

  const apiPath = path.join(projectRoot, 'utils', 'api.js')
  clearModule(path.join('utils', 'api.js'))
  require.cache[require.resolve(apiPath)] = {
    id: require.resolve(apiPath),
    filename: require.resolve(apiPath),
    loaded: true,
    exports: {
      login: async ({ code }) => ({
        token: `token-for-${code}`,
        nickname: 'tester'
      })
    }
  }

  global.wx = {
    login({ success }) {
      success({ code: 'wx-code-1' })
    },
    navigateTo(options) {
      calls.push(options)
    }
  }

  let appDefinition = null
  global.App = definition => {
    appDefinition = definition
  }

  clearModule('app.js')
  require(path.join(projectRoot, 'app.js'))

  const app = {
    ...appDefinition,
    globalData: JSON.parse(JSON.stringify(appDefinition.globalData))
  }

  const token = await app.ensureLogin()
  assert.equal(token, 'token-for-wx-code-1')
  assert.equal(storage.getStorageSync('mini_token'), 'token-for-wx-code-1')
  assert.deepEqual(storage.getStorageSync('mini_user_info'), {
    token: 'token-for-wx-code-1',
    nickname: 'tester'
  })

  storage.removeStorageSync('mini_token')
  const loggedIn = await app.requireLogin({
    redirect: '/pages/order/order',
    reason: '需要登录'
  })
  assert.equal(loggedIn, false)
  assert.equal(
    calls[0].url,
    '/pages/login/login?redirect=%2Fpages%2Forder%2Forder&reason=%E9%9C%80%E8%A6%81%E7%99%BB%E5%BD%95'
  )

  app.handleSessionExpired({
    redirect: '/pages/cart/cart'
  })
  assert.equal(storage.getStorageSync('mini_token'), '')
  assert.equal(storage.getStorageSync('mini_user_info'), '')
  assert.equal(
    calls[1].url,
    '/pages/login/login?redirect=%2Fpages%2Fcart%2Fcart&reason=%E7%99%BB%E5%BD%95%E5%B7%B2%E8%BF%87%E6%9C%9F%EF%BC%8C%E8%AF%B7%E9%87%8D%E6%96%B0%E7%99%BB%E5%BD%95'
  )

  app.requireLogin({
    redirect: '/pages/mine/mine',
    reason: 'another'
  })
  assert.equal(calls.length, 2)
}

async function run() {
  await testMiniRequestClearsSessionOn401()
  await testAppEnsureLoginPersistsSessionAndRequireLoginRedirects()
  console.log('mini auth smoke tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
