import { reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchOrderPage } from '../../api/admin'

export function useOrderList(route) {
  const loading = ref(false)
  const pageNum = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const tableData = ref([])

  const filters = reactive({
    keyword: typeof route.query.keyword === 'string' ? route.query.keyword : '',
    payStatus: '',
    orderStatus: ''
  })

  async function loadOrders() {
    loading.value = true

    try {
      const pageData = await fetchOrderPage({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: filters.keyword,
        payStatus: filters.payStatus,
        orderStatus: filters.orderStatus
      })

      tableData.value = pageData.list
      total.value = pageData.total
    } catch (error) {
      ElMessage.error(error.message || '订单数据加载失败')
    } finally {
      loading.value = false
    }
  }

  function handleSearch() {
    pageNum.value = 1
    loadOrders()
  }

  function handlePageChange(value) {
    pageNum.value = value
    loadOrders()
  }

  function handleSizeChange(value) {
    pageSize.value = value
    pageNum.value = 1
    loadOrders()
  }

  async function copyOrderNo(row) {
    try {
      await navigator.clipboard.writeText(row.orderNo)
      ElMessage.success('订单号已复制')
    } catch {
      ElMessage.warning(`订单号：${row.orderNo}`)
    }
  }

  async function copyAllVisibleOrderNos() {
    const content = tableData.value.map(item => item.orderNo).join('\n')

    if (!content) {
      ElMessage.warning('当前页没有订单可复制')
      return
    }

    try {
      await navigator.clipboard.writeText(content)
      ElMessage.success('当前页订单号已复制')
    } catch {
      ElMessage.warning('浏览器不支持自动复制')
    }
  }

  watch(
    () => route.query.keyword,
    keyword => {
      filters.keyword = typeof keyword === 'string' ? keyword : ''
      pageNum.value = 1
      loadOrders()
    }
  )

  return {
    loading,
    pageNum,
    pageSize,
    total,
    tableData,
    filters,
    loadOrders,
    handleSearch,
    handlePageChange,
    handleSizeChange,
    copyOrderNo,
    copyAllVisibleOrderNos
  }
}
