<template>
  <el-dialog
    :model-value="visible"
    title="订单发货"
    width="480px"
    destroy-on-close
    @update:model-value="updateVisible"
  >
    <el-form ref="formRef" label-width="90px" :model="form" :rules="deliverRules">
      <el-form-item label="订单号">
        <div class="deliver-order">{{ form.orderNo }}</div>
      </el-form-item>
      <el-form-item label="物流公司" prop="logisticsCompany">
        <el-input v-model="form.logisticsCompany" placeholder="例如 顺丰速运" />
      </el-form-item>
      <el-form-item label="物流单号" prop="logisticsNo">
        <el-input v-model="form.logisticsNo" placeholder="请输入物流单号" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button :loading="delivering" type="primary" @click="$emit('submit')">确认发货</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { useDialogFormExpose } from '../../composables/useDialogFormExpose'
import { useDialogVisibility } from '../../composables/useDialogVisibility'

const deliverRules = {
  logisticsCompany: [{ required: true, message: '请输入物流公司', trigger: 'blur' }],
  logisticsNo: [{ required: true, message: '请输入物流单号', trigger: 'blur' }]
}

defineProps({
  visible: {
    type: Boolean,
    required: true
  },
  form: {
    type: Object,
    required: true
  },
  delivering: {
    type: Boolean,
    required: true
  }
})

const emit = defineEmits(['update:visible', 'submit'])

const { formRef, validate } = useDialogFormExpose()
const { closeDialog, updateVisible } = useDialogVisibility(emit)

defineExpose({ validate })
</script>

<style scoped>
.deliver-order {
  font-weight: 600;
  color: #172033;
}
</style>
