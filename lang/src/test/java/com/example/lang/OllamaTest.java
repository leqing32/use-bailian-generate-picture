//package com.example.lang;
//
//import dev.langchain4j.model.ollama.OllamaChatModel;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//@SpringBootTest
//public class OllamaTest {
//
//    @Autowired
//    private OllamaChatModel ollamaModel;
//
//    @Test
//    public void testOllama() {
//        try {
//            System.out.println("开始测试 Ollama 本地模型...");
//
//            String answer = ollamaModel.chat("你好，请简单介绍一下自己");
//
//            System.out.println("Ollama 回复: " + answer);
//            System.out.println("测试成功！");
//
//        } catch (Exception e) {
//            System.err.println("测试失败: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//
//    @Test
//    public void testMultiTurn() {
//        System.out.println("测试多轮对话...");
//
//        String question1 = "什么是Java？";
//        String answer1 = ollamaModel.chat(question1);
//        System.out.println("问: " + question1);
//        System.out.println("答: " + answer1);
//
//        String question2 = "它和Python有什么区别？";
//        String answer2 = ollamaModel.chat(question2);
//        System.out.println("问: " + question2);
//        System.out.println("答: " + answer2);
//    }
//}