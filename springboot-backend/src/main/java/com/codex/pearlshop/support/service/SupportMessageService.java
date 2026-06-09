package com.codex.pearlshop.support.service;

import com.codex.pearlshop.persistence.entity.SupportMessageEntity;
import com.codex.pearlshop.persistence.mapper.SupportConversationMapper;
import com.codex.pearlshop.persistence.mapper.SupportMessageMapper;
import com.codex.pearlshop.support.model.SupportModels;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SupportMessageService {

    private final SupportConversationMapper conversationMapper;
    private final SupportMessageMapper messageMapper;
    private final SupportFormatter supportFormatter;

    public SupportMessageService(SupportConversationMapper conversationMapper,
                                 SupportMessageMapper messageMapper,
                                 SupportFormatter supportFormatter) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
        this.supportFormatter = supportFormatter;
    }

    public List<SupportModels.MessageVO> listMessages(Long conversationId, Long afterId) {
        long safeAfterId = afterId == null ? 0L : Math.max(afterId, 0L);
        List<SupportMessageEntity> entities = safeAfterId <= 0
                ? messageMapper.findLatest(conversationId, SupportConstants.INITIAL_MESSAGE_LIMIT)
                : messageMapper.findAfterId(conversationId, safeAfterId);
        return entities.stream()
                .map(supportFormatter::toMessageVO)
                .toList();
    }

    @Transactional
    public SupportModels.MessageVO sendUserMessage(Long conversationId, Long userId, String content) {
        SupportMessageEntity message = createMessage(conversationId, SupportConstants.SENDER_USER, userId, content);
        conversationMapper.touchAfterUserMessage(conversationId, content);
        return supportFormatter.toMessageVO(message);
    }

    @Transactional
    public SupportModels.MessageVO sendAgentMessage(Long conversationId, Long adminId, String content) {
        SupportMessageEntity message = createMessage(conversationId, SupportConstants.SENDER_AGENT, adminId, content);
        conversationMapper.touchAfterAgentMessage(conversationId, content);
        return supportFormatter.toMessageVO(message);
    }

    @Transactional
    public void clearUserUnread(Long conversationId) {
        conversationMapper.clearUserUnread(conversationId);
    }

    @Transactional
    public void clearAdminUnread(Long conversationId) {
        conversationMapper.clearAdminUnread(conversationId);
    }

    private SupportMessageEntity createMessage(Long conversationId,
                                               String senderType,
                                               Long senderId,
                                               String content) {
        SupportMessageEntity message = new SupportMessageEntity();
        message.setConversationId(conversationId);
        message.setSenderType(senderType);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);
        return message;
    }
}
