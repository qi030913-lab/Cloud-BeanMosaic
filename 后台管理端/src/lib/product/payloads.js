export function createProductSavePayload(form, categories) {
  const category = categories.find(item => item.id === form.categoryId)

  return {
    id: form.id || undefined,
    categoryId: form.categoryId,
    category: category?.name || '',
    name: form.name.trim(),
    desc: form.desc.trim(),
    detailImageUrl: form.detailImageUrl.trim(),
    detailContent: form.detailContent.trim(),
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
