package com.example.lang;

import com.example.lang.service.Assistant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 任务二：使用 AIService 构建聊天服务 —— 单元测试。
 *
 * <p>AIService 自动完成 LLM 调用输入输出的转换，
 * 开发者只需定义接口方法即可调用大模型。</p>
 */
@SpringBootTest
public class Task2AIServiceTest {

    @Autowired
    private Assistant assistant;

    @Test
    public void testAssistantChat() {
        String reply = assistant.chat("你好，请用一句话介绍你自己");
        System.out.println("AIService 回复: " + reply);
        assert reply != null && !reply.isEmpty() : "回复不应为空";
    }
}
