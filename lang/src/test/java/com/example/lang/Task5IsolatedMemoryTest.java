package com.example.lang;

import com.example.lang.service.SeparateChatAssistant;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 任务五：隔离聊天记忆（多用户支持）—— 单元测试。
 *
 * <p>通过 {@code @MemoryId} 注解 + {@code ChatMemoryProvider}，
 * 为不同会话/用户创建独立的聊天记忆，避免数据混用。</p>
 *
 * <p>测试用例：</p>
 * <ol>
 *   <li>用户 A（memoryId="user-A"）："我是 iwei" → "我是谁" → 应回答 iwei</li>
 *   <li>用户 B（memoryId="user-B"）："我是 zhangsan" → "我是谁" → 应回答 zhangsan</li>
 *   <li>两个用户的记忆互相独立，互不干扰</li>
 * </ol>
 */
@SpringBootTest
public class Task5IsolatedMemoryTest {

    private SeparateChatAssistant assistant;

    @Autowired
    @Qualifier("aiServiceModel")
    private OpenAiChatModel model;

    @BeforeEach
    public void setUp() {
        // 使用 ChatMemoryProvider 为每个 memoryId 创建独立的记忆窗口
        ChatMemoryProvider provider = memoryId ->
                MessageWindowChatMemory.withMaxMessages(10);

        assistant = AiServices.builder(SeparateChatAssistant.class)
                .chatLanguageModel(model)
                .chatMemoryProvider(provider)
                .build();
    }

    @Test
    public void testIsolatedMemory() {
        // ---- 用户 A 的对话 ----
        String a1 = assistant.chat("user-A", "我是 iwei");
        System.out.println("用户A 第一轮: " + a1);

        String a2 = assistant.chat("user-A", "我是谁");
        System.out.println("用户A 第二轮: " + a2);
        // 应包含 "iwei"
        assert a2.contains("iwei") : "用户A 第二轮应记住身份 iwei，实际: " + a2;

        // ---- 用户 B 的对话（与 A 完全隔离）----
        String b1 = assistant.chat("user-B", "我是 zhangsan");
        System.out.println("用户B 第一轮: " + b1);

        String b2 = assistant.chat("user-B", "我是谁");
        System.out.println("用户B 第二轮: " + b2);
        // 应包含 "zhangsan"，而不是 "iwei"
        assert b2.contains("zhangsan") : "用户B 应记住身份 zhangsan，而非用户A 的 iwei，实际: " + b2;

        // ---- 验证用户A 的记忆仍然独立 ----
        String a3 = assistant.chat("user-A", "我叫什么名字？");
        System.out.println("用户A 第三轮: " + a3);
        assert a3.contains("iwei") : "用户A 的记忆应保持独立，实际: " + a3;

        System.out.println("隔离记忆测试通过！");
    }
}
