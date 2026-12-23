package lib.messaging.outbox;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * 이벤트를 outbox 테이블에 저장한다. 각 서비스의 XxxEventPort 구현이 이것만 호출하면 된다.
 *
 * Kafka로 바로 보내지 않는 이유: DB 커밋과 Kafka 전송은 한 트랜잭션으로 묶을 수 없어서,
 * "업무 데이터는 저장됐는데 이벤트는 안 나감" 또는 그 반대가 생길 수 있기 때문이다.
 * 커밋이 끝나면 OutboxPublisher가 바로 보내고, 실패한 것은 OutboxRelayScheduler가 다시 보낸다.
 *
 * MANDATORY: 업무 트랜잭션 밖에서 부르면 예외 (업무 데이터와 같은 트랜잭션이어야 의미가 있다)
 */
@RequiredArgsConstructor
public class OutboxAppender {

    private final OutboxEventRepository outboxRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final JsonMapper jsonMapper;

    @Transactional(propagation = Propagation.MANDATORY)
    public void append(String topic, String key, String eventType, Object payload) {
        OutboxEvent outbox = outboxRepository.save(
                OutboxEvent.create(topic, key, eventType, jsonMapper.writeValueAsString(payload)));

        // 커밋 후 발행 신호 (롤백되면 OutboxPublisher에 전달되지 않는다)
        applicationEventPublisher.publishEvent(new OutboxSavedEvent(OutboxMessage.from(outbox)));
    }
}
