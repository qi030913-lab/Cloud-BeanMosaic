const assert = require('node:assert/strict')
const path = require('node:path')

const projectRoot = path.resolve(__dirname, '..')

function clearModule(modulePath) {
  const resolved = require.resolve(modulePath)
  delete require.cache[resolved]
}

function createPageInstance(definition, app) {
  const instance = {
    data: JSON.parse(JSON.stringify(definition.data || {})),
    setData(update) {
      Object.entries(update).forEach(([key, value]) => {
        if (!key.includes('.')) {
          this.data[key] = value
          return
        }
        const segments = key.split('.')
        let current = this.data
        for (let i = 0; i < segments.length - 1; i += 1) {
          const segment = segments[i]
          if (!current[segment] || typeof current[segment] !== 'object') {
            current[segment] = {}
          }
          current = current[segment]
        }
        current[segments[segments.length - 1]] = value
      })
    }
  }

  Object.entries(definition).forEach(([key, value]) => {
    if (key === 'data') {
      return
    }
    instance[key] = typeof value === 'function' ? value.bind(instance) : value
  })

  global.getApp = () => app
  return instance
}

function loadPage(pageRelativePath, app, wxStub, apiStub) {
  const pagePath = path.join(projectRoot, pageRelativePath)
  const apiPath = path.join(projectRoot, 'utils', 'api.js')

  clearModule(apiPath)
  require.cache[require.resolve(apiPath)] = {
    id: require.resolve(apiPath),
    filename: require.resolve(apiPath),
    loaded: true,
    exports: apiStub
  }

  clearModule(pagePath)
  global.wx = wxStub
  global.Page = definition => {
    global.__lastPageDefinition = definition
  }
  require(pagePath)
  return createPageInstance(global.__lastPageDefinition, app)
}

async function testOrderPageUsesOrderNo() {
  const calls = []
  const orderResponses = [
    [
      {
        orderNo: 'ORDER-1001',
        status: '待支付',
        items: [{ name: '拼豆花束', quantity: 2 }]
      }
    ],
    [
      {
        orderNo: 'ORDER-1001',
        status: '待发货',
        items: [{ name: '拼豆花束', quantity: 2 }]
      }
    ]
  ]
  const app = {
    isLoggedIn: () => true,
    requireLogin: async () => true
  }
  const wxStub = {
    showLoading(options) {
      calls.push({ type: 'showLoading', options })
    },
    hideLoading() {
      calls.push({ type: 'hideLoading' })
    },
    showToast(options) {
      calls.push({ type: 'toast', options })
    },
    requestPayment(options) {
      calls.push({ type: 'payment', options })
      options.success({ errMsg: 'requestPayment:ok' })
    },
    redirectTo(options) {
      calls.push({ type: 'redirect', options })
    }
  }
  const apiStub = {
    listOrders: async payload => {
      calls.push({ type: 'listOrders', payload })
      return orderResponses.shift() || []
    },
    unifiedOrder: async payload => {
      calls.push({ type: 'unifiedOrder', payload })
      return {
        timeStamp: '1',
        nonceStr: 'nonce',
        packageValue: 'prepay_id=123',
        signType: 'RSA',
        paySign: 'sign'
      }
    },
    updateOrderStatus: async payload => {
      calls.push({ type: 'updateOrderStatus', payload })
      return {}
    }
  }

  const page = loadPage(path.join('pages', 'order', 'order.js'), app, wxStub, apiStub)

  await page.handlePrimaryAction({
    currentTarget: {
      dataset: {
        orderNo: 'ORDER-1001',
        status: '待支付'
      }
    }
  })

  await page.handleSecondaryAction({
    currentTarget: {
      dataset: {
        orderNo: 'ORDER-1001',
        status: '待支付'
      }
    }
  })

  assert.deepEqual(
    calls.filter(item => item.type === 'unifiedOrder')[0].payload,
    { orderNo: 'ORDER-1001' }
  )
  assert.deepEqual(
    calls.filter(item => item.type === 'listOrders').map(item => item.payload),
    [{ status: undefined }, { status: undefined }, { status: '待发货' }, { status: '待发货' }]
  )
  assert.deepEqual(
    calls.filter(item => item.type === 'updateOrderStatus')[0].payload,
    { orderNo: 'ORDER-1001', status: '已关闭' }
  )
  assert.equal(calls.some(item => item.type === 'showLoading'), true)
  assert.equal(calls.some(item => item.type === 'hideLoading'), true)
  assert.equal(
    calls.filter(item => item.type === 'toast').some(item => item.options.title === '支付成功'),
    true
  )
}

async function testOrderHelpersDecorateAndHighlightOrders() {
  const {
    decorateOrders,
    sortOrdersByHighlight
  } = require(path.join(projectRoot, 'pages', 'order', 'order-state.js'))

  const decorated = decorateOrders([
    {
      orderNo: 'ORDER-2',
      status: '待支付',
      items: [{ name: '拼豆花束', quantity: 2 }]
    },
    {
      orderNo: 'ORDER-1',
      status: '待收货',
      items: [{ name: '拼豆挂件', quantity: 1 }]
    }
  ])

  assert.equal(decorated[0].summary, '拼豆花束 x2')
  assert.equal(decorated[0].primaryActionText, '去支付')
  assert.equal(decorated[0].secondaryActionText, '关闭订单')
  assert.equal(decorated[1].primaryActionText, '确认收货')
  assert.equal(decorated[1].tagClass, 'order-tag-success')

  const sorted = sortOrdersByHighlight(decorated, 'ORDER-1')
  assert.equal(sorted[0].orderNo, 'ORDER-1')
  assert.equal(sorted[1].orderNo, 'ORDER-2')
}

async function testOrderActionsConfirmStatusUsesPollingBoundary() {
  const originalSetTimeout = global.setTimeout
  global.setTimeout = fn => {
    fn()
    return 1
  }

  try {
    const { confirmOrderStatus } = require(path.join(projectRoot, 'pages', 'order', 'order-actions.js'))
    let attempt = 0

    const confirmed = await confirmOrderStatus(async () => {
      attempt += 1
      return attempt < 3
        ? { orderNo: 'ORDER-2', status: '待支付' }
        : { orderNo: 'ORDER-2', status: '待发货' }
    }, {
      interval: 1,
      maxAttempts: 4
    })

    assert.equal(confirmed.status, '待发货')

    const timeoutResult = await confirmOrderStatus(
      async () => ({ orderNo: 'ORDER-3', status: '待支付' }),
      {
        interval: 1,
        maxAttempts: 2
      }
    )
    assert.equal(timeoutResult, null)
  } finally {
    global.setTimeout = originalSetTimeout
  }
}

async function testCartSubmitUsesAddressAndOrderNoRedirect() {
  const calls = []
  const app = {
    isLoggedIn: () => true,
    requireLogin: async () => true
  }
  const wxStub = {
    showLoading(options) {
      calls.push({ type: 'showLoading', options })
    },
    hideLoading() {
      calls.push({ type: 'hideLoading' })
    },
    showToast(options) {
      calls.push({ type: 'toast', options })
    },
    navigateTo(options) {
      calls.push({ type: 'navigateTo', options })
    },
    redirectTo(options) {
      calls.push({ type: 'redirectTo', options })
    }
  }
  const apiStub = {
    getCart: async () => ({
      items: [],
      summary: { count: 0, amount: '0.00' }
    }),
    getDefaultAddress: async () => null,
    createOrder: async payload => {
      calls.push({ type: 'createOrder', payload })
      return { orderNo: 'ORDER-2002' }
    }
  }

  const page = loadPage(path.join('pages', 'cart', 'cart.js'), app, wxStub, apiStub)
  page.setData({
    isLoggedIn: true,
    cartItems: [
      { id: 'prod-1', quantity: 2 }
    ],
    address: {
      receiverName: '张三',
      receiverPhone: '13800000000',
      province: '上海市',
      city: '上海市',
      district: '浦东新区',
      detailAddress: '张江路88号'
    }
  })

  const originalSetTimeout = global.setTimeout
  global.setTimeout = fn => {
    fn()
    return 1
  }

  try {
    await page.submitOrder()
  } finally {
    global.setTimeout = originalSetTimeout
  }

  assert.deepEqual(
    calls.find(item => item.type === 'createOrder').payload,
    {
      items: [{ productId: 'prod-1', quantity: 2 }],
      address: {
        receiverName: '张三',
        receiverPhone: '13800000000',
        province: '上海市',
        city: '上海市',
        district: '浦东新区',
        detailAddress: '张江路88号'
      },
      remark: ''
    }
  )
  assert.equal(
    calls.find(item => item.type === 'redirectTo').options.url,
    '/pages/order/order?orderNo=ORDER-2002'
  )
}

async function testCartHelpersBuildSummaryAndPayload() {
  const {
    buildCartState,
    buildCartSummaryState,
    buildCreateOrderPayload,
    normalizeQuantity,
    shouldSkipQuantityChange
  } = require(path.join(projectRoot, 'pages', 'cart', 'cart-state.js'))

  const cartState = buildCartState(
    {
      items: [{ id: 'prod-1', quantity: 2 }],
      summary: { count: '2', amount: '88.00' }
    },
    { receiverName: '李四' }
  )

  assert.deepEqual(cartState, {
    cartItems: [{ id: 'prod-1', quantity: 2 }],
    summaryCount: 2,
    summaryAmount: '88.00',
    address: { receiverName: '李四' }
  })

  assert.deepEqual(buildCartSummaryState({ items: [], summary: {} }), {
    cartItems: [],
    summaryCount: 0,
    summaryAmount: '0.00'
  })

  assert.equal(normalizeQuantity(-2), 0)
  assert.equal(normalizeQuantity(3), 3)
  assert.equal(shouldSkipQuantityChange('', 1), true)
  assert.equal(shouldSkipQuantityChange('prod-1', Number.NaN), true)
  assert.equal(shouldSkipQuantityChange('prod-1', 1), false)

  assert.deepEqual(
    buildCreateOrderPayload(
      [{ id: 'prod-1', quantity: 2 }],
      {
        receiverName: '张三',
        receiverPhone: '13800000000',
        province: '上海市',
        city: '上海市',
        district: '浦东新区',
        detailAddress: '张江路88号'
      }
    ),
    {
      items: [{ productId: 'prod-1', quantity: 2 }],
      address: {
        receiverName: '张三',
        receiverPhone: '13800000000',
        province: '上海市',
        city: '上海市',
        district: '浦东新区',
        detailAddress: '张江路88号'
      },
      remark: ''
    }
  )
}

async function testIndexHelpersBuildStateAndSummary() {
  const {
    buildCategoryState,
    createCartSummaryState,
    createEmptyCartSummary,
    resolveInitialCategoryId
  } = require(path.join(projectRoot, 'pages', 'index', 'index-state.js'))

  const categories = [
    { id: 'cat-1', name: '基础豆' },
    { id: 'cat-2', name: '工具' }
  ]

  assert.deepEqual(buildCategoryState(categories), {
    categories,
    activeCategoryId: 'cat-1'
  })
  assert.equal(resolveInitialCategoryId(categories), 'cat-1')
  assert.equal(resolveInitialCategoryId([]), '')

  assert.deepEqual(createCartSummaryState({ count: '3', amount: '59.90' }), {
    cartCount: 3,
    cartAmount: '59.90'
  })

  assert.deepEqual(createEmptyCartSummary(), {
    cartCount: 0,
    cartAmount: '0.00'
  })
}

async function testIndexPageDefersPendingCartUntilLogin() {
  const calls = []
  const app = {
    isLoggedIn: () => false,
    requireLogin: async () => {
      calls.push({ type: 'requireLogin' })
      return false
    }
  }
  const wxStub = {
    showModal(options) {
      calls.push({ type: 'showModal', options })
      options.success({ confirm: true })
    },
    showToast(options) {
      calls.push({ type: 'toast', options })
    },
    navigateTo(options) {
      calls.push({ type: 'navigateTo', options })
    },
    redirectTo(options) {
      calls.push({ type: 'redirectTo', options })
    },
    showLoading() {},
    hideLoading() {}
  }
  const apiStub = {
    listCategories: async () => [],
    listProducts: async () => [],
    getCart: async () => ({ summary: { count: 0, amount: '0.00' } }),
    addCart: async payload => {
      calls.push({ type: 'addCart', payload })
      return { summary: { count: 1, amount: '19.90' } }
    }
  }

  const page = loadPage(path.join('pages', 'index', 'index.js'), app, wxStub, apiStub)

  await page.addToCart({
    currentTarget: {
      dataset: {
        id: 'prod-9'
      }
    }
  })

  assert.equal(page.data.pendingCartProductId, 'prod-9')
  assert.equal(calls.find(item => item.type === 'requireLogin').type, 'requireLogin')
  assert.equal(calls.some(item => item.type === 'addCart'), false)
}

async function testIndexPageNavigatesToProductDetail() {
  const app = {
    isLoggedIn: () => true,
    requireLogin: async () => true
  }
  const calls = []
  const wxStub = {
    showToast() {},
    navigateTo(options) {
      calls.push(options)
    },
    redirectTo() {},
    showLoading() {},
    hideLoading() {},
    showShareMenu() {}
  }
  const apiStub = {
    listCategories: async () => [],
    listProducts: async () => [],
    getCart: async () => ({ summary: { count: 0, amount: '0.00' } }),
    addCart: async () => ({ summary: { count: 1, amount: '19.90' } })
  }

  const page = loadPage(path.join('pages', 'index', 'index.js'), app, wxStub, apiStub)
  page.openProductDetail({
    currentTarget: {
      dataset: {
        id: 'prod-b1'
      }
    }
  })

  assert.equal(calls[0].url, '/pages/product-detail/product-detail?id=prod-b1')
}

async function testProductDetailPageLoadsAndAddsCart() {
  const calls = []
  let loggedIn = true
  const app = {
    isLoggedIn: () => loggedIn,
    requireLogin: async () => {
      loggedIn = true
      calls.push({ type: 'requireLogin' })
      return true
    }
  }
  const wxStub = {
    showToast(options) {
      calls.push({ type: 'toast', options })
    },
    showShareMenu(options) {
      calls.push({ type: 'shareMenu', options })
    }
  }
  const apiStub = {
    getProductDetail: async ({ productId }) => ({
      id: productId,
      name: 'B色系补充装（32包）',
      desc: 'B色系32包每包10g1000粒融合豆',
      detailImageUrl: 'https://example.com/detail.jpg',
      detailContent: '适合绿色和青色系作品补货',
      price: '32.00',
      stock: 24,
      sales: 67,
      tag: '补货推荐'
    }),
    addCart: async payload => {
      calls.push({ type: 'addCart', payload })
      return { summary: { count: 1, amount: '32.00' } }
    }
  }

  const page = loadPage(path.join('pages', 'product-detail', 'product-detail.js'), app, wxStub, apiStub)

  await page.onLoad({ id: 'prod-b1' })
  assert.equal(page.data.product.name, 'B色系补充装（32包）')
  assert.equal(page.data.product.detailContent, '适合绿色和青色系作品补货')

  await page.addToCart()
  assert.deepEqual(
    calls.find(item => item.type === 'addCart').payload,
    { productId: 'prod-b1', quantity: 1 }
  )

  page.handleShareGuide()
  assert.equal(calls.find(item => item.type === 'shareMenu').options.menus.includes('shareAppMessage'), true)
}

async function run() {
  await testOrderPageUsesOrderNo()
  await testOrderHelpersDecorateAndHighlightOrders()
  await testOrderActionsConfirmStatusUsesPollingBoundary()
  await testCartSubmitUsesAddressAndOrderNoRedirect()
  await testCartHelpersBuildSummaryAndPayload()
  await testIndexHelpersBuildStateAndSummary()
  await testIndexPageDefersPendingCartUntilLogin()
  await testIndexPageNavigatesToProductDetail()
  await testProductDetailPageLoadsAndAddsCart()
  console.log('mini-page smoke tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
