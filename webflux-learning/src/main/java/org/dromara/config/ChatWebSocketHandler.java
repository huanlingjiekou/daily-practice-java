package org.dromara.config;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class ChatWebSocketHandler implements WebSocketHandler {

    // 线程安全集合，存储所有活跃的 WebSocket 会话
    private final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        // 1. 新连接加入会话池
        sessions.add(session);
        System.out.println("[连接建立] 会话ID: " + session.getId());

        // 2. 处理客户端发送的消息流
        return session.receive() // 获取客户端发来的消息流 Flux<WebSocketMessage>
                .flatMap(message -> processMessage(message, session))
                .doFinally(signal -> {
                    // 3. 连接关闭时清理会话，防止内存泄漏
                    sessions.remove(session);
                    System.out.println("[连接关闭] 会话ID: " + session.getId());
                })
                .then();
    }

    // 处理单条消息
    private Mono<Void> processMessage(WebSocketMessage message, WebSocketSession sender) {
        if (message.getType() == WebSocketMessage.Type.TEXT) {
            String payload = message.getPayloadAsText();
            System.out.println("[收到消息] 来自 " + sender.getId() + ": " + payload);
            return broadcast(payload, sender); // 广播消息
        }
        return Mono.empty();
    }

    // 广播消息给所有其他用户
    private Mono<Void> broadcast(String message, WebSocketSession sender) {
        String formattedMsg = String.format("[用户 %s]: %s", sender.getId(), message);
        return Flux.fromIterable(sessions)
                .filter(session -> !session.equals(sender)) // 排除发送者自己
                .flatMap(session -> session.send(
                        Mono.just(session.textMessage(formattedMsg))
                ))
                .then();
    }
}
