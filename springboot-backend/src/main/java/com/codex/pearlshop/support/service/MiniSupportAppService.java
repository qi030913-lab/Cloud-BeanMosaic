package com.codex.pearlshop.support.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.auth.MiniUserContext;
import com.codex.pearlshop.persistence.entity.SupportConversationEntity;
import com.codex.pearlshop.support.model.SupportModels;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class MiniSupportAppService {

    private final SupportConversationService supportConversationService;
    private final SupportMessageService supportMessageService;
    private final SupportFormatter supportFormatter;

    public MiniSupportAppService(SupportConversationService supportConversationService,
                                 SupportMessageService supportMessageService,
                                 SupportFormatter supportFormatter) {
        this.supportConversationService = supportConversationService;
        this.supportMessageService = supportMessageService;
        this.supportFormatter = supportFormatter;
    }

    @Transactional
    public SupportModels.ConversationVO getOrCreateConversation() {
        SupportConversationEntity conversation = supportConversationService.getOrCreateConversationForUser(currentUserId());
        supportConversationService.requireOwnedConversation(conversation, currentUserId());
        return supportFormatter.toConversationVO(conversation);
    }

    public SupportModels.ConversationVO getConversation(Long conversationId) {
        SupportConversationEntity conversation = supportConversationService.requireConversation(conversationId);
        supportConversationService.requireOwnedConversation(conversation, currentUserId());
        return supportFormatter.toConversationVO(conversation);
    }

    @Transactional
    public List<SupportModels.MessageVO> listMessages(Long conversationId, Long afterId) {
        SupportConversationEntity conversation = supportConversationService.requireConversation(conversationId);
        supportConversationService.requireOwnedConversation(conversation, currentUserId());
        List<SupportModels.MessageVO> messages = supportMessageService.listMessages(conversationId, afterId);
        supportMessageService.clearUserUnread(conversationId);
        return messages;
    }

    @Transactional
    public SupportModels.MessageVO sendMessage(SupportModels.MessageSendRequest request) {
        SupportConversationEntity conversation = request.conversationId() == null
                ? supportConversationService.getOrCreateConversationForUser(currentUserId())
                : supportConversationService.requireConversation(request.conversationId());
        supportConversationService.requireOwnedConversation(conversation, currentUserId());
        supportConversationService.requireOpen(conversation);
        return supportMessageService.sendUserMessage(conversation.getId(), currentUserId(), normalizeContent(request.content()));
    }

    @Transactional
    public SupportModels.ConversationVO closeConversation(Long conversationId) {
        SupportConversationEntity conversation = supportConversationService.requireConversation(conversationId);
        supportConversationService.requireOwnedConversation(conversation, currentUserId());
        return supportFormatter.toConversationVO(
                supportConversationService.updateConversationStatus(conversationId, SupportConstants.STATUS_CLOSED)
        );
    }

    private Long currentUserId() {
        Long userId = MiniUserContext.requireUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        return userId;
    }

    private String normalizeContent(String content) {
        String normalized = content == null ? "" : content.trim();
        if (!StringUtils.hasText(normalized)) {
            throw new BusinessException("消息内容不能为空");
        }
        return normalized;
    }
}
