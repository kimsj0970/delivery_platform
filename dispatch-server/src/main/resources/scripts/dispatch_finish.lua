-- 배달 완료: 라이더 진행 건수 -1 (0 아래로 내려가지 않게)
-- KEYS[1] = dispatch:rider:{riderId}:active
local active = tonumber(redis.call('GET', KEYS[1]) or '0')
if active > 0 then
  return redis.call('DECR', KEYS[1])
end
return 0
