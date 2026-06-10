export function createEmptyDeliverForm() {
  return {
    orderNo: '',
    logisticsCompany: '顺丰速运',
    logisticsNo: ''
  }
}

export function fillDeliverForm(form, row) {
  Object.assign(form, {
    orderNo: row?.orderNo ?? '',
    logisticsCompany: '顺丰速运',
    logisticsNo: ''
  })
}

export function createDeliverPayload(form) {
  return {
    orderNo: form.orderNo,
    logisticsCompany: form.logisticsCompany.trim(),
    logisticsNo: form.logisticsNo.trim()
  }
}
