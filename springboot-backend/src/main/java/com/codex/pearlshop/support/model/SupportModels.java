package com.codex.pearlshop.support.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class SupportModels {

    private SupportModels() {
    }

    public record ConversationVO(
            Long id,
            Long userId,
            String userNickname,
            String userPhone,
            String status,
            String lastMessage,
            String lastMessageAt,
            int unreadUserCount,
            int unreadAdminCount
    ) {
    }

    public record MessageVO(
            Long id,
            Long conversationId,
            String senderType,
            String content,
            String createdAt
    ) {
    }

    public record MessageSendRequest(
            Long conversationId,
            @NotBlank @Size(max = 1000) String content
    ) {
    }

    public record ConversationStatusRequest(
            @NotNull Long conversationId,
            @NotBlank String status
    ) {
    }

    public record ConversationRequest(
            @NotNull Long conversationId
    ) {
    }
}
