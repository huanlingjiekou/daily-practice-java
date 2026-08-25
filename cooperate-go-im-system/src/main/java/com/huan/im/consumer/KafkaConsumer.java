package com.huan.im.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class KafkaConsumer {

    @KafkaListener(topics = "demo-topic", groupId = "demo-consumer-group")
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        try {
            // 打印接收到的JSON对象
            System.out.println("收到消息: " + record.value());

            // 业务逻辑处理成功后，手动提交offset
            ack.acknowledge();
        } catch (Exception e) {
            System.err.println("消息处理失败: " + e.getMessage());
            // 异常时不提交，下次重启会重新消费
        }
    }
}
