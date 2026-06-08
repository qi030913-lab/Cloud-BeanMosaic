package com.codex.pearlshop.persistence.entity;

import java.time.LocalDateTime;

public class SupportConversationEntity {

    private Long id;
    private Long userId;
    private String status;
    private String lastMessage;
    private LocalDateTime lastMessageAt;
    private Integer unreadUserCount;
    private Integer unreadAdminCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String userNickname;
    private String userPhone;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public LocalDateTime getLastMessageAt() {
        return lastMessageAt;
    }

    public void setLastMessageAt(LocalDateTime lastMessageAt) {
        this.lastMessageAt = lastMessageAt;
    }

    public Integer getUnreadUserCount() {
        return unreadUserCount;
    }

    public void setUnreadUserCount(Integer unreadUserCount) {
        this.unreadUserCount = unreadUserCount;
    }

    public Integer getUnreadAdminCount() {
        return unreadAdminCount;
    }

    public void setUnreadAdminCount(Integer unreadAdminCount) {
        this.unreadAdminCount = unreadAdminCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUserNickname() {
        return userNickname;
    }

    public void setUserNickname(String userNickname) {
        this.userNickname = userNickname;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }
}
