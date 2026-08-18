package org.dromara.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

@Component
public class ReactiveJsonUtils {

    private final ObjectMapper objectMapper;
    private final Scheduler jsonScheduler;

    public ReactiveJsonUtils(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        // 使用一个专门的弹性线程池来处理序列化
        this.jsonScheduler = Schedulers.boundedElastic();
    }

    /**
     * 将任意对象响应式地序列化为 JSON 字符串。
     * 序列化操作会在独立的线程池执行，避免阻塞 Netty 的 Event Loop。
     *
     * @param obj 要序列化的对象
     * @return 包含 JSON 字符串的 Mono
     */
    public Mono<String> toJson(Object obj) {
        return Mono.fromCallable(() -> objectMapper.writeValueAsString(obj))
                .subscribeOn(jsonScheduler);
    }
}
