//package com.example.lang;
//
//import dev.langchain4j.model.openai.OpenAiChatModel;
//import org.junit.jupiter.api.Test;
//
//public class SimpleDeepSeekTest {
//
//    @Test
//    public void testDeepSeekDirect() {
//        try {
//            // 直接从代码创建模型，不依赖 Spring
//            OpenAiChatModel model = OpenAiChatModel.builder()
//                    .baseUrl("https://api.deepseek.com")
//                    .apiKey("sk-6f25a85cd30241f8a4f7bcc132865783")  // 直接填入你的 API Key
//                    .modelName("deepseek-chat")
//                    .build();
//
//            String answer = model.chat("你好，请简单介绍一下自己");
//            System.out.println("DeepSeek回复: " + answer);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//}