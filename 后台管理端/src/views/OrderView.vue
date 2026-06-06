<template>
  <div class="page-space">
    <div class="panel-card toolbar-card">
      <div>
        <h2 class="page-title">订单管理</h2>
        <p class="page-subtitle">订单查询、状态流转、趋势分析和履约跟进。</p>
      </div>
      <div class="toolbar-actions">
        <el-button @click="copyAllVisibleOrderNos">复制当前页订单号</el-button>
        <el-button type="primary" @click="loadOrders">刷新列表</el-button>
      </div>
    </div>

    <EChartCard
      title="订单状态趋势"
      subtitle="按日观察待支付、待发货、待收货和已完成订单变化"
      :option="statusTrendOption"
      height="360px"
    />

    <div class="panel-card table-card">
      <div class="filter-row">
        <el-input v-model="filters.keyword" placeholder="订单号 / 手机号 / 用户名" clearable @keyup.enter="handleSearch" />
        <el-select v-model="filters.payStatus" placeholder="支付状态" clearable>
          <el-option label="全部" value="" />
          <el-option label="已支付" value="已支付" />
          <el-option label="未支付" value="未支付" />
        </el-select>
        <el-select v-model="filters.orderStatus" placeholder="订单状态" clearable>
          <el-option label="全部" value="" />
          <el-option label="待支付" value="待支付" />
          <el-option label="待发货" value="待发货" />
          <el-option label="待收货" value="待收货" />
          <el-option label="已完成" value="已完成" />
          <el-option label="已关闭" value="已关闭" />
        </el-select>
        <el-button type="primary" @click="handleSearch">筛选</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" min-width="170" />
        <el-table-column prop="userName" label="用户" min-width="110" />
        <el-table-column prop="phone" label="手机号" min-width="140" />
        <el-table-column prop="productSummary" label="商品信息" min-width="220" show-overflow-tooltip />
        <el-table-column prop="amount" label="金额" width="100">
          <template #default="{ row }">¥ {{ row.amount }}</template>
        </el-table-column>
        <el-table-column prop="payStatus" label="支付状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.payStatus === '已支付' ? 'success' : 'warning'" effect="light">
              {{ row.payStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderStatus" label="订单状态" width="110">
          <template #default="{ row }">
            <el-tag :type="orderStatusTag(row.orderStatus)" effect="light">
              {{ row.orderStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" min-width="160" />
        <el-table-column label="操作" min-width="230" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showOrderDetail(row)">查看详情</el-button>
            <el-button link type="primary" :disabled="row.orderStatus !== '待发货'" @click="openDeliverDialog(row)">
              发货
            </el-button>
            <el-button link type="primary" @click="copyOrderNo(row)">复制订单号</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :current-page="pageNum"
          :page-size="pageSize"
          :page-sizes="[5, 10, 20]"
          :total="total"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </div>

    <el-dialog v-model="detailDialogVisible" title="订单详情" width="520px" destroy-on-close>
      <div v-if="currentOrder" class="detail-grid">
        <div><span>订单号：</span>{{ currentOrder.orderNo }}</div>
        <div><span>用户：</span>{{ currentOrder.userName }}</div>
        <div><span>手机号：</span>{{ currentOrder.phone }}</div>
        <div><span>订单状态：</span>{{ currentOrder.orderStatus }}</div>
        <div><span>支付状态：</span>{{ currentOrder.payStatus }}</div>
        <div><span>下单时间：</span>{{ currentOrder.createdAt }}</div>
        <div><span>商品信息：</span>{{ currentOrder.productSummary }}</div>
        <div><span>收货地址：</span>{{ currentOrder.address }}</div>
        <div><span>支付金额：</span>¥ {{ currentOrder.amount }}</div>
      </div>
    </el-dialog>

    <el-dialog v-model="deliverDialogVisible" title="订单发货" width="480px" destroy-on-close>
      <el-form ref="deliverFormRef" label-width="90px" :model="deliverForm" :rules="deliverRules">
        <el-form-item label="订单号">
          <div class="deliver-order">{{ deliverForm.orderNo }}</div>
        </el-form-item>
        <el-form-item label="物流公司" prop="logisticsCompany">
          <el-input v-model="deliverForm.logisticsCompany" placeholder="例如 顺丰速运" />
        </el-form-item>
        <el-form-item label="物流单号" prop="logisticsNo">
          <el-input v-model="deliverForm.logisticsNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="deliverDialogVisible = false">取消</el-button>
        <el-button :loading="delivering" type="primary" @click="submitDeliver">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute } from 'vue-router'
import EChartCard from '../components/EChartCard.vue'
import { deliverOrder, fetchOrderPage, fetchOrderTrend } from '../api/admin'

const route = useRoute()
const loading = ref(false)
const delivering = ref(false)
const detailDialogVisible = ref(false)
const deliverDialogVisible = ref(false)
const deliverFormRef = ref()
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])
const currentOrder = ref(null)
const trendData = ref({
  days: [],
  pendingPay: [],
  pendingShip: [],
  pendingReceive: [],
  completed: []
})

const filters = reactive({
  keyword: typeof route.query.keyword === 'string' ? route.query.keyword : '',
  payStatus: '',
  orderStatus: ''
})

const deliverForm = reactive({
  orderNo: '',
  logisticsCompany: '顺丰速运',
  logisticsNo: ''
})

const deliverRules = {
  logisticsCompany: [{ required: true, message: '请输入物流公司', trigger: 'blur' }],
  logisticsNo: [{ required: true, message: '请输入物流单号', trigger: 'blur' }]
}

const statusTrendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: {
    top: 0,
    textStyle: { color: '#667085' }
  },
  grid: { left: 24, right: 20, top: 46, bottom: 18, containLabel: true },
  xAxis: {
    type: 'category',
    data: trendData.value.days,
    axisLine: { show: false },
    axisTick: { show: false },
    axisLabel: { color: '#667085' }
  },
  yAxis: {
    type: 'value',
    axisLine: { show: false },
    axisTick: { show: false },
    axisLabel: { color: '#667085' },
    splitLine: { lineStyle: { color: '#edf2f7' } }
  },
  series: [
    {
      name: '待支付',
      type: 'line',
      smooth: true,
      data: trendData.value.pendingPay
    },
    {
      name: '待发货',
      type: 'line',
      smooth: true,
      data: trendData.value.pendingShip
    },
    {
      name: '待收货',
      type: 'line',
      smooth: true,
      data: trendData.value.pendingReceive
    },
    {
      name: '已完成',
      type: 'line',
      smooth: true,
      data: trendData.value.completed
    }
  ]
}))

function orderStatusTag(status) {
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
  deliverForm.orderNo = row.orderNo
  deliverForm.logisticsCompany = '顺丰速运'
  deliverForm.logisticsNo = ''
  deliverDialogVisible.value = true
}

async function submitDeliver() {
  try {
    await deliverFormRef.value?.validate()
  } catch {
    return
  }

  delivering.value = true

  try {
    await deliverOrder({
      orderNo: deliverForm.orderNo,
      logisticsCompany: deliverForm.logisticsCompany.trim(),
      logisticsNo: deliverForm.logisticsNo.trim()
    })
    ElMessage.success('发货成功')
    deliverDialogVisible.value = false
    loadOrders()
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

onMounted(() => {
  loadTrend()
  loadOrders()
})
</script>

<style scoped>
.page-space {
  display: grid;
  gap: 18px;
}

.toolbar-card,
.table-card {
  padding: 20px;
}

.toolbar-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.toolbar-actions {
  display: flex;
  gap: 12px;
}

.filter-row {
  display: grid;
  grid-template-columns: 1.3fr 0.8fr 0.8fr auto;
  gap: 12px;
  margin-bottom: 18px;
}

.table-footer {
  margin-top: 18px;
  display: flex;
  justify-content: flex-end;
}

.detail-grid {
  display: grid;
  gap: 12px;
  line-height: 1.7;
  color: #475467;
}

.detail-grid span {
  color: #172033;
  font-weight: 600;
}

.deliver-order {
  font-weight: 600;
  color: #172033;
}

@media (max-width: 1100px) {
  .toolbar-card {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-row {
    grid-template-columns: 1fr;
  }
}
</style>
