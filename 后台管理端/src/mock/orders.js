export const orderTrendRange = ['05-31', '06-01', '06-02', '06-03', '06-04', '06-05', '06-06']

export const orderStatusTrend = {
  pendingPay: [12, 9, 15, 8, 10, 11, 14],
  pendingShip: [24, 28, 22, 31, 27, 29, 26],
  pendingReceive: [18, 21, 24, 22, 26, 23, 25],
  completed: [82, 95, 88, 102, 106, 118, 127]
}

export const orderTableData = [
  {
    orderNo: '202606060001',
    userName: '张三',
    phone: '13800001234',
    productSummary: 'B色系补装（32包） x1',
    amount: '32.00',
    payStatus: '已支付',
    orderStatus: '待发货'
  },
  {
    orderNo: '202606060002',
    userName: '李四',
    phone: '13900005555',
    productSummary: 'C色系补装（29包） x2',
    amount: '58.00',
    payStatus: '已支付',
    orderStatus: '待收货'
  },
  {
    orderNo: '202606060003',
    userName: '王五',
    phone: '13712344321',
    productSummary: '纯豆+色号贴基础包 x1',
    amount: '18.00',
    payStatus: '未支付',
    orderStatus: '待支付'
  },
  {
    orderNo: '202606060004',
    userName: '赵六',
    phone: '13699887766',
    productSummary: '9大色系综合补装 x1',
    amount: '69.00',
    payStatus: '已支付',
    orderStatus: '已完成'
  }
]
