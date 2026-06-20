package com.example.lang.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ConfigCheckController {

    @Value("${app.llm.timeout:NOT_SET}")
    private String llmTimeout;

    @Value("${app.llm.bailian.model-name:NOT_SET}")
    private String modelName;

    @Value("${app.llm.bailian.base-url:NOT_SET}")
    private String baseUrl;

    @GetMapping("/config-check")
    public String checkConfig() {
        return "超时: " + llmTimeout + "ms\n" +
               "模型: " + modelName + "\n" +
               "接口: " + baseUrl;
    }
}
