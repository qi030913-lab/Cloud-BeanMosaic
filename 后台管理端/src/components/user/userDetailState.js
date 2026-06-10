export function createUserDetailItems(user) {
  return [
    { label: '用户昵称', value: user.nickname },
    { label: '手机号', value: user.phone },
    { label: '城市', value: user.city },
    { label: '订单数', value: user.orderCount },
    { label: '用户标签', value: user.level }
  ]
}
