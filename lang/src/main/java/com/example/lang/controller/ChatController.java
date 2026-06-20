package com.example.lang.controller;

import com.example.lang.dto.ApiResponse;
import com.example.lang.dto.ChatRequest;
import com.example.lang.entity.Conversation;
import com.example.lang.entity.Message;
import com.example.lang.service.ChatService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 聊天控制器（新版本，需要 JWT 认证）。
 * <p>提供带用户认证、会话管理、历史持久化的聊天接口。
 * 所有接口需要携带 Authorization: Bearer <token> 请求头。</p>
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * 发送消息。
     * POST /api/send
     * Body: { "message": "你好", "conversationId": null, "modelType": "ollama" }
     */
    @PostMapping("/send")
    public Map<String, Object> send(@Valid @RequestBody ChatRequest request,
                                    HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");

        if (request.getConversationId() == null) {
            // 不传 conversationId 就用用户 ID 的哈希+时间戳来区分（实际由 ChatService 内部创建）
        }

        return chatService.sendMessage(userId, request);
    }

    /**
     * 获取当前用户的所有会话列表。
     * GET /api/conversations
     */
    @GetMapping("/conversations")
    public ApiResponse<List<Conversation>> listConversations(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Conversation> list = chatService.listConversations(userId);
        return ApiResponse.ok(list);
    }

    /**
     * 获取指定会话的消息列表。
     * GET /api/conversations/{id}
     */
    @GetMapping("/conversations/{id}")
    public ApiResponse<?> getConversation(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Message> messages = chatService.getConversationMessages(id, userId);
        if (messages.isEmpty()) {
            // 可能无消息或无权访问
        }
        Map<String, Object> data = new HashMap<>();
        data.put("messages", messages);
        return ApiResponse.ok(data);
    }

    /**
     * 删除指定会话。
     * DELETE /api/conversations/{id}
     */
    @DeleteMapping("/conversations/{id}")
    public ApiResponse<?> deleteConversation(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean ok = chatService.deleteConversation(id, userId);
        if (ok) {
            return ApiResponse.ok("删除成功", null);
        }
        return ApiResponse.fail("删除失败，会话不存在或无权操作");
    }
}
