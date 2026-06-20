package com.example.lang.service;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * 任务五：隔离聊天记忆（多用户支持）。
 *
 * 通过 {@link MemoryId} 注解区分不同会话/用户的记忆，
 * 配合 {@code ChatMemoryProvider} 为每个 memoryId 创建独立的
 * {@code MessageWindowChatMemory}，实现多用户记忆隔离。
 *
 *
 * 启用方式：
 *
 *   在 {@code AIServiceConfig} 中取消注释 {@code chatMemoryProvider()} Bean
 *   注释掉其中共享的 {@code chatMemory()} Bean
 *
 */
public interface SeparateChatAssistant {

    /**
     * 隔离会话的聊天方法。
     * @param memoryId 会话/用户标识，不同 ID 使用独立记忆
     * @param message  用户消息
     */
    @UserMessage("{{message}}")
    String chat(@MemoryId String memoryId, @V("message") String message);
}
