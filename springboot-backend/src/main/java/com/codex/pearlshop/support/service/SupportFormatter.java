package com.codex.pearlshop.support.service;

import com.codex.pearlshop.persistence.entity.SupportConversationEntity;
import com.codex.pearlshop.persistence.entity.SupportMessageEntity;
import com.codex.pearlshop.support.model.SupportModels;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class SupportFormatter {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public SupportModels.ConversationVO toConversationVO(SupportConversationEntity entity) {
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

    public SupportModels.MessageVO toMessageVO(SupportMessageEntity entity) {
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
