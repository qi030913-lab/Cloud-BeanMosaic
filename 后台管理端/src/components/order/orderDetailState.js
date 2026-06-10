export function createOrderDetailItems(order) {
  return [
    { label: '订单号', value: order.orderNo },
    { label: '用户', value: order.userName },
    { label: '手机号', value: order.phone },
    { label: '订单状态', value: order.orderStatus },
    { label: '支付状态', value: order.payStatus },
    { label: '下单时间', value: order.createdAt },
    { label: '商品信息', value: order.productSummary },
    { label: '收货地址', value: order.address },
    { label: '支付金额', value: `¥ ${order.amount}` }
  ]
}
