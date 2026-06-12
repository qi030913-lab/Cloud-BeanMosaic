package com.codex.pearlshop.support.service;

import com.codex.pearlshop.admin.auth.AdminSessionUser;
import com.codex.pearlshop.admin.auth.AdminUserContext;
import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.auth.MiniSessionUser;
import com.codex.pearlshop.mini.auth.MiniUserContext;
import com.codex.pearlshop.persistence.entity.SupportConversationEntity;
import com.codex.pearlshop.persistence.entity.SupportMessageEntity;
import com.codex.pearlshop.persistence.mapper.SupportConversationMapper;
import com.codex.pearlshop.persistence.mapper.SupportMessageMapper;
import com.codex.pearlshop.support.model.SupportModels;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupportAppServicesTest {

    @Mock
    private SupportConversationMapper conversationMapper;
    @Mock
    private SupportMessageMapper messageMapper;

    private MiniSupportAppService miniSupportAppService;
    private AdminSupportAppService adminSupportAppService;

    @BeforeEach
    void setUp() {
        SupportFormatter supportFormatter = new SupportFormatter();
        SupportConversationService supportConversationService = new SupportConversationService(
                conversationMapper,
                messageMapper
        );
        SupportMessageService supportMessageService = new SupportMessageService(
                conversationMapper,
                messageMapper,
                supportFormatter
        );
        miniSupportAppService = new MiniSupportAppService(
                supportConversationService,
                supportMessageService,
                supportFormatter
        );
        adminSupportAppService = new AdminSupportAppService(
                supportConversationService,
                supportMessageService,
                supportFormatter
        );
        MiniUserContext.set(new MiniSessionUser(8L, "openid-8"));
        AdminUserContext.set(new AdminSessionUser(99L, "admin", "SUPER"));
    }

    @AfterEach
    void tearDown() {
        MiniUserContext.clear();
        AdminUserContext.clear();
    }

    @Test
    void getOrCreateConversationCreatesWelcomeConversationForMiniUser() {
        when(conversationMapper.findOpenByUserId(8L)).thenReturn(null);
        doAnswer(invocation -> {
            SupportConversationEntity entity = invocation.getArgument(0);
            entity.setId(11L);
            return 1;
        }).when(conversationMapper).insert(any(SupportConversationEntity.class));
        when(conversationMapper.findById(11L)).thenReturn(buildConversation(11L, 8L, SupportConstants.STATUS_OPEN));

        SupportModels.ConversationVO conversation = miniSupportAppService.getOrCreateConversation();

        ArgumentCaptor<SupportMessageEntity> messageCaptor = ArgumentCaptor.forClass(SupportMessageEntity.class);
        verify(messageMapper).insert(messageCaptor.capture());
        assertEquals(SupportConstants.WELCOME_MESSAGE, messageCaptor.getValue().getContent());
        assertEquals(11L, conversation.id());
        assertEquals("OPEN", conversation.status());
    }

    @Test
    void closeConversationRequiresOwnership() {
        when(conversationMapper.findById(15L)).thenReturn(buildConversation(15L, 99L, SupportConstants.STATUS_OPEN));

        assertThrows(BusinessException.class, () -> miniSupportAppService.closeConversation(15L));
        verify(conversationMapper, never()).updateStatus(anyLong(), anyString());
    }

    @Test
    void adminSendMessageTouchesConversationAndReturnsMessage() {
        SupportConversationEntity conversation = buildConversation(22L, 8L, SupportConstants.STATUS_OPEN);
        when(conversationMapper.findById(22L)).thenReturn(conversation);
        doAnswer(invocation -> {
            SupportMessageEntity entity = invocation.getArgument(0);
            entity.setId(301L);
            return 1;
        }).when(messageMapper).insert(any(SupportMessageEntity.class));

        SupportModels.MessageVO message = adminSupportAppService.sendMessage(
                new SupportModels.MessageSendRequest(22L, " 已处理，请稍候 ")
        );

        verify(conversationMapper).touchAfterAgentMessage(22L, "已处理，请稍候");
        assertEquals(301L, message.id());
        assertEquals("AGENT", message.senderType());
        assertEquals("已处理，请稍候", message.content());
    }

    @Test
    void adminSendMessageRequiresAdminContext() {
        SupportConversationEntity conversation = buildConversation(22L, 8L, SupportConstants.STATUS_OPEN);
        when(conversationMapper.findById(22L)).thenReturn(conversation);
        AdminUserContext.clear();

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> adminSupportAppService.sendMessage(new SupportModels.MessageSendRequest(22L, "收到"))
        );

        assertEquals(401, exception.getCode());
        verify(messageMapper, never()).insert(any(SupportMessageEntity.class));
        verify(conversationMapper, never()).touchAfterAgentMessage(anyLong(), anyString());
    }

    @Test
    void adminListMessagesClearsUnreadCount() {
        when(conversationMapper.findById(22L)).thenReturn(buildConversation(22L, 8L, SupportConstants.STATUS_OPEN));
        when(messageMapper.findLatest(22L, SupportConstants.INITIAL_MESSAGE_LIMIT)).thenReturn(List.of(buildMessage(1L, 22L, "USER", "你好")));

        List<SupportModels.MessageVO> messages = adminSupportAppService.listMessages(22L, 0L);

        verify(conversationMapper).clearAdminUnread(22L);
        assertEquals(1, messages.size());
        assertEquals("你好", messages.get(0).content());
    }

    @Test
    void adminUpdateConversationStatusNormalizesInput() {
        when(conversationMapper.findById(22L)).thenReturn(
                buildConversation(22L, 8L, SupportConstants.STATUS_OPEN),
                buildConversation(22L, 8L, SupportConstants.STATUS_CLOSED)
        );

        SupportModels.ConversationVO updated = adminSupportAppService.updateConversationStatus(
                new SupportModels.ConversationStatusRequest(22L, "closed")
        );

        verify(conversationMapper).updateStatus(22L, "CLOSED");
        assertEquals("CLOSED", updated.status());
    }

    private SupportConversationEntity buildConversation(Long id, Long userId, String status) {
        SupportConversationEntity entity = new SupportConversationEntity();
        entity.setId(id);
        entity.setUserId(userId);
        entity.setStatus(status);
        entity.setUserNickname("测试用户");
        entity.setUserPhone("13800000000");
        entity.setLastMessage("最近消息");
        entity.setLastMessageAt(LocalDateTime.of(2026, 6, 9, 20, 0));
        entity.setUnreadAdminCount(2);
        entity.setUnreadUserCount(1);
        return entity;
    }

    private SupportMessageEntity buildMessage(Long id, Long conversationId, String senderType, String content) {
        SupportMessageEntity entity = new SupportMessageEntity();
        entity.setId(id);
        entity.setConversationId(conversationId);
        entity.setSenderType(senderType);
        entity.setContent(content);
        entity.setCreatedAt(LocalDateTime.of(2026, 6, 9, 20, 30));
        return entity;
    }
}
