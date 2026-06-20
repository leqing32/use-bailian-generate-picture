package com.example.lang.service;

import dev.langchain4j.service.AiServices;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.SystemMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 任务二：使用 AIService 构建聊天服务。
 *
 * <p>通过 LangChain4j 的 {@code AiServices} 代理机制，
 * 将接口方法自动转换为 LLM 调用，无需手动管理请求/响应转换。</p>
 *
 * <p>使用方式（在其它 Service 中注入后调用）：</p>
 * <pre>{@code
 *   String reply = assistant.chat("你好");
 * }</pre>
 */
public interface Assistant {

    /**
     * 聊天方法，AIService 会自动将方法调用转换为 LLM 请求。
     */
    String chat(String message);

    // ============================================================
    // 与现有 ModelService 的冲突说明：
    // ModelService 使用手动创建的 OpenAiChatModel 实例，
    // 而 AIService 也可绑定同一个模型实例。
    // 两者可以共存——AIService 提供代理层封装，ModelService 提供直接调用。
    // 如果 Spring 容器中存在多个 ChatLanguageModel Bean 导致冲突，
    // 请注释掉其中一个创建方式。
    // ============================================================

    /**
     * 工厂方法：使用与 ModelService 相同的模型配置创建 Assistant 实例。
     * 调用方注入此 Bean 或直接调用此方法创建。
     */
    static Assistant create(OpenAiChatModel model) {
        return AiServices.create(Assistant.class, model);
    }
}
