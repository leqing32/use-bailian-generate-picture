package com.example.lang.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 发送聊天消息的请求体。
 * <p>conversationId 为空时表示新建会话。</p>
 */
public class ChatRequest {

    @NotBlank(message = "消息不能为空")
    private String message;

    /** 会话 ID，为空则创建新会话 */
    private Long conversationId;

    /** 模型类型：ollama / bailian，为空则使用默认模型 */
    private String modelType;

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }

    public String getModelType() { return modelType; }
    public void setModelType(String modelType) { this.modelType = modelType; }
}
