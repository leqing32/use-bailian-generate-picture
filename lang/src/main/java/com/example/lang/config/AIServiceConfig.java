package com.example.lang.config;

import com.example.lang.service.Assistant;
import com.example.lang.service.MemoryChatAssistant;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * AIService 与 ChatMemory 配置。
 *
 * <p>任务二/三/四/五所需 Bean 的集中配置。
 * 与现有 ModelService 使用相同的模型配置，复用 {@code app.llm.*} 属性。</p>
 *
 * <p>冲突说明：本配置会创建独立的 {@code OpenAiChatModel} Bean 供 AIService 使用。
 * 如果与 ModelService 中的模型实例产生冲突（如并发初始化），
 * 请注释掉本配置中不必要的 Bean 定义。</p>
 */
@Configuration
public class AIServiceConfig {

    @Value("${app.llm.bailian.base-url}")
    private String baseUrl;
    @Value("${app.llm.bailian.api-key}")
    private String apiKey;
    @Value("${app.llm.bailian.model-name}")
    private String modelName;
    @Value("${app.llm.timeout:120000}")
    private long timeoutMs;

    /**
     * 为 AIService 系列接口创建的共享模型实例。
     * Bean 名称为 "aiServiceModel"，防止与潜在的其它 ChatLanguageModel 冲突。
     */
    @Bean("aiServiceModel")
    public OpenAiChatModel aiServiceModel() {
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(0.7)
                .timeout(Duration.ofMillis(timeoutMs))
                .build();
    }

    // ============================================================
    // 任务二：Assistant（无记忆）
    // ============================================================
//    @Bean
//    public Assistant assistant(@Qualifier("aiServiceModel") OpenAiChatModel model) {
//        return Assistant.create(model);
//    }

    // ============================================================
    // 任务三/四：MessageWindowChatMemory + MemoryChatAssistant
    // ============================================================

    /**
     * 共享的聊天记忆 Bean，保留最近 10 条消息。
     * 所有使用该 Bean 的会话共享同一记忆（非隔离模式）。
     */
    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.withMaxMessages(10);
    }

    /**
     * MemoryChatAssistant：整合 ChatMemory 的 AIService。
     * 使用共享记忆，连续对话可感知上下文。
     */
    @Bean
    public MemoryChatAssistant memoryChatAssistant(
            @Qualifier("aiServiceModel") OpenAiChatModel model,
            ChatMemory chatMemory) {
        // 使用 AiServices.builder() 手动绑定模型和记忆
        return dev.langchain4j.service.AiServices.builder(MemoryChatAssistant.class)
                .chatLanguageModel(model)
                .chatMemory(chatMemory)
                .build();
    }

    // ============================================================
    // 任务五：隔离记忆 —— ChatMemoryProvider
    // 每个 memoryId 拥有独立的 MessageWindowChatMemory
    // 下面的 ChatMemoryProvider 与上面的共享 chatMemory() Bean
    // 是两种方式，如果同时使用会冲突，请按需注释。
    // ============================================================

    /**
     * ChatMemoryProvider：为每个 @MemoryId 创建独立的记忆。
     * 启用此 Bean 后，上面的 chatMemory() 共享 Bean 应被注释掉，
     * 因为 AIService 会优先使用 Provider 而不是单个 Bean。
     */
     @Bean
     public dev.langchain4j.memory.chat.ChatMemoryProvider chatMemoryProvider() {
         return memoryId -> MessageWindowChatMemory.withMaxMessages(10);
     }
}
