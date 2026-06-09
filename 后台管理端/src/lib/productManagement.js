export const productStatusFilterOptions = [
  { label: '全部状态', value: '' },
  { label: '上架中', value: '上架中' },
  { label: '库存预警', value: '库存预警' },
  { label: '已下架', value: '已下架' }
]

export const inventoryStatusFilterOptions = productStatusFilterOptions

export function getProductStatusTagType(status) {
  if (status === '上架中') {
    return 'success'
  }
  if (status === '库存预警') {
    return 'warning'
  }
  return 'info'
}

export function createEmptyProductForm() {
  return {
    id: '',
    categoryId: '',
    name: '',
    desc: '',
    price: '',
    stock: 0,
    sales: 0,
    tag: '',
    onSale: true
  }
}

export function createEmptyStockForm() {
  return {
    id: '',
    name: '',
    stock: 0
  }
}

export function fillProductForm(form, row) {
  Object.assign(form, {
    id: row?.id ?? '',
    categoryId: row?.categoryId ?? '',
    name: row?.name ?? '',
    desc: row?.desc ?? '',
    price: row?.price ?? '',
    stock: row?.stock ?? 0,
    sales: row?.sales ?? 0,
    tag: row?.tag ?? '',
    onSale: row?.onSale ?? true
  })
}

export function fillStockForm(form, row) {
  Object.assign(form, {
    id: row?.id ?? '',
    name: row?.name ?? '',
    stock: row?.stock ?? 0
  })
}

export function createProductSavePayload(form, categories) {
  const category = categories.find(item => item.id === form.categoryId)

  return {
    id: form.id || undefined,
    categoryId: form.categoryId,
    category: category?.name || '',
    name: form.name.trim(),
    desc: form.desc.trim(),
    price: Number(form.price).toFixed(2),
    stock: Number(form.stock),
    sales: Number(form.sales),
    tag: form.tag.trim(),
    onSale: Boolean(form.onSale)
  }
}

export function createStockUpdatePayload(form) {
  return {
    id: form.id,
    stock: Number(form.stock)
  }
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
