package org.dromara.controller;

import org.dromara.domain.dao.GroupMessageRepository;
import org.dromara.domain.po.GroupMessage;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final GroupMessageRepository messageRepository;

    public MessageController(GroupMessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    /**
     * 客户端断线重连后，拉取离线消息（偏移量同步）
     * @param groupId 群组ID
     * @param lastSeq 客户端本地记录的最后一条消息序列号
     */
    @GetMapping("/sync")
    public Flux<GroupMessage> syncOfflineMessages(
            @RequestParam("groupId") String groupId,
            @RequestParam(value = "lastSeq",defaultValue = "0") Long lastSeq) {

        // 直接从 R2DBC Repository 查出大于 lastSeq 的消息，按 seq 升序排列
        // 数据库的联合索引 (group_id, server_seq) 会让这个查询极其迅速
        Flux<GroupMessage> res = messageRepository.findByGroupIdAndServerSeqGreaterThanOrderByServerSeqAsc(groupId, lastSeq);

        return res;
    }
}
