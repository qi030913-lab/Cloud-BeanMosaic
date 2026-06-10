<template>
  <div :ref="setScroller" v-loading="loading" class="message-stream">
    <div v-if="!loading && !messages.length" class="message-empty">
      {{ supportMessageEmptyText }}
    </div>

    <SupportMessageItem
      v-for="message in messages"
      :key="message.id"
      :message="message"
      :user-avatar-text="userAvatarText"
    />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import SupportMessageItem from './SupportMessageItem.vue'
import { getSupportMessageAvatarText, supportMessageEmptyText } from './supportMessageStreamState'

const props = defineProps({
  conversation: {
    type: Object,
    required: true
  },
  messages: {
    type: Array,
    required: true
  },
  loading: {
    type: Boolean,
    required: true
  },
  setScroller: {
    type: Function,
    required: true
  }
})

const userAvatarText = computed(() => getSupportMessageAvatarText(props.conversation))
</script>

<style scoped>
.message-stream {
  flex: 1;
  min-height: 360px;
  overflow-y: auto;
  padding: 28px 24px;
}

.message-empty {
  margin: 80px auto;
  color: #98a2b3;
  text-align: center;
}
</style>
