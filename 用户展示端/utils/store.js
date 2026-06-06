const { seedOrders } = require('./mock')

const CART_KEY = 'pearl_cart'
const ORDER_KEY = 'pearl_orders'
const ADDRESS_KEY = 'pearl_default_address'

const defaultAddress = {
  receiverName: '张三',
  receiverPhone: '13800001234',
  province: '上海市',
  city: '上海市',
  district: '浦东新区',
  detailAddress: '张江高科技园区 XX 路 88 号 5 楼',
  isDefault: true
}

function clone(data) {
  return JSON.parse(JSON.stringify(data))
}

function getCartItems() {
  return wx.getStorageSync(CART_KEY) || []
}

function setCartItems(items) {
  wx.setStorageSync(CART_KEY, items)
}

function addCartProduct(product) {
  const items = getCartItems()
  const existing = items.find(item => item.id === product.id)

  if (existing) {
    existing.quantity += 1
  } else {
    items.push({
      ...product,
      quantity: 1
    })
  }

  setCartItems(items)
}

function updateCartQuantity(id, quantity) {
  const nextItems = getCartItems()
    .map(item => {
      if (item.id === id) {
        return {
          ...item,
          quantity
        }
      }

      return item
    })
    .filter(item => item.quantity > 0)

  setCartItems(nextItems)
}

function getCartSummary() {
  const items = getCartItems()

  return items.reduce((summary, item) => {
    summary.count += item.quantity
    summary.amount += Number(item.price) * item.quantity
    return summary
  }, { count: 0, amount: 0 })
}

function clearCart() {
  setCartItems([])
}

function getOrders() {
  const orders = wx.getStorageSync(ORDER_KEY)

  if (orders && orders.length) {
    return orders
  }

  const seeded = clone(seedOrders)
  wx.setStorageSync(ORDER_KEY, seeded)
  return seeded
}

function setOrders(orders) {
  wx.setStorageSync(ORDER_KEY, orders)
}

function createOrderFromCart(address) {
  const cartItems = getCartItems()

  if (!cartItems.length) {
    return null
  }

  const amount = cartItems.reduce((total, item) => total + Number(item.price) * item.quantity, 0)
  const order = {
    id: `${Date.now()}`,
    status: '待支付',
    amount: Number(amount.toFixed(2)),
    createdAt: formatDate(new Date()),
    receiver: address.receiverName,
    address: `${address.province}${address.city}${address.district}${address.detailAddress}`,
    items: cartItems.map(item => ({
      name: item.name,
      quantity: item.quantity
    }))
  }

  const orders = getOrders()
  orders.unshift(order)
  setOrders(orders)
  clearCart()

  return order
}

function updateOrderStatus(id, status) {
  const nextOrders = getOrders().map(order => {
    if (order.id === id) {
      return {
        ...order,
        status
      }
    }

    return order
  })

  setOrders(nextOrders)
}

function getDefaultAddress() {
  return wx.getStorageSync(ADDRESS_KEY) || clone(defaultAddress)
}

function saveDefaultAddress(address) {
  wx.setStorageSync(ADDRESS_KEY, {
    ...address,
    isDefault: true
  })
}

function formatDate(date) {
  const year = date.getFullYear()
  const month = `${date.getMonth() + 1}`.padStart(2, '0')
  const day = `${date.getDate()}`.padStart(2, '0')
  const hours = `${date.getHours()}`.padStart(2, '0')
  const minutes = `${date.getMinutes()}`.padStart(2, '0')

  return `${year}-${month}-${day} ${hours}:${minutes}`
}

module.exports = {
  getCartItems,
  addCartProduct,
  updateCartQuantity,
  getCartSummary,
  clearCart,
  getOrders,
  createOrderFromCart,
  updateOrderStatus,
  getDefaultAddress,
  saveDefaultAddress
}
