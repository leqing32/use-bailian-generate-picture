//package com.example.lang;
//
//import dev.langchain4j.model.ollama.OllamaChatModel;
//import java.time.Duration;
////测试本地模型响应时间
//public class MeasureTimeTest {
//    public static void main(String[] args) {
//        OllamaChatModel model = OllamaChatModel.builder()
//                .baseUrl("http://localhost:11434")
//                .modelName("gemma4:e4b")
//                .timeout(Duration.ofSeconds(300))
//                .build();
//
//        long start = System.currentTimeMillis();
//        System.out.println("开始请求...");
//
//        String response = model.chat("hi");
//
//        long end = System.currentTimeMillis();
//        System.out.println("回复: " + response);
//        System.out.println("实际耗时: " + (end - start) + " 毫秒 = " + (end - start)/1000 + " 秒");
//    }
//}