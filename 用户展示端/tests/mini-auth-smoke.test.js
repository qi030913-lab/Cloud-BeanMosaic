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

  clearModule(path.join('utils', 'request.js'))
  const requestModule = require(path.join(projectRoot, 'utils', 'request.js'))

  await assert.rejects(
    () => requestModule.request({ url: '/api/mini/cart/list' }),
    error => error.message === '登录已过期'
  )

  assert.equal(global.wx.getStorageSync('mini_token'), '')
  assert.equal(global.wx.getStorageSync('mini_user_info'), '')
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
