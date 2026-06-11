export const productRules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  desc: [{ required: true, message: '请输入商品描述', trigger: 'blur' }],
  detailImageUrl: [
    { required: true, message: '请输入详情图片地址', trigger: 'blur' },
    { type: 'url', message: '详情图片地址格式不正确', trigger: 'blur' }
  ],
  detailContent: [{ required: true, message: '请输入详情内容', trigger: 'blur' }],
  price: [
    { required: true, message: '请输入售价', trigger: 'blur' },
    { pattern: /^\d+(\.\d{1,2})?$/, message: '售价格式应为数字，最多两位小数', trigger: 'blur' }
  ],
  stock: [{ required: true, message: '请输入库存', trigger: 'change' }],
  sales: [{ required: true, message: '请输入销量', trigger: 'change' }],
  tag: [{ required: true, message: '请输入标签', trigger: 'blur' }]
}
