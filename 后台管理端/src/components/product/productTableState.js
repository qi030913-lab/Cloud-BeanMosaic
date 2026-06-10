import { getProductStatusTagType } from '../../lib/productManagement.js'

export function getProductTableStatusTagType(status) {
  return getProductStatusTagType(status)
}

export function getProductSaleActionText(row) {
  return row.onSale ? '下架' : '上架'
}
