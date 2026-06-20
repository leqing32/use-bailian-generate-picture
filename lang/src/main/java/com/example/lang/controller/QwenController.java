package com.example.lang.controller;

import com.example.lang.service.ModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 聊天接口（兼容旧版 /qwen/chat 路径）。
 */
@RestController
public class QwenController {

    @Autowired
    private ModelService modelService;

    @GetMapping("/qwen/chat")
    public String chat(@RequestParam String message) {
        try {
            return modelService.chat(message);
        } catch (Exception e) {
            return "请求失败: " + e.getMessage();
        }
    }
}
