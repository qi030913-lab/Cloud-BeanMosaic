<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    width="640px"
    destroy-on-close
    @update:model-value="updateVisible"
  >
    <el-form ref="formRef" label-width="90px" :model="form" :rules="productRules">
      <el-form-item label="分类" prop="categoryId">
        <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
          <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="商品名称" prop="name">
        <el-input v-model="form.name" maxlength="60" show-word-limit />
      </el-form-item>
      <el-form-item label="商品描述" prop="desc">
        <el-input v-model="form.desc" type="textarea" :rows="3" maxlength="200" show-word-limit />
      </el-form-item>
      <el-form-item label="详情图片" prop="detailImageUrl">
        <el-input v-model="form.detailImageUrl" placeholder="请输入商品详情图片 URL" />
      </el-form-item>
      <el-form-item label="图片预览">
        <div class="image-preview-card">
          <img
            v-if="form.detailImageUrl && !imageLoadFailed"
            :src="form.detailImageUrl"
            :alt="form.name || '商品详情图预览'"
            class="image-preview"
            @error="imageLoadFailed = true"
            @load="imageLoadFailed = false"
          />
          <div v-else class="image-preview image-preview-empty">
            {{ form.detailImageUrl ? '图片加载失败' : '填写图片 URL 后在这里预览' }}
          </div>
        </div>
      </el-form-item>
      <el-form-item label="详情内容" prop="detailContent">
        <el-input v-model="form.detailContent" type="textarea" :rows="5" maxlength="1800" show-word-limit />
      </el-form-item>
      <div class="form-grid">
        <el-form-item label="售价" prop="price">
          <el-input v-model="form.price" placeholder="例如 32.00" />
        </el-form-item>
        <el-form-item label="标签" prop="tag">
          <el-input v-model="form.tag" maxlength="20" />
        </el-form-item>
      </div>
      <div class="form-grid">
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" :step="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="销量" prop="sales">
          <el-input-number v-model="form.sales" :min="0" :step="1" style="width: 100%" />
        </el-form-item>
      </div>
      <el-form-item label="上架状态" prop="onSale">
        <el-switch v-model="form.onSale" inline-prompt active-text="上架" inactive-text="下架" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button :loading="saving" type="primary" @click="$emit('submit')">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useDialogFormExpose } from '../../composables/useDialogFormExpose'
import { useDialogVisibility } from '../../composables/useDialogVisibility'
import { productRules } from './productEditorRules'

const props = defineProps({
  visible: {
    type: Boolean,
    required: true
  },
  title: {
    type: String,
    required: true
  },
  form: {
    type: Object,
    required: true
  },
  categories: {
    type: Array,
    required: true
  },
  saving: {
    type: Boolean,
    required: true
  }
})

const emit = defineEmits(['update:visible', 'submit'])
const imageLoadFailed = ref(false)

const { formRef, validate } = useDialogFormExpose()
const { closeDialog, updateVisible } = useDialogVisibility(emit)

watch(
  () => props.form.detailImageUrl,
  () => {
    imageLoadFailed.value = false
  }
)

defineExpose({ validate })
</script>

<style scoped>
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.image-preview-card {
  width: 100%;
  max-width: 280px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: inset 0 0 0 1px rgba(15, 23, 42, 0.08);
  background: #f8fafc;
}

.image-preview {
  display: flex;
  width: 100%;
  height: 180px;
  object-fit: cover;
}

.image-preview-empty {
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  color: #98a2b3;
  font-size: 13px;
  font-weight: 600;
  text-align: center;
  background: linear-gradient(135deg, #f8fafc, #eef2ff);
}

@media (max-width: 1100px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
