package org.dromara.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dromara.domain.dao.GroupMessageRepository;
import org.dromara.domain.po.GroupMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class ChatWebSocketHandler implements WebSocketHandler {

    @Autowired
    private GroupMessageRepository messageRepository;
    @Autowired
    private ReactiveRedisTemplate<String, String> redisTemplate;

    // 用于 JSON 序列化与反序列化
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 【修复1】本地群组会话池（Key: 群组ID, Value: 该群内的所有 Session）
    private final Map<String, Set<WebSocketSession>> groupSessions = new ConcurrentHashMap<>();

    // 【修复2】记录当前 Session 所在的群组（用于后续消息路由和断线清理）
    private final Map<String, String> sessionGroupMap = new ConcurrentHashMap<>();

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        System.out.println("[连接建立] 会话ID: " + session.getId());

        return session.receive()
                .flatMap(msg -> processMessage(msg, session))
                .doFinally(signal -> {
                    // 【修复3】断线清理：根据 sessionId 找到它所在的群组，并从群组池中安全移除
                    String groupId = sessionGroupMap.remove(session.getId());
                    if (groupId != null) {
                        Set<WebSocketSession> sessions = groupSessions.get(groupId);
                        if (sessions != null) {
                            sessions.remove(session);
                            System.out.println("[连接关闭] 用户离开群组: " + groupId);
                        }
                    }
                })
                .then();
    }

    /**
     * 核心消息路由：支持“首帧协商”加入群组，以及普通消息的持久化
     */
    private Mono<Void> processMessage(WebSocketMessage msg, WebSocketSession session) {
        if (msg.getType() != WebSocketMessage.Type.TEXT) return Mono.empty();

        try {
            String payload = msg.getPayloadAsText();
            Map<String, Object> json = objectMapper.readValue(payload, Map.class);
            String type = (String) json.get("type");

            // 【首帧协商】如果是加入群组的指令，动态绑定上下文
            if ("joinGroup".equals(type)) {
                String groupId = (String) json.get("targetId");
                sessionGroupMap.put(session.getId(), groupId);
                groupSessions.computeIfAbsent(groupId, k -> ConcurrentHashMap.newKeySet()).add(session);
                System.out.println("用户 " + session.getId() + " 动态加入了群组: " + groupId);
                return Mono.empty();
            }

            // 普通聊天消息：必须先绑定群组才能发送
            if ("chat".equals(type)) {
                String currentGroupId = sessionGroupMap.get(session.getId());
                if (currentGroupId == null) {
                    System.err.println("用户未加入群组就发送消息，已拦截！");
                    return Mono.empty();
                }
                return processAndSave((String) json.get("content"), session, currentGroupId);
            }
        } catch (Exception e) {
            System.err.println("消息解析失败: " + e.getMessage());
        }
        return Mono.empty();
    }

    /**
     * 处理并持久化消息
     */
    private Mono<Void> processAndSave(String content, WebSocketSession session, String groupId) {
        GroupMessage dbMsg = new GroupMessage();
        dbMsg.setGroupId(groupId);
        dbMsg.setSenderId(session.getId());
        dbMsg.setContent(content);
        // 【修复4】生产环境这里必须用 Redis INCR 生成全局序列号，单机测试可用 UUID 或时间戳
        dbMsg.setServerSeq(System.currentTimeMillis());

        // 先入库，再发 Redis 广播
        return messageRepository.save(dbMsg)
                .flatMap(saved -> {
                    try {
                        // 【修复5】使用 JSON 格式广播，彻底解决特殊字符导致的解析崩溃问题
                        String jsonMsg = objectMapper.writeValueAsString(saved);

                        return redisTemplate.convertAndSend("ws:group:chat", jsonMsg);
                    } catch (Exception e) {
                        return Mono.error(e);
                    }
                })
                .then();
    }

    /**
     * 供 Redis 监听器回调使用：将消息推送给本地指定群组的所有在线用户
     */
    public void pushToLocalGroup(String jsonMsg) {
        try {
            Map<String, Object> msgMap = objectMapper.readValue(jsonMsg, Map.class);
            String groupId = (String) msgMap.get("groupId");

            Set<WebSocketSession> sessions = groupSessions.get(groupId);
            if (sessions == null || sessions.isEmpty()) return;

            Flux.fromIterable(sessions)
                    .filter(WebSocketSession::isOpen)
                    .flatMap(session -> session.send(
                            Mono.just(session.textMessage(jsonMsg))
                    ))
                    // 【修复6】在 Redis 回调中必须主动 subscribe，但要加上异常捕获防止阻断监听线程
                    .subscribe(
                            null,
                            e -> System.err.println("向客户端推送消息失败: " + e.getMessage())
                    );
        } catch (Exception e) {
            System.err.println("Redis 消息解析失败: " + e.getMessage());
        }
    }
}
