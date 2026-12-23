package lib.messaging.consumer;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 컨슈머 중복 처리 방지. Kafka는 같은 메시지를 두 번 줄 수 있다(at-least-once).
 *
 *   if (!guard.firstTime(eventId, eventType)) return;   // 이미 처리한 이벤트
 *   ... 업무 처리 ...                                     // 같은 트랜잭션
 *
 * - 처리 기록(p_processed_event)과 업무 변경이 한 트랜잭션이라, 처리 중 실패하면 기록도 같이 롤백된다
 * - 같은 이벤트가 동시에 두 번 처리되면 늦은 쪽이 PK 중복으로 롤백 → 재시도 때 "이미 처리"로 건너뛴다
 */
@RequiredArgsConstructor
public class ProcessedEventGuard {

    private final ProcessedEventRepository processedEventRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public boolean firstTime(UUID eventId, String eventType) {
        if (processedEventRepository.existsById(eventId)) {
            return false;
        }
        processedEventRepository.save(ProcessedEvent.of(eventId, eventType));
        return true;
    }
}
