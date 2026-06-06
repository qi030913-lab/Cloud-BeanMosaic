const categories = [
  { id: 'must', name: '必选商品', desc: '新手推荐' },
  { id: 'tools', name: '豆针工具', desc: '辅助工具' },
  { id: 'sorted', name: '已收纳拼豆', desc: '即拿即用' },
  { id: 'unsorted', name: '未收纳拼豆', desc: '补货常用' },
  { id: 'labels', name: '纯豆+色号贴', desc: '单色补充' },
  { id: 'tones', name: '9大色系补装', desc: '热门色卡' },
  { id: 'special', name: '黑白透肤补装', desc: '特殊色系' }
]

const goodsMap = {
  must: [
    { id: 'must-1', name: 'B色系补装（32包）', desc: '基础配色覆盖高，适合补库存', stock: 128, sales: 316, price: '32.00', tag: '热销组合' },
    { id: 'must-2', name: 'C色系补装（29包）', desc: '常用冷色系，新手搭配更轻松', stock: 76, sales: 188, price: '29.00', tag: '新手友好' },
    { id: 'must-3', name: 'D色系补装（26包）', desc: '深色系集中补充，适合细节阴影', stock: 53, sales: 146, price: '26.00', tag: '活动推荐' },
    { id: 'must-4', name: 'E色系补装（24包）', desc: '粉紫色系常用套组，少女系作品高频', stock: 31, sales: 94, price: '24.00', tag: '粉系热卖' }
  ],
  tools: [
    { id: 'tool-1', name: '豆针基础装', desc: '常规点豆工具，一套可长期使用', stock: 68, sales: 520, price: '6.50', tag: '工具' },
    { id: 'tool-2', name: '镊子精细装', desc: '适合精细挪豆与局部修正', stock: 42, sales: 204, price: '8.80', tag: '细节必备' }
  ],
  sorted: [
    { id: 'sorted-1', name: '已收纳暖色拼豆套装', desc: '按色号分装完成，拿到即可直接创作', stock: 25, sales: 60, price: '45.00', tag: '收纳完成' }
  ],
  unsorted: [
    { id: 'unsorted-1', name: '未收纳基础拼豆混装', desc: '适合一次性补货，性价比高', stock: 56, sales: 121, price: '28.00', tag: '补货装' }
  ],
  labels: [
    { id: 'labels-1', name: '纯豆+色号贴基础包', desc: '单色补充，适合色号管理', stock: 84, sales: 278, price: '18.00', tag: '常备' }
  ],
  tones: [
    { id: 'tones-1', name: '9大色系综合补装', desc: '覆盖高频创作场景，适合做主力库存', stock: 46, sales: 154, price: '69.00', tag: '高复购' }
  ],
  special: [
    { id: 'special-1', name: '黑白透肤色补装', desc: '用于人物高光、肤色和边缘勾勒', stock: 22, sales: 78, price: '21.00', tag: '特殊色' }
  ]
}

const seedOrders = [
  {
    id: '202606060001',
    status: '待支付',
    amount: 48.0,
    createdAt: '2026-06-06 21:20',
    receiver: '张三',
    address: '上海市浦东新区张江高科技园区 XX 路 88 号',
    items: [
      { name: 'B色系补装（32包）', quantity: 1 },
      { name: '豆针基础装', quantity: 2 }
    ]
  },
  {
    id: '202606050087',
    status: '待收货',
    amount: 58.0,
    createdAt: '2026-06-05 16:42',
    receiver: '李四',
    address: '上海市杨浦区国定东路 200 号',
    items: [
      { name: 'C色系补装（29包）', quantity: 2 }
    ]
  },
  {
    id: '202606040041',
    status: '已完成',
    amount: 18.0,
    createdAt: '2026-06-04 11:05',
    receiver: '王五',
    address: '上海市徐汇区桂平路 66 号',
    items: [
      { name: '纯豆+色号贴基础包', quantity: 1 }
    ]
  }
]

const mineMenus = [
  { key: 'orders', label: '我的订单' },
  { key: 'address', label: '收货地址' },
  { key: 'service', label: '售后帮助' },
  { key: 'support', label: '联系客服' }
]

module.exports = {
  categories,
  goodsMap,
  seedOrders,
  mineMenus
}
