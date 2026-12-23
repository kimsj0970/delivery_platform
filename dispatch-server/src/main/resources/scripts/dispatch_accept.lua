-- 수락 판정 (원자적으로 한 번에 실행된다: 실행 중에는 다른 요청이 끼어들 수 없다)
-- KEYS[1] = dispatch:order:{orderId}:rider        배정 키 (riderId 또는 CANCELLED)
-- KEYS[2] = dispatch:rider:{riderId}:active       이 라이더의 진행 중 배달 건수
-- ARGV[1] = riderId, ARGV[2] = 최대 동시 배달 건수
local owner = redis.call('GET', KEYS[1])
if owner == 'CANCELLED' then
  return -3  -- 취소된 콜
end
if owner then
  return 0   -- 이미 다른 라이더가 가져감
end
local active = tonumber(redis.call('GET', KEYS[2]) or '0')
if active >= tonumber(ARGV[2]) then
  return -1  -- 라이더 한도 초과
end
redis.call('SET', KEYS[1], ARGV[1], 'EX', 86400)
redis.call('INCR', KEYS[2])
return 1     -- 배차 성공
