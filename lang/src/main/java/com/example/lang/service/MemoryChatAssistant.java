package com.example.lang.service;

import dev.langchain4j.service.MemoryId;

/**
 * 任务三/四：整合 ChatMemory 的 AI 聊天助手接口。
 */
public interface MemoryChatAssistant {

    /** 带记忆的聊天方法，AIService 自动注入 ChatMemory。 */
    String chat(String message);

    // ============================================================
    // 任务五（隔离记忆）与此方法冲突：
    // 如果启用 @MemoryId 版本，请注释掉上面的 chat(String)，
    // 因为 AIService 不允许同名方法重载。
    // ============================================================
    // String chat(@MemoryId String memoryId, String message);
}
