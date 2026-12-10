-- 1.参数列表
-- 1.1.票档id
local ticketId = ARGV[1]
-- 1.2.用户id
local userId = ARGV[2]
-- 1.3.订单id
local orderId = ARGV[3]

-- 2.数据key
local stockKey = 'seckill:stock:' .. ticketId
local orderKey = 'seckill:order:' .. ticketId
local beginKey = 'seckill:begin:' .. ticketId
local endKey = 'seckill:end:' .. ticketId

-- 3.库存不存在，说明票档未初始化，返回5
local stock = redis.call('get', stockKey)
if not stock then
    return 5
end

-- 4.校验抢票时间
local now = tonumber(redis.call('time')[1])
local beginTime = redis.call('get', beginKey)
if beginTime and now < tonumber(beginTime) then
    return 3
end
local endTime = redis.call('get', endKey)
if endTime and now > tonumber(endTime) then
    return 4
end

-- 5.判断库存是否充足
if tonumber(stock) <= 0 then
    return 1
end

-- 6.一人一档：判断用户是否已经购买
if redis.call('sismember', orderKey, userId) == 1 then
    return 2
end

-- 7.原子扣减库存并记录用户
redis.call('incrby', stockKey, -1)
redis.call('sadd', orderKey, userId)

-- 8.发送订单消息到Stream
redis.call('xadd', 'stream.ticket.orders', '*', 'userId', userId, 'ticketId', ticketId, 'id', orderId)
return 0
