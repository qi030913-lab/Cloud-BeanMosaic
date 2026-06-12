import { get, post } from './http.js'

export function login(payload) {
  return post('/api/admin/auth/login', payload)
}

export function fetchCategories() {
  return get('/api/admin/category/list')
}

export function fetchDashboardSummary() {
  return get('/api/admin/dashboard/summary')
}

export function fetchDashboardOrderTrend() {
  return get('/api/admin/dashboard/order-trend')
}

export function fetchDashboardSalesTrend() {
  return get('/api/admin/dashboard/sales-trend')
}

export function fetchSourceDistribution() {
  return get('/api/admin/dashboard/source-distribution')
}

export function fetchCategoryRanking() {
  return get('/api/admin/dashboard/category-ranking')
}

export function fetchInventoryWarning() {
  return get('/api/admin/dashboard/inventory-warning')
}

export function fetchFulfillmentFunnel() {
  return get('/api/admin/dashboard/fulfillment-funnel')
}

export function fetchTodoList() {
  return get('/api/admin/dashboard/todo-list')
}

export function fetchProductPage(params) {
  return get('/api/admin/product/page', params)
}

export function saveProduct(payload) {
  return post('/api/admin/product/save', payload)
}

export function updateProductStatus(payload) {
  return post('/api/admin/product/status', payload)
}

export function updateProductStock(payload) {
  return post('/api/admin/product/stock/update', payload)
}

export function fetchOrderPage(params) {
  return get('/api/admin/order/page', params)
}

export function fetchOrderTrend() {
  return get('/api/admin/order/trend')
}

export function deliverOrder(payload) {
  return post('/api/admin/order/deliver', payload)
}

export function fetchUserPage(params) {
  return get('/api/admin/user/page', params)
}

export function fetchSupportConversations(params) {
  return get('/api/admin/support/conversation/list', params)
}

export function fetchSupportMessages(params) {
  return get('/api/admin/support/message/list', params)
}

export function sendSupportMessage(payload) {
  return post('/api/admin/support/message/send', payload)
}

export function updateSupportConversationStatus(payload) {
  return post('/api/admin/support/conversation/status', payload)
}
