const { request } = require('./request')

function get(url, data) {
  return request({
    url,
    method: 'GET',
    data
  })
}

function post(url, data) {
  return request({
    url,
    method: 'POST',
    data
  })
}

function login(data) {
  return post('/api/mini/auth/login', data)
}

function listCategories() {
  return get('/api/mini/category/list')
}

function listProducts(params) {
  return get('/api/mini/product/list', params)
}

function getProductDetail(params) {
  return get('/api/mini/product/detail', params)
}

function getCart() {
  return get('/api/mini/cart/list')
}

function addCart(data) {
  return post('/api/mini/cart/add', data)
}

function updateCart(data) {
  return post('/api/mini/cart/update', data)
}

function getDefaultAddress() {
  return get('/api/mini/address/default')
}

function saveAddress(data) {
  return post('/api/mini/address/save', data)
}

function createOrder(data) {
  return post('/api/mini/order/create', data)
}

function listOrders(params) {
  return get('/api/mini/order/list', params)
}

function updateOrderStatus(data) {
  return post('/api/mini/order/status', data)
}

function unifiedOrder(data) {
  return post('/api/mini/pay/unifiedOrder', data)
}

function getSupportConversation() {
  return get('/api/mini/support/conversation')
}

function getSupportConversationDetail(params) {
  return get('/api/mini/support/conversation/detail', params)
}

function listSupportMessages(params) {
  return get('/api/mini/support/message/list', params)
}

function sendSupportMessage(data) {
  return post('/api/mini/support/message/send', data)
}

function closeSupportConversation(data) {
  return post('/api/mini/support/conversation/close', data)
}

module.exports = {
  login,
  listCategories,
  listProducts,
  getProductDetail,
  getCart,
  addCart,
  updateCart,
  getDefaultAddress,
  saveAddress,
  createOrder,
  listOrders,
  updateOrderStatus,
  unifiedOrder,
  getSupportConversation,
  getSupportConversationDetail,
  listSupportMessages,
  sendSupportMessage,
  closeSupportConversation
}
