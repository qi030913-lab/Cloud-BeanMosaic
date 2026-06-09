package com.codex.pearlshop.mini.controller;

import com.codex.pearlshop.common.api.ApiResponse;
import com.codex.pearlshop.support.model.SupportModels;
import com.codex.pearlshop.support.service.MiniSupportAppService;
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
@RequestMapping("/api/mini/support")
public class MiniSupportController {

    private final MiniSupportAppService miniSupportAppService;

    public MiniSupportController(MiniSupportAppService miniSupportAppService) {
        this.miniSupportAppService = miniSupportAppService;
    }

    @GetMapping("/conversation")
    public ApiResponse<SupportModels.ConversationVO> conversation() {
        return ApiResponse.success(miniSupportAppService.getOrCreateConversation());
    }

    @GetMapping("/conversation/detail")
    public ApiResponse<SupportModels.ConversationVO> conversationDetail(
            @RequestParam Long conversationId
    ) {
        return ApiResponse.success(miniSupportAppService.getConversation(conversationId));
    }

    @GetMapping("/message/list")
    public ApiResponse<List<SupportModels.MessageVO>> listMessages(
            @RequestParam Long conversationId,
            @RequestParam(defaultValue = "0") Long afterId
    ) {
        return ApiResponse.success(miniSupportAppService.listMessages(conversationId, afterId));
    }

    @PostMapping("/message/send")
    public ApiResponse<SupportModels.MessageVO> sendMessage(
            @Valid @RequestBody SupportModels.MessageSendRequest request
    ) {
        return ApiResponse.success("消息已发送", miniSupportAppService.sendMessage(request));
    }

    @PostMapping("/conversation/close")
    public ApiResponse<SupportModels.ConversationVO> closeConversation(
            @Valid @RequestBody SupportModels.ConversationRequest request
    ) {
        return ApiResponse.success("会话已结束", miniSupportAppService.closeConversation(request.conversationId()));
    }
}
