package com.huan.im;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableDubbo(scanBasePackages = "com.huan.im.dubbo")
public class GoImSystem {
    public static void main(String[] args) {

        SpringApplication.run(GoImSystem.class);
    }
}
