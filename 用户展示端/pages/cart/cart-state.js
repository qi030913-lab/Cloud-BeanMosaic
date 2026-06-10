function buildPageState(overrides = {}) {
  return {
    cartItems: [],
    summaryCount: 0,
    summaryAmount: '0.00',
    address: null,
    loading: false,
    isLoggedIn: false,
    ...overrides
  }
}

function createLoginState(isLoggedIn) {
  return {
    isLoggedIn
  }
}

function createGuestState() {
  return {
    cartItems: [],
    summaryCount: 0,
    summaryAmount: '0.00',
    address: null,
    loading: false
  }
}

function createLoadingState(loading) {
  return {
    loading
  }
}

function buildCartState(cart, address) {
  return {
    cartItems: (cart && cart.items) || [],
    summaryCount: Number((cart && cart.summary && cart.summary.count) || 0),
    summaryAmount: (cart && cart.summary && cart.summary.amount) || '0.00',
    address: address || null
  }
}

function buildCartSummaryState(cart) {
  return {
    cartItems: (cart && cart.items) || [],
    summaryCount: Number((cart && cart.summary && cart.summary.count) || 0),
    summaryAmount: (cart && cart.summary && cart.summary.amount) || '0.00'
  }
}

function normalizeQuantity(quantity) {
  return Math.max(Number(quantity), 0)
}

function shouldSkipQuantityChange(id, quantity) {
  return !id || Number.isNaN(quantity)
}

function buildCreateOrderPayload(cartItems, address) {
  return {
    items: (cartItems || []).map(item => ({
      productId: item.id,
      quantity: item.quantity
    })),
    address: {
      receiverName: address.receiverName,
      receiverPhone: address.receiverPhone,
      province: address.province,
      city: address.city,
      district: address.district,
      detailAddress: address.detailAddress
    },
    remark: ''
  }
}

module.exports = {
  buildPageState,
  createLoginState,
  createGuestState,
  createLoadingState,
  buildCartState,
  buildCartSummaryState,
  normalizeQuantity,
  shouldSkipQuantityChange,
  buildCreateOrderPayload
}
