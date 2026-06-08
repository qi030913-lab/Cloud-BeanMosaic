package com.codex.pearlshop.support.service;

import com.codex.pearlshop.admin.auth.AdminUserContext;
import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.auth.MiniUserContext;
import com.codex.pearlshop.persistence.entity.SupportConversationEntity;
import com.codex.pearlshop.persistence.entity.SupportMessageEntity;
import com.codex.pearlshop.persistence.mapper.SupportConversationMapper;
import com.codex.pearlshop.persistence.mapper.SupportMessageMapper;
import com.codex.pearlshop.support.model.SupportModels;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class SupportService {

    private static final int INITIAL_MESSAGE_LIMIT = 200;
    private static final String STATUS_OPEN = "OPEN";
    private static final String STATUS_CLOSED = "CLOSED";
    private static final String SENDER_USER = "USER";
    private static final String SENDER_AGENT = "AGENT";
    private static final String WELCOME_MESSAGE = "您好，客服已收到您的咨询，请描述遇到的问题。";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SupportConversationMapper conversationMapper;
    private final SupportMessageMapper messageMapper;

    public SupportService(SupportConversationMapper conversationMapper,
                          SupportMessageMapper messageMapper) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
    }

    @Transactional
    public SupportModels.ConversationVO getOrCreateMiniConversation() {
        Long userId = currentUserId();
        SupportConversationEntity conversation = conversationMapper.findOpenByUserId(userId);
        if (conversation == null) {
            LocalDateTime now = LocalDateTime.now();
            conversation = new SupportConversationEntity();
            conversation.setUserId(userId);
            conversation.setStatus(STATUS_OPEN);
            conversation.setLastMessage(WELCOME_MESSAGE);
            conversation.setLastMessageAt(now);
            conversation.setUnreadUserCount(1);
            conversation.setUnreadAdminCount(0);
            conversation.setCreatedAt(now);
            conversation.setUpdatedAt(now);
            conversationMapper.insert(conversation);

            SupportMessageEntity welcomeMessage = new SupportMessageEntity();
            welcomeMessage.setConversationId(conversation.getId());
            welcomeMessage.setSenderType(SENDER_AGENT);
            welcomeMessage.setSenderId(0L);
            welcomeMessage.setContent(WELCOME_MESSAGE);
            welcomeMessage.setCreatedAt(now);
            messageMapper.insert(welcomeMessage);
            conversation = requireConversation(conversation.getId());
        }
        requireOwnedConversation(conversation);
        return toConversationVO(conversation);
    }

    public SupportModels.ConversationVO getMiniConversation(Long conversationId) {
        SupportConversationEntity conversation = requireConversation(conversationId);
        requireOwnedConversation(conversation);
        return toConversationVO(conversation);
    }

    @Transactional
    public List<SupportModels.MessageVO> listMiniMessages(Long conversationId, Long afterId) {
        SupportConversationEntity conversation = requireConversation(conversationId);
        requireOwnedConversation(conversation);
        List<SupportModels.MessageVO> messages = listMessages(conversationId, afterId);
        conversationMapper.clearUserUnread(conversationId);
        return messages;
    }

    @Transactional
    public SupportModels.MessageVO sendMiniMessage(SupportModels.MessageSendRequest request) {
        SupportConversationEntity conversation = request.conversationId() == null
                ? conversationMapper.findOpenByUserId(currentUserId())
                : requireConversation(request.conversationId());
        if (conversation == null) {
            getOrCreateMiniConversation();
            conversation = conversationMapper.findOpenByUserId(currentUserId());
        }
        requireOwnedConversation(conversation);
        requireOpen(conversation);

        String content = normalizeContent(request.content());
        SupportMessageEntity message = createMessage(conversation.getId(), SENDER_USER, currentUserId(), content);
        conversationMapper.touchAfterUserMessage(conversation.getId(), content);
        return toMessageVO(message);
    }

    @Transactional
    public SupportModels.ConversationVO closeMiniConversation(Long conversationId) {
        SupportConversationEntity conversation = requireConversation(conversationId);
        requireOwnedConversation(conversation);
        conversationMapper.updateStatus(conversationId, STATUS_CLOSED);
        return toConversationVO(requireConversation(conversationId));
    }

    public List<SupportModels.ConversationVO> listAdminConversations(String status, String keyword) {
        String normalizedStatus = normalizeOptionalStatus(status);
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        return conversationMapper.findAdminList(normalizedStatus, normalizedKeyword).stream()
                .map(this::toConversationVO)
                .toList();
    }

    @Transactional
    public List<SupportModels.MessageVO> listAdminMessages(Long conversationId, Long afterId) {
        requireConversation(conversationId);
        List<SupportModels.MessageVO> messages = listMessages(conversationId, afterId);
        conversationMapper.clearAdminUnread(conversationId);
        return messages;
    }

    @Transactional
    public SupportModels.MessageVO sendAdminMessage(SupportModels.MessageSendRequest request) {
        if (request.conversationId() == null) {
            throw new BusinessException("会话 ID 不能为空");
        }
        SupportConversationEntity conversation = requireConversation(request.conversationId());
        requireOpen(conversation);

        String content = normalizeContent(request.content());
        Long adminId = AdminUserContext.get() == null ? 0L : AdminUserContext.get().adminId();
        SupportMessageEntity message = createMessage(conversation.getId(), SENDER_AGENT, adminId, content);
        conversationMapper.touchAfterAgentMessage(conversation.getId(), content);
        return toMessageVO(message);
    }

    @Transactional
    public SupportModels.ConversationVO updateAdminConversationStatus(
            SupportModels.ConversationStatusRequest request
    ) {
        requireConversation(request.conversationId());
        String status = normalizeRequiredStatus(request.status());
        conversationMapper.updateStatus(request.conversationId(), status);
        return toConversationVO(requireConversation(request.conversationId()));
    }

    private List<SupportModels.MessageVO> listMessages(Long conversationId, Long afterId) {
        long safeAfterId = afterId == null ? 0L : Math.max(afterId, 0L);
        List<SupportMessageEntity> entities = safeAfterId <= 0
                ? messageMapper.findLatest(conversationId, INITIAL_MESSAGE_LIMIT)
                : messageMapper.findAfterId(conversationId, safeAfterId);
        return entities.stream()
                .map(this::toMessageVO)
                .toList();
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

    private SupportConversationEntity requireConversation(Long conversationId) {
        SupportConversationEntity conversation = conversationMapper.findById(conversationId);
        if (conversation == null) {
            throw new BusinessException("客服会话不存在");
        }
        return conversation;
    }

    private void requireOwnedConversation(SupportConversationEntity conversation) {
        if (!conversation.getUserId().equals(currentUserId())) {
            throw new BusinessException(403, "无权访问该客服会话");
        }
    }

    private void requireOpen(SupportConversationEntity conversation) {
        if (!STATUS_OPEN.equals(conversation.getStatus())) {
            throw new BusinessException("当前会话已结束，请重新发起咨询");
        }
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

    private String normalizeOptionalStatus(String status) {
        if (!StringUtils.hasText(status) || "ALL".equalsIgnoreCase(status)) {
            return null;
        }
        return normalizeRequiredStatus(status);
    }

    private String normalizeRequiredStatus(String status) {
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        if (!STATUS_OPEN.equals(normalized) && !STATUS_CLOSED.equals(normalized)) {
            throw new BusinessException("未知会话状态");
        }
        return normalized;
    }

    private SupportModels.ConversationVO toConversationVO(SupportConversationEntity entity) {
        return new SupportModels.ConversationVO(
                entity.getId(),
                entity.getUserId(),
                entity.getUserNickname(),
                entity.getUserPhone(),
                entity.getStatus(),
                entity.getLastMessage(),
                formatDate(entity.getLastMessageAt()),
                safeCount(entity.getUnreadUserCount()),
                safeCount(entity.getUnreadAdminCount())
        );
    }

    private SupportModels.MessageVO toMessageVO(SupportMessageEntity entity) {
        return new SupportModels.MessageVO(
                entity.getId(),
                entity.getConversationId(),
                entity.getSenderType(),
                entity.getContent(),
                formatDate(entity.getCreatedAt())
        );
    }

    private String formatDate(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE_TIME_FORMATTER);
    }

    private int safeCount(Integer value) {
        return value == null ? 0 : value;
    }
}
