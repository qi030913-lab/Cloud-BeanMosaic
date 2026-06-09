import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { deliverOrder, fetchOrderPage, fetchOrderTrend } from '../api/admin'
import {
  createDefaultOrderTrend,
  createDeliverPayload,
  createEmptyDeliverForm,
  createOrderTrendOption,
  fillDeliverForm,
  getOrderStatusTagType,
  getPayStatusTagType
} from '../lib/orderManagement'

async function validateDialog(dialogRef) {
  try {
    await dialogRef?.validate?.()
    return true
  } catch {
    return false
  }
}

export function useOrderManagement(route) {
  const loading = ref(false)
  const delivering = ref(false)
  const detailDialogVisible = ref(false)
  const deliverDialogVisible = ref(false)
  const pageNum = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const tableData = ref([])
  const currentOrder = ref(null)
  const trendData = ref(createDefaultOrderTrend())

  const filters = reactive({
    keyword: typeof route.query.keyword === 'string' ? route.query.keyword : '',
    payStatus: '',
    orderStatus: ''
  })

  const deliverForm = reactive(createEmptyDeliverForm())
  const statusTrendOption = computed(() => createOrderTrendOption(trendData.value))

  async function loadTrend() {
    try {
      trendData.value = await fetchOrderTrend()
    } catch (error) {
      ElMessage.error(error.message || '订单趋势加载失败')
    }
  }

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

  function initialize() {
    loadTrend()
    loadOrders()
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

  function showOrderDetail(row) {
    currentOrder.value = row
    detailDialogVisible.value = true
  }

  function openDeliverDialog(row) {
    fillDeliverForm(deliverForm, row)
    deliverDialogVisible.value = true
  }

  async function submitDeliver(dialogRef) {
    const valid = await validateDialog(dialogRef)
    if (!valid) {
      return
    }

    delivering.value = true

    try {
      await deliverOrder(createDeliverPayload(deliverForm))
      ElMessage.success('发货成功')
      deliverDialogVisible.value = false
      await loadOrders()
    } catch (error) {
      ElMessage.error(error.message || '发货失败')
    } finally {
      delivering.value = false
    }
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
    delivering,
    detailDialogVisible,
    deliverDialogVisible,
    pageNum,
    pageSize,
    total,
    tableData,
    currentOrder,
    filters,
    deliverForm,
    statusTrendOption,
    orderStatusTag: getOrderStatusTagType,
    payStatusTag: getPayStatusTagType,
    initialize,
    loadOrders,
    handleSearch,
    handlePageChange,
    handleSizeChange,
    showOrderDetail,
    openDeliverDialog,
    submitDeliver,
    copyOrderNo,
    copyAllVisibleOrderNos
  }
}
