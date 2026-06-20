package com.example.lang;

import com.example.lang.service.Assistant;
import com.example.lang.service.MemoryChatAssistant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 任务三/四：多轮对话记忆实现 —— 单元测试。
 *
 * 通过 {@link MemoryChatAssistant}（整合 AIService + MessageWindowChatMemory）
 * 验证大模型能够记住上下文，实现连续对话。
 *

 */
@SpringBootTest
public class Task3MemoryTest {

    @Autowired
    private MemoryChatAssistant memoryChat;

    // 任务三（手动拼接上下文）与下面的任务三/四（AIService+ChatMemory）
    // 是两种实现方式，此处使用 AIService+ChatMemory 方式。

    @Test
    public void testMultiTurnMemory() {
        // 第一轮：告诉模型身份
        String r1 = memoryChat.chat("我是 iwei");
        System.out.println("第一轮回复: " + r1);
        assert r1 != null && !r1.isEmpty();

        // 第二轮：询问身份 —— 应能回忆起 "iwei"
        String r2 = memoryChat.chat("我是谁");
        System.out.println("第二轮回复: " + r2);
        assert r2 != null && r2.contains("iwei") :
            "第二轮应能记住用户身份，实际回复: " + r2;

        // 第三轮：扩展测试 —— 应能回忆起对话历史
        String r3 = memoryChat.chat("我刚才说了什么？");
        System.out.println("第三轮回复: " + r3);
        assert r3 != null && !r3.isEmpty() : "第三轮回复不应为空";
    }
}
