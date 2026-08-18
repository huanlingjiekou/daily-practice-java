package org.dromara.domain.po;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;

@Data
@Table("group_messages")
public class GroupMessage {
    @Id
    private Long id;
    private String groupId;
    private String senderId;
    private String content;
    private Long serverSeq;
    private LocalDateTime createTime;
}


