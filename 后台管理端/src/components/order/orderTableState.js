import { getOrderStatusTagType, getPayStatusTagType } from '../../lib/orderManagement.js'

export function getOrderTableStatusTagType(status) {
  return getOrderStatusTagType(status)
}

export function getOrderTablePayStatusTagType(status) {
  return getPayStatusTagType(status)
}

export function canDeliverOrder(row) {
  return row.orderStatus === '待发货'
}
