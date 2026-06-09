<template>
  <div class="panel-card table-card">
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
          <el-tag :type="payStatusTag(row.payStatus)" effect="light">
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
          <el-button link type="primary" @click="$emit('show-detail', row)">查看详情</el-button>
          <el-button
            link
            type="primary"
            :disabled="row.orderStatus !== '待发货'"
            @click="$emit('open-deliver', row)"
          >
            发货
          </el-button>
          <el-button link type="primary" @click="$emit('copy-order-no', row)">复制订单号</el-button>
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
        @current-change="value => $emit('page-change', value)"
        @size-change="value => $emit('size-change', value)"
      />
    </div>
  </div>
</template>

<script setup>
import { getOrderStatusTagType, getPayStatusTagType } from '../../lib/orderManagement'

defineProps({
  loading: {
    type: Boolean,
    required: true
  },
  tableData: {
    type: Array,
    required: true
  },
  pageNum: {
    type: Number,
    required: true
  },
  pageSize: {
    type: Number,
    required: true
  },
  total: {
    type: Number,
    required: true
  }
})

defineEmits(['show-detail', 'open-deliver', 'copy-order-no', 'page-change', 'size-change'])

const orderStatusTag = getOrderStatusTagType
const payStatusTag = getPayStatusTagType
</script>

<style scoped>
.table-card {
  padding: 20px;
}

.table-footer {
  margin-top: 18px;
  display: flex;
  justify-content: flex-end;
}
</style>
