package com.huan.im.comtroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.kafka.core.KafkaTemplate;


import java.util.HashMap;
import java.util.Map;

@RestController
public class KafkaProducerController {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC_NAME = "demo-topic";

    @GetMapping("/message")
    public String sendMsg(@RequestParam String msg) {
        // 构造一个简单的JSON对象(这里用Map代替实体类，方便演示)
        Map<String, Object> jsonPayload = new HashMap<>();
        jsonPayload.put("content", msg);
        jsonPayload.put("timestamp", System.currentTimeMillis());

        // 异步发送消息
        kafkaTemplate.send(TOPIC_NAME, jsonPayload);
        return "消息已发送: " + msg;
    }
}
