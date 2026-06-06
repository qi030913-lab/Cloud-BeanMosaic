<template>
  <div class="page-space">
    <div class="panel-card toolbar-card">
      <div>
        <h2 class="page-title">订单管理</h2>
        <p class="page-subtitle">订单查询、状态流转、订单趋势分析和履约跟进。</p>
      </div>
      <div class="toolbar-actions">
        <el-button>导出订单</el-button>
        <el-button type="primary">批量发货</el-button>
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
        <el-input placeholder="订单号 / 手机号 / 用户名" clearable />
        <el-select placeholder="支付状态">
          <el-option label="全部" value="all" />
          <el-option label="已支付" value="paid" />
          <el-option label="未支付" value="unpaid" />
        </el-select>
        <el-select placeholder="订单状态">
          <el-option label="全部" value="all" />
          <el-option label="待支付" value="pending" />
          <el-option label="待发货" value="ship" />
          <el-option label="待收货" value="receive" />
          <el-option label="已完成" value="done" />
        </el-select>
        <el-button type="primary">筛选</el-button>
      </div>

      <el-table :data="orderTableData" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" min-width="170" />
        <el-table-column prop="userName" label="用户" min-width="120" />
        <el-table-column prop="phone" label="手机号" min-width="140" />
        <el-table-column prop="productSummary" label="商品信息" min-width="220" />
        <el-table-column prop="amount" label="金额" min-width="100">
          <template #default="{ row }">¥ {{ row.amount }}</template>
        </el-table-column>
        <el-table-column prop="payStatus" label="支付状态" min-width="110">
          <template #default="{ row }">
            <el-tag :type="row.payStatus === '已支付' ? 'success' : 'warning'" effect="light">
              {{ row.payStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderStatus" label="订单状态" min-width="110">
          <template #default="{ row }">
            <el-tag
              :type="
                row.orderStatus === '已完成'
                  ? 'success'
                  : row.orderStatus === '待支付'
                    ? 'warning'
                    : 'primary'
              "
              effect="light"
            >
              {{ row.orderStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="220">
          <template #default>
            <el-button link type="primary">查看详情</el-button>
            <el-button link type="primary">发货</el-button>
            <el-button link type="primary">打印面单</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import EChartCard from '../components/EChartCard.vue'
import { orderStatusTrend, orderTableData, orderTrendRange } from '../mock/orders'

const statusTrendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: {
    top: 0,
    textStyle: { color: '#667085' }
  },
  grid: { left: 24, right: 20, top: 46, bottom: 18, containLabel: true },
  xAxis: {
    type: 'category',
    data: orderTrendRange,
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
      data: orderStatusTrend.pendingPay
    },
    {
      name: '待发货',
      type: 'line',
      smooth: true,
      data: orderStatusTrend.pendingShip
    },
    {
      name: '待收货',
      type: 'line',
      smooth: true,
      data: orderStatusTrend.pendingReceive
    },
    {
      name: '已完成',
      type: 'line',
      smooth: true,
      data: orderStatusTrend.completed
    }
  ]
}))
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
