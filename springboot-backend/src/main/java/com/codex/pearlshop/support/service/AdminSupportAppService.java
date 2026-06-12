package com.codex.pearlshop.support.service;

import com.codex.pearlshop.admin.auth.AdminUserContext;
import com.codex.pearlshop.common.exception.BusinessException;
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
            throw new BusinessException("会话 ID 不能为空");
        }
        SupportConversationEntity conversation = supportConversationService.requireConversation(request.conversationId());
        supportConversationService.requireOpen(conversation);
        if (AdminUserContext.get() == null || AdminUserContext.get().adminId() == null) {
            throw new BusinessException(401, "管理员登录状态已失效");
        }
        Long adminId = AdminUserContext.get().adminId();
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
            throw new BusinessException("消息内容不能为空");
        }
        return normalized;
    }
}
