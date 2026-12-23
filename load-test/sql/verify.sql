-- 테스트 후 DB 확인. 첫 쿼리는 결과가 한 줄도 없어야 정상
-- (한 주문에 배정 이벤트가 2건 이상이면 라이더가 중복 배정된 것)
SELECT event_key AS order_id, COUNT(*) AS assigned_events
FROM dispatch_db.p_outbox
WHERE event_type = 'RiderAssigned'
GROUP BY event_key
HAVING COUNT(*) > 1;

-- 최근 배차 5건의 상태
SELECT BIN_TO_UUID(order_id) AS order_id, BIN_TO_UUID(rider_id) AS rider_id, status, requested_at, assigned_at
FROM dispatch_db.p_dispatch
ORDER BY requested_at DESC
LIMIT 5;
