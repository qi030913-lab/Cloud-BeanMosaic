function buildPageState(overrides = {}) {
  return {
    categories: [],
    activeCategoryId: '',
    goodsList: [],
    cartCount: 0,
    cartAmount: '0.00',
    loading: false,
    isLoggedIn: false,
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
  buildCategoryState,
  createActiveCategoryState,
  createGoodsListState,
  createCartSummaryState,
  createEmptyCartSummary,
  resolveInitialCategoryId
}
