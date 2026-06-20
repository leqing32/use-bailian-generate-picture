package com.example.lang.service;

import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LLM 服务 —— 同时支持 Ollama（本地）和阿里百炼（云端）。
 *
 * <p>两个模型均通过 OpenAI 兼容接口调用，由 modelId 区分路由。</p>
 */
@Service
public class ModelService {

    /** 模型实例缓存 */
    private final Map<String, OpenAiChatModel> models = new ConcurrentHashMap<>();
    /** 模型元信息 */
    private final Map<String, ModelInfo> meta = new LinkedHashMap<>();

    @Value("${app.llm.default-model:ollama}")
    private String defaultModelId;

    // ---- Bailian ----
    @Value("${app.llm.bailian.base-url}")
    private String bailianBaseUrl;
    @Value("${app.llm.bailian.api-key}")
    private String bailianApiKey;
    @Value("${app.llm.bailian.model-name}")
    private String bailianModelName;

    // ---- Ollama ----
    @Value("${app.llm.ollama.base-url}")
    private String ollamaBaseUrl;
    @Value("${app.llm.ollama.api-key}")
    private String ollamaApiKey;
    @Value("${app.llm.ollama.model-name}")
    private String ollamaModelName;

    @Value("${app.llm.timeout:120000}")
    private long timeoutMs;

    @PostConstruct
    public void init() {
        // 注册元信息
        meta.put("ollama",  new ModelInfo("ollama",  "Ollama",  ollamaModelName,  "本地", "离线 · 快速 · 隐私保护"));
        meta.put("bailian", new ModelInfo("bailian", "通义千问", bailianModelName, "云端", "百炼平台 · 多模型 · 高并发"));

        // Ollama 实例（懒初始化）
        models.put("ollama", buildModel(ollamaBaseUrl, ollamaApiKey, ollamaModelName));
        // Bailian 实例（懒初始化）
        models.put("bailian", buildModel(bailianBaseUrl, bailianApiKey, bailianModelName));

        System.out.println("ModelService 就绪，默认模型: " + defaultModelId
                + "，可用: " + String.join(", ", meta.keySet()));
    }

    /** 构造 OpenAI 兼容模型 */
    private OpenAiChatModel buildModel(String baseUrl, String apiKey, String modelName) {
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(0.7)
                .timeout(Duration.ofMillis(timeoutMs))
                .build();
    }

    /**
     * 聊天入口。
     * @param message 用户消息
     * @param modelId 模型标识（ollama / bailian），为空则使用默认模型
     */
    public String chat(String message, String modelId) throws Exception {
        String id = (modelId == null || modelId.isBlank()) ? defaultModelId : modelId.toLowerCase();
        OpenAiChatModel m = models.get(id);
        if (m == null) {
            throw new IllegalArgumentException("未知模型: " + id + "，可用: " + String.join(", ", meta.keySet()));
        }
        return m.chat(message);
    }

    /** 向后兼容：无 modelId 时走默认模型 */
    public String chat(String message) throws Exception {
        return chat(message, null);
    }

    /** 可用模型列表 */
    public List<ModelInfo> getAvailableModels() {
        return new ArrayList<>(meta.values());
    }

    /** 默认模型 ID */
    public String getDefaultModel() {
        return defaultModelId;
    }

    /** 模型元信息 */
    public static class ModelInfo {
        private final String id;
        private final String name;
        private final String description;
        private final String type;
        private final String features;

        public ModelInfo(String id, String name, String description, String type, String features) {
            this.id = id; this.name = name; this.description = description;
            this.type = type; this.features = features;
        }
        public String getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getType() { return type; }
        public String getFeatures() { return features; }
    }
}
