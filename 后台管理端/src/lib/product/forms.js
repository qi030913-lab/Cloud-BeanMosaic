export function createEmptyProductForm() {
  return {
    id: '',
    categoryId: '',
    name: '',
    desc: '',
    detailImageUrl: '',
    detailContent: '',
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
    detailImageUrl: row?.detailImageUrl ?? '',
    detailContent: row?.detailContent ?? '',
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
