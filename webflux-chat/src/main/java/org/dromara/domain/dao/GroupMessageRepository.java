package org.dromara.domain.dao;

import org.dromara.domain.po.GroupMessage;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface GroupMessageRepository extends ReactiveCrudRepository<GroupMessage, Long> {
    // 根据群组ID查询大于指定序列号的消息（用于断线补偿拉取）
    Flux<GroupMessage> findByGroupIdAndServerSeqGreaterThanOrderByServerSeqAsc(String groupId, Long serverSeq);
}
