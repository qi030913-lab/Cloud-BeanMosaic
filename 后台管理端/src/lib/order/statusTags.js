export function getOrderStatusTagType(status) {
  if (status === '已完成') {
    return 'success'
  }
  if (status === '待支付') {
    return 'warning'
  }
  if (status === '已关闭') {
    return 'info'
  }
  return 'primary'
}

export function getPayStatusTagType(status) {
  return status === '已支付' ? 'success' : 'warning'
}
