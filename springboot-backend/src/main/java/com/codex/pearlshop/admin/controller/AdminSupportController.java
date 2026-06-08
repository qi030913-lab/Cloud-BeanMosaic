package com.codex.pearlshop.admin.controller;

import com.codex.pearlshop.common.api.ApiResponse;
import com.codex.pearlshop.support.model.SupportModels;
import com.codex.pearlshop.support.service.SupportService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/admin/support")
public class AdminSupportController {

    private final SupportService supportService;

    public AdminSupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @GetMapping("/conversation/list")
    public ApiResponse<List<SupportModels.ConversationVO>> listConversations(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.success(supportService.listAdminConversations(status, keyword));
    }

    @GetMapping("/message/list")
    public ApiResponse<List<SupportModels.MessageVO>> listMessages(
            @RequestParam Long conversationId,
            @RequestParam(defaultValue = "0") Long afterId
    ) {
        return ApiResponse.success(supportService.listAdminMessages(conversationId, afterId));
    }

    @PostMapping("/message/send")
    public ApiResponse<SupportModels.MessageVO> sendMessage(
            @Valid @RequestBody SupportModels.MessageSendRequest request
    ) {
        return ApiResponse.success("消息已发送", supportService.sendAdminMessage(request));
    }

    @PostMapping("/conversation/status")
    public ApiResponse<SupportModels.ConversationVO> updateStatus(
            @Valid @RequestBody SupportModels.ConversationStatusRequest request
    ) {
        return ApiResponse.success("会话状态已更新", supportService.updateAdminConversationStatus(request));
    }
}
