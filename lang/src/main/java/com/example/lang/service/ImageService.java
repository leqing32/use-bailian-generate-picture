package com.example.lang.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 任务一：图像生成服务 —— 对接通义万相（Wanxiang）文生图接口。
 */
@Service
public class ImageService { // 补全类声明

    // 补全常量与成员变量定义
    private static final String WANXIANG_URL =
            "https://dashscope.aliyuncs.com/api/v1/services/aigc/text2image/image-synthesis";
    private static final String TASK_QUERY_URL =
            "https://dashscope.aliyuncs.com/api/v1/tasks/";

    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${app.llm.bailian.api-key}")
    private String apiKey;

    /**
     * 生成图片，返回图片 URL。如果生成失败返回 null。
     */
    public String generateImage(String prompt) {
        try {
            // 1. 提交任务
            Map<String, Object> body = Map.of(
                    "model", "wanx-v1",
                    "input", Map.of("prompt", prompt),
                    "parameters", Map.of("size", "1024*1024", "n", 1)
            );

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-DashScope-Async", "enable");

            ResponseEntity<String> resp = rest.postForEntity(WANXIANG_URL,
                    new HttpEntity<>(body, headers), String.class);

            JsonNode root = mapper.readTree(resp.getBody());
            String taskId = root.path("output").path("task_id").asText();
            if (taskId.isEmpty()) {
                System.err.println("Wanxiang: 未获取到 task_id, response=" + resp.getBody());
                return null;
            }
            System.out.println("Wanxiang: task_id=" + taskId);

            // 2. 轮询（增强版）
            int maxRetries = 120; // 最大等待时间，30S不够
            for (int i = 0; i < maxRetries; i++) {
                Thread.sleep(i < 10 ? 1000 : 2000);

                ResponseEntity<String> pollResp;
                try {
                    pollResp = rest.exchange(TASK_QUERY_URL + taskId,
                            HttpMethod.GET, new HttpEntity<>(headers), String.class);
                } catch (Exception e) {
                    System.err.println("Wanxiang 轮询HTTP异常: " + e.getMessage());
                    continue;
                }

                if (!pollResp.getStatusCode().is2xxSuccessful()) {
                    System.err.println("Wanxiang 轮询非200: status="
                            + pollResp.getStatusCode() + ", body=" + pollResp.getBody());
                    continue;
                }

                JsonNode pollRoot = mapper.readTree(pollResp.getBody());
                String status = pollRoot.path("output").path("task_status").asText();

                if ("SUCCEEDED".equals(status)) { //  修正
                    String url = pollRoot.path("output").path("results")
                            .get(0).path("url").asText();
                    System.out.println("Wanxiang 成功: " + url);
                    return url;
                } else if ("FAILED".equals(status)) {
                    System.err.println("Wanxiang FAILED: " + pollResp.getBody());
                    return null;
                }
                // PENDING / RUNNING 继续轮询
            }
            System.err.println("Wanxiang 轮询超时(120s), task_id=" + taskId);
            return null;

        } catch (Exception e) {
            System.err.println("Wanxiang 调用异常: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}