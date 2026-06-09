<template>
  <section class="chat-panel panel-card">
    <template v-if="conversation">
      <SupportChatHeader :conversation="conversation" @status-change="$emit('status-change', $event)" />

      <SupportMessageStream
        :conversation="conversation"
        :messages="messages"
        :loading="loading"
        :set-scroller="setMessageScroller"
      />

      <SupportChatComposer
        :draft="draft"
        :sending="sending"
        :conversation-status="conversation.status"
        @update:draft="$emit('update:draft', $event)"
        @send="$emit('send')"
      />
    </template>

    <SupportChatPlaceholder v-else />
  </section>
</template>

<script setup>
import SupportChatComposer from './SupportChatComposer.vue'
import SupportChatHeader from './SupportChatHeader.vue'
import SupportChatPlaceholder from './SupportChatPlaceholder.vue'
import SupportMessageStream from './SupportMessageStream.vue'

defineProps({
  conversation: {
    type: Object,
    default: null
  },
  messages: {
    type: Array,
    required: true
  },
  draft: {
    type: String,
    required: true
  },
  loading: {
    type: Boolean,
    required: true
  },
  sending: {
    type: Boolean,
    required: true
  },
  setMessageScroller: {
    type: Function,
    required: true
  }
})

defineEmits(['update:draft', 'send', 'status-change'])
</script>

<style scoped>
.chat-panel {
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
  border: 1px solid rgba(231, 236, 244, 0.9);
  background: #f7f9fc;
}

@media (max-width: 980px) {
  .chat-panel {
    min-height: 620px;
  }
}
</style>
