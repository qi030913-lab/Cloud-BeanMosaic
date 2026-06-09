package com.codex.pearlshop.support.service;

import com.codex.pearlshop.admin.auth.AdminUserContext;
import com.codex.pearlshop.persistence.entity.SupportConversationEntity;
import com.codex.pearlshop.support.model.SupportModels;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class AdminSupportAppService {

    private final SupportConversationService supportConversationService;
    private final SupportMessageService supportMessageService;
    private final SupportFormatter supportFormatter;

    public AdminSupportAppService(SupportConversationService supportConversationService,
                                  SupportMessageService supportMessageService,
                                  SupportFormatter supportFormatter) {
        this.supportConversationService = supportConversationService;
        this.supportMessageService = supportMessageService;
        this.supportFormatter = supportFormatter;
    }

    public List<SupportModels.ConversationVO> listConversations(String status, String keyword) {
        return supportConversationService.listAdminConversations(status, keyword).stream()
                .map(supportFormatter::toConversationVO)
                .toList();
    }

    @Transactional
    public List<SupportModels.MessageVO> listMessages(Long conversationId, Long afterId) {
        supportConversationService.requireConversation(conversationId);
        List<SupportModels.MessageVO> messages = supportMessageService.listMessages(conversationId, afterId);
        supportMessageService.clearAdminUnread(conversationId);
        return messages;
    }

    @Transactional
    public SupportModels.MessageVO sendMessage(SupportModels.MessageSendRequest request) {
        if (request.conversationId() == null) {
            throw new com.codex.pearlshop.common.exception.BusinessException("会话 ID 不能为空");
        }
        SupportConversationEntity conversation = supportConversationService.requireConversation(request.conversationId());
        supportConversationService.requireOpen(conversation);
        Long adminId = AdminUserContext.get() == null ? 0L : AdminUserContext.get().adminId();
        return supportMessageService.sendAgentMessage(conversation.getId(), adminId, normalizeContent(request.content()));
    }

    @Transactional
    public SupportModels.ConversationVO updateConversationStatus(SupportModels.ConversationStatusRequest request) {
        supportConversationService.requireConversation(request.conversationId());
        return supportFormatter.toConversationVO(
                supportConversationService.updateConversationStatus(request.conversationId(), request.status())
        );
    }

    private String normalizeContent(String content) {
        String normalized = content == null ? "" : content.trim();
        if (!StringUtils.hasText(normalized)) {
            throw new com.codex.pearlshop.common.exception.BusinessException("消息内容不能为空");
        }
        return normalized;
    }
}
