package lib.messaging;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;

import java.nio.charset.StandardCharsets;

/**
 * Kafka 메시지 헤더 이름 (헤더 방식: 메타데이터는 헤더, value는 payload JSON만)
 *
 *   eventId   : outbox ID. 컨슈머가 processed_event로 중복을 거르는 기준
 *   eventType : 한 토픽 안의 이벤트 종류 (OrderCreated, RiderAssigned …)
 */
public final class EventHeaders {

    private EventHeaders() {}

    public static final String EVENT_ID = "eventId";
    public static final String EVENT_TYPE = "eventType";

    // 헤더 값을 문자열로 꺼낸다. 없으면 null
    public static String read(ConsumerRecord<?, ?> record, String name) {
        Header header = record.headers().lastHeader(name);
        return header == null ? null : new String(header.value(), StandardCharsets.UTF_8);
    }
}
