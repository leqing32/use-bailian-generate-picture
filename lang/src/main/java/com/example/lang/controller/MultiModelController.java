package com.example.lang.controller;

import com.example.lang.service.ModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一聊天接口 —— 支持 Ollama（本地）和阿里百炼（云端）。
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MultiModelController {

    @Autowired
    private ModelService modelService;

    /** 可用模型列表 */
    @GetMapping("/models")
    public Map<String, Object> getModels() {
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("models", modelService.getAvailableModels());
        resp.put("defaultModel", modelService.getDefaultModel());
        return resp;
    }

    /** 聊天 */
    @GetMapping("/chat")
    public Map<String, Object> chat(
            @RequestParam String message,
            @RequestParam(defaultValue = "") String model) {

        long start = System.currentTimeMillis();
        Map<String, Object> resp = new HashMap<>();
        try {
            String reply = modelService.chat(message, model);
            resp.put("success", true);
            resp.put("message", reply);
            resp.put("model", model.isEmpty() ? modelService.getDefaultModel() : model);
            resp.put("duration", (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            resp.put("success", false);
            resp.put("error", e.getMessage());
            resp.put("message", "请求失败: " + e.getMessage());
        }
        return resp;
    }
}
