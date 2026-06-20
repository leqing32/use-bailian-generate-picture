package com.example.lang.controller;

import com.example.lang.service.ImageService;
import com.example.lang.service.MemoryChatAssistant;
import com.example.lang.service.ModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 任务一：聊天 + 绘图控制器。
 *
 * <p>接收用户消息，先通过大模型判断是否为绘图意图：
 * <ul>
 *   <li>是绘图意图 → 调用 qwen3-omni-flash-realtime 多模态模型生成图片，返回图片 URL</li>
 *   <li>否 → 走普通聊天逻辑，返回文字</li>
 * </ul>
 * 前端根据返回数据中的 {@code type} 字段区分渲染方式。</p>
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ImageChatController {

    @Autowired
    private ModelService modelService;

    @Autowired
    private ImageService imageService;

    @Autowired
    private MemoryChatAssistant memoryChat;

    /** 意图识别提示词 */
    private static final String INTENT_PROMPT =
            "请判断以下用户输入是否为绘画/画图/图片生成请求（即用户想生成一张图片）。" +
            "如果是，只返回数字1；如果不是，只返回数字0。不要返回其他任何内容。\n用户输入：";

    /**
     * 智能聊天接口：自动识别绘图意图。
     * @param message 用户消息
     * @param model   模型标识（可选，默认使用 ModelService 默认值）
     */
    @GetMapping("/chat2")
    public Map<String, Object> chat2(
            @RequestParam String message,
            @RequestParam(defaultValue = "") String model) {

        Map<String, Object> resp = new HashMap<>();
        long start = System.currentTimeMillis();

        try {
            // 1. 意图识别：用大模型判断是否为绘图请求
            String intent = modelService.chat(INTENT_PROMPT + message, model);
            boolean isDraw = intent != null && intent.trim().equals("1");

            if (isDraw) {
                // 2. 绘图请求 → 调用 qwen3-omni-flash-realtime 生成图片
                System.out.println("检测到绘图意图: " + message);
                String imageUrl = imageService.generateImage(message);

                if (imageUrl != null) {
                    resp.put("success", true);
                    resp.put("type", "image");
                    resp.put("message", imageUrl);
                    resp.put("prompt", message);
                } else {
                    resp.put("success", false);
                    resp.put("type", "text");
                    resp.put("message", "图片生成失败，请稍后重试。");
                }
            } else {
                // 3. 普通聊天（带记忆）
                String reply = memoryChat.chat(message);
                resp.put("success", true);
                resp.put("type", "text");
                resp.put("message", reply);
            }

            resp.put("duration", (System.currentTimeMillis() - start) + "ms");

        } catch (Exception e) {
            resp.put("success", false);
            resp.put("type", "text");
            resp.put("message", "请求失败: " + e.getMessage());
        }
        return resp;
    }
}
