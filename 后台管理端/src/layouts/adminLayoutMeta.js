import { Box, ChatDotRound, DataLine, Goods, List, User } from '@element-plus/icons-vue'

export const adminMenuItems = [
  { index: '/admin/dashboard', label: '首页看板', icon: DataLine },
  { index: '/admin/products', label: '商品管理', icon: Goods },
  { index: '/admin/inventory', label: '库存管理', icon: Box },
  { index: '/admin/orders', label: '订单管理', icon: List },
  { index: '/admin/users', label: '用户管理', icon: User },
  { index: '/admin/support', label: '在线客服', icon: ChatDotRound }
]
