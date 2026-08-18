package org.dromara.listener;

import org.dromara.config.ChatWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageListener implements MessageListener {

    @Autowired
    private ChatWebSocketHandler wsHandler;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        // 1. 将 Redis 推送过来的字节数组转换为 JSON 字符串
        String jsonPayload = new String(message.getBody());

        // 2. 直接将完整的 JSON 交给 Handler 处理
        // Handler 内部会统一使用 ObjectMapper 解析出 groupId 并路由给本地 Session
        wsHandler.pushToLocalGroup(jsonPayload);
    }
}
