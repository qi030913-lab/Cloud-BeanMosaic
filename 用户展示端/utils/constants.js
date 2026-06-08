const mineMenus = [
  { key: 'orders', label: '我的订单' },
  { key: 'address', label: '收货地址' },
  { key: 'service', label: '售后帮助' },
  { key: 'support', label: '联系客服' }
]

const authReasons = {
  addCart: '登录后即可把喜欢的商品加入购物车。',
  cart: '登录后可查看并同步你的购物车。',
  guest: '登录后可同步购物车、订单状态和默认地址。',
  order: '登录后可查看订单、发起支付和确认收货。',
  address: '登录后可管理默认收货地址。',
  support: '登录后可联系在线客服并查看历史消息。',
  profile: '登录后可查看会员信息和专属服务。'
}

module.exports = {
  mineMenus,
  authReasons
}
