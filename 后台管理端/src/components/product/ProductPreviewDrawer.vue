<template>
  <el-drawer
    :model-value="visible"
    title="商品详情预览"
    size="520px"
    destroy-on-close
    @update:model-value="updateVisible"
  >
    <div v-if="product" class="preview-layout">
      <div class="preview-hero">
        <img v-if="product.detailImageUrl" :src="product.detailImageUrl" :alt="product.name" class="preview-image" />
        <div v-else class="preview-image preview-image-empty">暂无详情图</div>
      </div>

      <div class="preview-body">
        <div class="preview-head">
          <h3 class="preview-title">{{ product.name }}</h3>
          <el-tag effect="light">{{ product.tag }}</el-tag>
        </div>

        <div class="preview-price">¥ {{ product.price }}</div>

        <div class="preview-meta">
          <span>{{ product.category }}</span>
          <span>库存 {{ product.stock }}</span>
          <span>销量 {{ product.sales }}</span>
          <span>{{ product.status }}</span>
        </div>

        <div class="preview-section">
          <div class="preview-label">商品简介</div>
          <div class="preview-copy">{{ product.desc || '暂无简介' }}</div>
        </div>

        <div class="preview-section">
          <div class="preview-label">详情内容</div>
          <div class="preview-copy preview-copy-detail">{{ product.detailContent || '暂无详情内容' }}</div>
        </div>
      </div>
    </div>
  </el-drawer>
</template>

<script setup>
import { useDialogVisibility } from '../../composables/useDialogVisibility'

defineProps({
  visible: {
    type: Boolean,
    required: true
  },
  product: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:visible'])
const { updateVisible } = useDialogVisibility(emit)
</script>

<style scoped>
.preview-layout {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.preview-hero {
  border-radius: 12px;
  overflow: hidden;
  background: #f8fafc;
  box-shadow: inset 0 0 0 1px rgba(15, 23, 42, 0.08);
}

.preview-image {
  display: block;
  width: 100%;
  height: 260px;
  object-fit: cover;
}

.preview-image-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #98a2b3;
  font-size: 14px;
  font-weight: 600;
  background: linear-gradient(135deg, #f8fafc, #eef2ff);
}

.preview-body {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.preview-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.preview-title {
  margin: 0;
  font-size: 24px;
  line-height: 1.4;
  font-weight: 700;
  color: #182230;
}

.preview-price {
  color: #ef4444;
  font-size: 32px;
  font-weight: 800;
  line-height: 1;
}

.preview-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 16px;
  color: #667085;
  font-size: 14px;
}

.preview-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.preview-label {
  font-size: 14px;
  font-weight: 700;
  color: #182230;
}

.preview-copy {
  color: #344054;
  font-size: 14px;
  line-height: 1.8;
}

.preview-copy-detail {
  white-space: pre-line;
}
</style>
