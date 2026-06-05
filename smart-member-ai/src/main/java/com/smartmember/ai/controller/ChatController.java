package com.smartmember.ai.controller;

import com.smartmember.ai.domain.dto.ChatDTO;
import com.smartmember.ai.domain.entity.AiChatLog;
import com.smartmember.ai.domain.vo.ChatVO;
import com.smartmember.ai.service.ChatService;
import com.smartmember.common.core.result.R;
import com.smartmember.common.security.annotation.RequireLogin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * AI对话接口
 */
@Tag(name = "AI对话")
@RestController
@RequestMapping("/api/ai/chat")
public class ChatController {

    @Resource
    private ChatService chatService;

    @Operation(summary ="AI问答(通用入口)")
    @RequireLogin
    @PostMapping
    public R<ChatVO> chat(@Valid @RequestBody ChatDTO dto) {
        return R.ok(chatService.chat(dto));
    }

    @Operation(summary ="会员智能助手")
    @RequireLogin
    @PostMapping("/member-assistant")
    public R<ChatVO> memberAssistant(@Valid @RequestBody ChatDTO dto) {
        dto.setChatScene(1);
        return R.ok(chatService.chat(dto));
    }

    @Operation(summary ="运营智能助手")
    @RequireLogin
    @PostMapping("/ops-assistant")
    public R<ChatVO> opsAssistant(@Valid @RequestBody ChatDTO dto) {
        dto.setChatScene(2);
        return R.ok(chatService.chat(dto));
    }

    @Operation(summary ="知识库问答")
    @PostMapping("/knowledge")
    public R<ChatVO> knowledgeChat(@Valid @RequestBody ChatDTO dto) {
        dto.setChatScene(3);
        return R.ok(chatService.chat(dto));
    }

    @Operation(summary ="对话历史")
    @RequireLogin
    @GetMapping("/history")
    public R<List<AiChatLog>> getHistory(@RequestParam(required = false) String sessionId) {
        return R.ok(chatService.listChatLogs(sessionId));
    }
}
