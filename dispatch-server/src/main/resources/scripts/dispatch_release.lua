-- 정리 (DB 확정에 실패했을 때 수락 판정을 되돌린다)
-- KEYS[1] = dispatch:order:{orderId}:rider, KEYS[2] = dispatch:rider:{riderId}:active
-- ARGV[1] = riderId
if redis.call('GET', KEYS[1]) == ARGV[1] then
  redis.call('DEL', KEYS[1])
  if tonumber(redis.call('GET', KEYS[2]) or '0') > 0 then
    redis.call('DECR', KEYS[2])
  end
  return 1
end
return 0     -- 이미 다른 값 → 건드리지 않음
