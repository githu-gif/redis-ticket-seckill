-- 取消订单：释放 Redis 库存并移除一人一档标记
-- KEYS[1] = seckill:order:{ticketId}
-- KEYS[2] = seckill:stock:{ticketId}
-- ARGV[1] = userId
redis.call('SREM', KEYS[1], ARGV[1])
if redis.call('EXISTS', KEYS[2]) == 1 then
    redis.call('INCR', KEYS[2])
end
return 1
