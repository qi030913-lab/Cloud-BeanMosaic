export function getProductStatusTagType(status) {
  if (status === '上架中') {
    return 'success'
  }
  if (status === '库存预警') {
    return 'warning'
  }
  return 'info'
}

export function getInventoryStatusText(row) {
  if (!row?.onSale) {
    return '已下架'
  }

  return Number(row.stock) <= 20 ? '库存预警' : '库存充足'
}

export function getInventoryStatusTagType(row) {
  if (!row?.onSale) {
    return 'info'
  }

  return Number(row.stock) <= 20 ? 'warning' : 'success'
}
