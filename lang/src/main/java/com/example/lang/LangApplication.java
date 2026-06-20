package com.example.lang;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 哈吉米 AI 智能助手 —— 启动类。
 * <p>Spring Boot + LangChain4j + MyBatis-Plus 整合入口。</p>
 */
@SpringBootApplication
@MapperScan("com.example.lang.mapper")
public class LangApplication {

    public static void main(String[] args) {
        SpringApplication.run(LangApplication.class, args);
    }

}
