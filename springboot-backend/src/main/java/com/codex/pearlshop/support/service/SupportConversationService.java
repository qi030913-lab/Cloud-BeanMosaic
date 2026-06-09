package com.codex.pearlshop.support.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.persistence.entity.SupportConversationEntity;
import com.codex.pearlshop.persistence.entity.SupportMessageEntity;
import com.codex.pearlshop.persistence.mapper.SupportConversationMapper;
import com.codex.pearlshop.persistence.mapper.SupportMessageMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class SupportConversationService {

    private final SupportConversationMapper conversationMapper;
    private final SupportMessageMapper messageMapper;

    public SupportConversationService(SupportConversationMapper conversationMapper,
                                      SupportMessageMapper messageMapper) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
    }

    @Transactional
    public SupportConversationEntity getOrCreateConversationForUser(Long userId) {
        SupportConversationEntity conversation = conversationMapper.findOpenByUserId(userId);
        if (conversation != null) {
            return conversation;
        }

        LocalDateTime now = LocalDateTime.now();
        SupportConversationEntity created = new SupportConversationEntity();
        created.setUserId(userId);
        created.setStatus(SupportConstants.STATUS_OPEN);
        created.setLastMessage(SupportConstants.WELCOME_MESSAGE);
        created.setLastMessageAt(now);
        created.setUnreadUserCount(1);
        created.setUnreadAdminCount(0);
        created.setCreatedAt(now);
        created.setUpdatedAt(now);
        conversationMapper.insert(created);

        SupportMessageEntity welcomeMessage = new SupportMessageEntity();
        welcomeMessage.setConversationId(created.getId());
        welcomeMessage.setSenderType(SupportConstants.SENDER_AGENT);
        welcomeMessage.setSenderId(0L);
        welcomeMessage.setContent(SupportConstants.WELCOME_MESSAGE);
        welcomeMessage.setCreatedAt(now);
        messageMapper.insert(welcomeMessage);
        return requireConversation(created.getId());
    }

    public SupportConversationEntity requireConversation(Long conversationId) {
        SupportConversationEntity conversation = conversationMapper.findById(conversationId);
        if (conversation == null) {
            throw new BusinessException("客服会话不存在");
        }
        return conversation;
    }

    public void requireOwnedConversation(SupportConversationEntity conversation, Long userId) {
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权访问该客服会话");
        }
    }

    public void requireOpen(SupportConversationEntity conversation) {
        if (!SupportConstants.STATUS_OPEN.equals(conversation.getStatus())) {
            throw new BusinessException("当前会话已结束，请重新发起咨询");
        }
    }

    public List<SupportConversationEntity> listAdminConversations(String status, String keyword) {
        String normalizedStatus = normalizeOptionalStatus(status);
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        return conversationMapper.findAdminList(normalizedStatus, normalizedKeyword);
    }

    @Transactional
    public SupportConversationEntity updateConversationStatus(Long conversationId, String status) {
        conversationMapper.updateStatus(conversationId, normalizeRequiredStatus(status));
        return requireConversation(conversationId);
    }

    public String normalizeRequiredStatus(String status) {
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        if (!SupportConstants.STATUS_OPEN.equals(normalized) && !SupportConstants.STATUS_CLOSED.equals(normalized)) {
            throw new BusinessException("未知会话状态");
        }
        return normalized;
    }

    public String normalizeOptionalStatus(String status) {
        if (!StringUtils.hasText(status) || "ALL".equalsIgnoreCase(status)) {
            return null;
        }
        return normalizeRequiredStatus(status);
    }
}
