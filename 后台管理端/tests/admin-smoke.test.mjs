import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const projectRoot = process.cwd()

function createStorage(initial = {}) {
  const store = new Map(Object.entries(initial))
  return {
    getItem(key) {
      return store.has(key) ? store.get(key) : null
    },
    setItem(key, value) {
      store.set(key, String(value))
    },
    removeItem(key) {
      store.delete(key)
    }
  }
}

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

async function loadHttpModule() {
  const fullPath = path.join(projectRoot, 'src', 'api', 'http.js')
  return import(`${pathToFileURL(fullPath).href}?t=${Date.now()}`)
}

async function testHttpClearsSessionOn401Status() {
  global.localStorage = createStorage({
    'pearlshop-admin-token': 'token-1',
    'pearlshop-admin-profile': '{"username":"admin"}'
  })
  global.fetch = async () => ({
    ok: false,
    status: 401,
    async text() {
      return JSON.stringify({ message: '未登录' })
    }
  })

  const authEvents = await importModule(path.join('src', 'api', 'authEvents.js'))
  let notifiedPayload = null
  const dispose = authEvents.onAuthExpired(payload => {
    notifiedPayload = payload
  })
  const http = await loadHttpModule()

  await assert.rejects(
    () => http.request('/api/admin/dashboard/summary'),
    error => error.message === '未登录'
  )
  assert.equal(global.localStorage.getItem('pearlshop-admin-token'), null)
  assert.equal(global.localStorage.getItem('pearlshop-admin-profile'), null)
  assert.deepEqual(notifiedPayload, {
    reason: 'unauthorized',
    source: 'status'
  })
  assert.equal(authEvents.__testing__.isAuthExpiredPending(), true)
  authEvents.resetAuthExpiredState()
  dispose()
}

async function testHttpAddsAuthorizationHeaderAndBuildsQuery() {
  global.localStorage = createStorage({
    'pearlshop-admin-token': 'token-2'
  })
  let capturedRequest = null
  global.fetch = async (url, options) => {
    capturedRequest = { url, options }
    return {
      ok: true,
      status: 200,
      async text() {
        return JSON.stringify({ code: 0, data: { ok: true } })
      }
    }
  }

  const http = await loadHttpModule()
  const result = await http.get('/api/admin/order/page', {
    pageNum: 1,
    keyword: '',
    status: '待发货'
  })

  assert.deepEqual(result, { ok: true })
  assert.equal(capturedRequest.url, '/api/admin/order/page?pageNum=1&status=%E5%BE%85%E5%8F%91%E8%B4%A7')
  assert.equal(capturedRequest.options.headers.Authorization, 'Bearer token-2')
}

async function testGuardRedirectsByLoginState() {
  const guardModulePath = path.join('src', 'router', 'guard.js')
  global.localStorage = createStorage()

  const guardSourcePath = path.join(projectRoot, guardModulePath)
  const fs = await import('node:fs/promises')
  const source = await fs.readFile(guardSourcePath, 'utf8')
  const patched = source.replace(
    "import { hasLoginSession } from '../api/http.js'",
    "const hasLoginSession = globalThis.__TEST_HAS_LOGIN_SESSION__"
  )
  global.__TEST_HAS_LOGIN_SESSION__ = () =>
    Boolean(global.localStorage.getItem('pearlshop-admin-token'))
  const guard = await import(`data:text/javascript;base64,${Buffer.from(patched, 'utf8').toString('base64')}`)
  assert.deepEqual(
    guard.resolveAuthRedirect({ path: '/admin/dashboard', fullPath: '/admin/dashboard', query: {} }),
    {
      path: '/login',
      query: {
        redirect: '/admin/dashboard'
      }
    }
  )
  assert.equal(guard.resolveAuthRedirect({ path: '/login' }), true)

  global.localStorage.setItem('pearlshop-admin-token', 'token-3')
  const guardReloaded = await import(`data:text/javascript;base64,${Buffer.from(patched, 'utf8').toString('base64')}#${Date.now()}`)
  assert.equal(
    guardReloaded.resolveAuthRedirect({ path: '/login', query: { redirect: '/admin/orders' } }),
    '/admin/orders'
  )
  assert.equal(guardReloaded.resolveAuthRedirect({ path: '/admin/orders', fullPath: '/admin/orders' }), true)
}

async function run() {
  await testHttpClearsSessionOn401Status()
  await testHttpAddsAuthorizationHeaderAndBuildsQuery()
  await testGuardRedirectsByLoginState()
  console.log('admin smoke tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
