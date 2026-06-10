function buildPageState(overrides = {}) {
  return {
    categories: [],
    activeCategoryId: '',
    goodsList: [],
    cartCount: 0,
    cartAmount: '0.00',
    loading: false,
    isLoggedIn: false,
    showProductDetail: false,
    selectedProduct: null,
    pendingCartProductId: '',
    ...overrides
  }
}

function createLoadingState(loading) {
  return {
    loading
  }
}

function createLoginState(isLoggedIn) {
  return {
    isLoggedIn
  }
}

function createPendingCartState(productId) {
  return {
    pendingCartProductId: productId || ''
  }
}

function createProductDetailState(product) {
  return {
    showProductDetail: Boolean(product),
    selectedProduct: product || null
  }
}

function createProductDetailDescription(product) {
  if (!product) {
    return ''
  }

  const detailLines = []

  if (product.desc) {
    detailLines.push(product.desc)
  }

  detailLines.push(`${product.name}，每包约10g，适合当前分类补货与搭配使用。`)
  detailLines.push(`现货库存 ${product.stock}，累计已售 ${product.sales}。`)

  return detailLines.join('\n')
}

function createProductDetailViewModel(product) {
  if (!product) {
    return null
  }

  const previewDots = Array.from({ length: 28 }, (_, index) => ({
    id: `dot-${index}`,
    tone: index % 7
  }))

  return {
    id: product.id,
    name: product.name,
    price: product.price,
    desc: product.desc || '暂无商品描述',
    tag: product.tag || '热销',
    stock: product.stock,
    sales: product.sales,
    detailDescription: createProductDetailDescription(product),
    previewDots
  }
}

function buildCategoryState(categories) {
  const list = categories || []
  return {
    categories: list,
    activeCategoryId: list.length ? list[0].id : ''
  }
}

function createActiveCategoryState(activeCategoryId) {
  return {
    activeCategoryId
  }
}

function createGoodsListState(goodsList) {
  return {
    goodsList: goodsList || []
  }
}

function createCartSummaryState(summary) {
  return {
    cartCount: summary ? Number(summary.count || 0) : 0,
    cartAmount: summary ? summary.amount || '0.00' : '0.00'
  }
}

function createEmptyCartSummary() {
  return createCartSummaryState({
    count: 0,
    amount: '0.00'
  })
}

function resolveInitialCategoryId(categories) {
  return categories && categories.length ? categories[0].id : ''
}

module.exports = {
  buildPageState,
  createLoadingState,
  createLoginState,
  createPendingCartState,
  createProductDetailState,
  createProductDetailViewModel,
  buildCategoryState,
  createActiveCategoryState,
  createGoodsListState,
  createCartSummaryState,
  createEmptyCartSummary,
  resolveInitialCategoryId
}
