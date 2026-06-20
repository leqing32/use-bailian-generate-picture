package com.example.lang;

import com.example.lang.service.ModelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 阿里百炼平台 API 测试。
 * 需在 application.properties 中配置 app.llm.bailian.api-key。
 */
@SpringBootTest
public class DashScopeTest {

    @Autowired
    private ModelService modelService;

    @Test
    public void testBailian() {
        try {
            System.out.println("测试百炼平台...");
            String answer = modelService.chat("你好，请用一句话介绍自己");
            System.out.println("回复: " + answer);
        } catch (Exception e) {
            System.err.println("调用失败: " + e.getMessage());
        }
    }
}
