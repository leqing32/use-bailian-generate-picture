//package com.example.lang;
//
//import dev.langchain4j.model.openai.OpenAiChatModel;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//@SpringBootTest
//public class LLMtest {
//    /**
//     * GPT-4o-mini 语言模型接入测试
//     * 使用 LangChain4j 官方提供的演示密钥（有限额，仅供测试）
//     */
////    @Test
////    public void testGPTDemo() {
////        // 初始化模型
////        OpenAiChatModel model = OpenAiChatModel.builder()
////                // 官方演示代理服务器
////                .baseUrl("http://langchain4j.dev/demo/openai/v1")
////                // 演示密钥，设为 "demo" 时可省略 baseUrl
////                .apiKey("demo")
////                // 模型名称
////                .modelName("gpt-4o-mini")
////                .build();
////
////        // 向大模型提问
////        String answer = model.chat("你好，请介绍一下你自己");
////        System.out.println(answer);
////    }
//
//    @Autowired
//    private OpenAiChatModel openAiChatModel;
//
//    @Test
//    public void testSpringBoot() {
//        String answer = openAiChatModel.chat("广州应用科技学院");
//        System.out.println(answer);
//    }
//
//}