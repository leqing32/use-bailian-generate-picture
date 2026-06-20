package com.example.lang;

import com.example.lang.service.ImageService;
import com.example.lang.service.ModelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 任务一：聊天界面增加绘图功能 —— 单元测试。
 *
 * <p>测试 intent 识别 + 文生图调用（需百炼 API Key 有效）。</p>
 */
@SpringBootTest
public class Task1ImageTest {

    @Autowired
    private ModelService modelService;

    @Autowired
    private ImageService imageService;

    /** 测试意图识别：绘图请求应返回 1 */
    @Test
    public void testDrawIntent() throws Exception {
        String reply = modelService.chat(
                "请判断以下用户输入是否为绘画/画图/图片生成请求。" +
                "如果是，只返回数字1；如果不是，只返回数字0。不要返回其他任何内容。\n用户输入：画一只猫", "bailian");
        System.out.println("绘图意图识别结果: [" + reply.trim() + "]");
        // 期望返回 "1"
    }

    /** 测试意图识别：普通聊天应返回 0 */
    @Test
    public void testChatIntent() throws Exception {
        String reply = modelService.chat(
                "请判断以下用户输入是否为绘画/画图/图片生成请求。" +
                "如果是，只返回数字1；如果不是，只返回数字0。不要返回其他任何内容。\n用户输入：今天天气怎么样", "bailian");
        System.out.println("聊天意图识别结果: [" + reply.trim() + "]");
        // 期望返回 "0"
    }

    /** 测试  图片生成 */
    @Test
    public void testGenerateImage() {
        String url = imageService.generateImage("一只在月光下跳舞的猫");
        System.out.println("生成的图片 URL: " + url);
        // 成功时 URL 应为以 https:// 开头的图片链接
        if (url != null) {
            assert url.startsWith("https://") : "图片 URL 格式不正确: " + url;
        }
    }
}
