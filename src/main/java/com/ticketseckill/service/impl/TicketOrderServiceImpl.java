package com.ticketseckill.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ticketseckill.dto.Result;
import com.ticketseckill.dto.TicketOrderVO;
import com.ticketseckill.entity.Show;
import com.ticketseckill.entity.Ticket;
import com.ticketseckill.entity.TicketOrder;
import com.ticketseckill.mapper.TicketOrderMapper;
import com.ticketseckill.service.IShowService;
import com.ticketseckill.service.ITicketOrderService;
import com.ticketseckill.service.ITicketService;
import com.ticketseckill.utils.RedisIdWorker;
import com.ticketseckill.utils.UserHolder;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import static com.ticketseckill.utils.RedisConstants.LOCK_ORDER_KEY;
import static com.ticketseckill.utils.RedisConstants.ORDER_CONSUMER_NAME;
import static com.ticketseckill.utils.RedisConstants.ORDER_GROUP_NAME;
import static com.ticketseckill.utils.RedisConstants.ORDER_STREAM_KEY;
import static com.ticketseckill.utils.RedisConstants.SECKILL_ORDER_KEY;
import static com.ticketseckill.utils.RedisConstants.SECKILL_STOCK_KEY;

/**
 * 票务订单服务实现：Lua 原子扣减库存 + Redis Stream 异步落库
 */
@Slf4j
@Service
public class TicketOrderServiceImpl extends ServiceImpl<TicketOrderMapper, TicketOrder> implements ITicketOrderService {

    @Resource
    private ITicketService ticketService;

    @Resource
    private IShowService showService;

    @Resource
    private RedisIdWorker redisIdWorker;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;
    private static final DefaultRedisScript<Long> CANCEL_SCRIPT;

    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(new ClassPathResource("seckill.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);

        CANCEL_SCRIPT = new DefaultRedisScript<>();
        CANCEL_SCRIPT.setLocation(new ClassPathResource("cancel.lua"));
        CANCEL_SCRIPT.setResultType(Long.class);
    }

    private static final ExecutorService SECKILL_ORDER_EXECUTOR = Executors.newSingleThreadExecutor();

    /** 应用关闭时用于结束消费线程，避免连接已销毁后仍不断重试 */
    private volatile boolean running = true;

    @PostConstruct
    private void init() {
        // 创建消费组，已存在时会抛异常，忽略即可
        try {
            stringRedisTemplate.opsForStream()
                    .createGroup(ORDER_STREAM_KEY, ReadOffset.from("0"), ORDER_GROUP_NAME);
            log.info("已创建订单消费组 {}", ORDER_GROUP_NAME);
        } catch (Exception e) {
            log.info("订单消费组已存在");
        }
        SECKILL_ORDER_EXECUTOR.submit(new TicketOrderHandler());
    }

    @PreDestroy
    public void destroy() {
        running = false;
        SECKILL_ORDER_EXECUTOR.shutdownNow();
    }

    private class TicketOrderHandler implements Runnable {

        @Override
        public void run() {
            while (running) {
                try {
                    List<MapRecord<String, Object, Object>> list = stringRedisTemplate.opsForStream().read(
                            Consumer.from(ORDER_GROUP_NAME, ORDER_CONSUMER_NAME),
                            StreamReadOptions.empty().count(1).block(Duration.ofSeconds(2)),
                            StreamOffset.create(ORDER_STREAM_KEY, ReadOffset.lastConsumed())
                    );
                    if (list == null || list.isEmpty()) {
                        continue;
                    }
                    MapRecord<String, Object, Object> record = list.get(0);
                    Map<Object, Object> value = record.getValue();
                    TicketOrder ticketOrder = BeanUtil.fillBeanWithMap(value, new TicketOrder(), true);
                    createTicketOrder(ticketOrder);
                    stringRedisTemplate.opsForStream()
                            .acknowledge(ORDER_STREAM_KEY, ORDER_GROUP_NAME, record.getId());
                } catch (Exception e) {
                    if (!running) {
                        return;
                    }
                    log.error("处理票务订单异常", e);
                    handlePendingList();
                }
            }
        }

        private void handlePendingList() {
            while (running) {
                try {
                    List<MapRecord<String, Object, Object>> list = stringRedisTemplate.opsForStream().read(
                            Consumer.from(ORDER_GROUP_NAME, ORDER_CONSUMER_NAME),
                            StreamReadOptions.empty().count(1),
                            StreamOffset.create(ORDER_STREAM_KEY, ReadOffset.from("0"))
                    );
                    if (list == null || list.isEmpty()) {
                        break;
                    }
                    MapRecord<String, Object, Object> record = list.get(0);
                    Map<Object, Object> value = record.getValue();
                    TicketOrder ticketOrder = BeanUtil.fillBeanWithMap(value, new TicketOrder(), true);
                    createTicketOrder(ticketOrder);
                    stringRedisTemplate.opsForStream()
                            .acknowledge(ORDER_STREAM_KEY, ORDER_GROUP_NAME, record.getId());
                } catch (Exception e) {
                    if (!running) {
                        return;
                    }
                    log.error("处理待确认票务订单异常", e);
                }
            }
        }
    }

    private void createTicketOrder(TicketOrder ticketOrder) {
        Long userId = ticketOrder.getUserId();
        Long ticketId = ticketOrder.getTicketId();
        RLock redisLock = redissonClient.getLock(LOCK_ORDER_KEY + userId);
        boolean isLock = redisLock.tryLock();
        if (!isLock) {
            log.warn("用户 {} 重复提交，跳过订单 {}", userId, ticketOrder.getId());
            return;
        }
        try {
            // 一人一档：同一用户对同一票档只能购买一次（已取消的订单除外）
            int count = query().eq("user_id", userId).eq("ticket_id", ticketId).ne("status", 4).count();
            if (count > 0) {
                log.warn("用户 {} 已购买票档 {}", userId, ticketId);
                return;
            }
            Ticket ticket = ticketService.getById(ticketId);
            if (ticket == null) {
                log.error("票档 {} 不存在，订单 {} 创建失败", ticketId, ticketOrder.getId());
                return;
            }
            // 数据库库存兜底扣减
            boolean success = ticketService.update()
                    .setSql("stock = stock - 1")
                    .eq("id", ticketId)
                    .gt("stock", 0)
                    .update();
            if (!success) {
                log.warn("票档 {} 库存不足，订单 {} 创建失败", ticketId, ticketOrder.getId());
                return;
            }
            ticketOrder.setShowId(ticket.getShowId());
            ticketOrder.setQuantity(1);
            ticketOrder.setAmount(ticket.getPrice());
            ticketOrder.setStatus(1);
            save(ticketOrder);
        } finally {
            redisLock.unlock();
        }
    }

    @Override
    public Result seckillTicket(Long ticketId) {
        Long userId = UserHolder.getUser().getId();
        long orderId = redisIdWorker.nextId("order");
        Long result = stringRedisTemplate.execute(
                SECKILL_SCRIPT,
                Collections.emptyList(),
                ticketId.toString(), userId.toString(), String.valueOf(orderId)
        );
        if (result == null) {
            return Result.fail("抢票失败，请稍后重试");
        }
        int r = result.intValue();
        switch (r) {
            case 0:
                // 订单id是64位Long，直接返回数字会让前端丢失精度，这里转成字符串
                return Result.ok(String.valueOf(orderId));
            case 1:
                return Result.fail("票已售罄");
            case 2:
                return Result.fail("您已购买该票档，请勿重复下单");
            case 3:
                return Result.fail("抢票尚未开始");
            case 4:
                return Result.fail("抢票已结束");
            default:
                return Result.fail("该票档暂不可售");
        }
    }

    @Override
    public Result queryOrder(Long orderId) {
        TicketOrder order = getById(orderId);
        if (order == null) {
            return Result.fail("订单不存在或正在创建中，请稍后重试");
        }
        if (!order.getUserId().equals(UserHolder.getUser().getId())) {
            return Result.fail("无权查看该订单");
        }
        return Result.ok(enrich(Collections.singletonList(order)).get(0));
    }

    @Override
    public Result queryMyOrders() {
        Long userId = UserHolder.getUser().getId();
        List<TicketOrder> orders = query()
                .eq("user_id", userId)
                .orderByDesc("create_time")
                .list();
        return Result.ok(enrich(orders));
    }

    @Override
    public Result payOrder(Long orderId) {
        TicketOrder order = getById(orderId);
        if (order == null) {
            return Result.fail("订单不存在");
        }
        if (!order.getUserId().equals(UserHolder.getUser().getId())) {
            return Result.fail("无权操作该订单");
        }
        if (order.getStatus() != 1) {
            return Result.fail("订单状态不允许支付");
        }
        boolean updated = lambdaUpdate()
                .eq(TicketOrder::getId, orderId)
                .eq(TicketOrder::getStatus, 1)
                .set(TicketOrder::getStatus, 2)
                .set(TicketOrder::getPayTime, LocalDateTime.now())
                .update();
        if (!updated) {
            return Result.fail("支付失败，请重试");
        }
        return Result.ok();
    }

    @Override
    public Result cancelOrder(Long orderId) {
        Long userId = UserHolder.getUser().getId();
        TicketOrder order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return Result.fail("订单不存在");
        }
        if (order.getStatus() != 1) {
            return Result.fail("只有待支付订单可以取消");
        }
        // 条件更新，保证并发下只有一次取消成功
        boolean updated = lambdaUpdate()
                .eq(TicketOrder::getId, orderId)
                .eq(TicketOrder::getUserId, userId)
                .eq(TicketOrder::getStatus, 1)
                .set(TicketOrder::getStatus, 4)
                .update();
        if (!updated) {
            return Result.fail("订单状态已变更，请刷新后重试");
        }
        // 回滚数据库库存
        ticketService.update()
                .setSql("stock = stock + 1")
                .eq("id", order.getTicketId())
                .update();
        // 回滚 Redis 库存并移除一人一档标记
        try {
            stringRedisTemplate.execute(
                    CANCEL_SCRIPT,
                    Arrays.asList(
                            SECKILL_ORDER_KEY + order.getTicketId(),
                            SECKILL_STOCK_KEY + order.getTicketId()
                    ),
                    userId.toString()
            );
        } catch (Exception e) {
            log.error("取消订单 {} 回滚 Redis 库存失败", orderId, e);
        }
        return Result.ok();
    }

    /**
     * 补全演出和票档信息
     */
    private List<TicketOrderVO> enrich(List<TicketOrder> orders) {        if (orders == null || orders.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> ticketIds = orders.stream()
                .map(TicketOrder::getTicketId)
                .collect(Collectors.toSet());
        Map<Long, Ticket> ticketMap = ticketService.listByIds(ticketIds).stream()
                .collect(Collectors.toMap(Ticket::getId, ticket -> ticket));
        Set<Long> showIds = ticketMap.values().stream()
                .map(Ticket::getShowId)
                .collect(Collectors.toSet());
        Map<Long, Show> showMap = showService.listByIds(showIds).stream()
                .collect(Collectors.toMap(Show::getId, show -> show));
        return orders.stream().map(order -> {
            TicketOrderVO vo = BeanUtil.copyProperties(order, TicketOrderVO.class);
            Ticket ticket = ticketMap.get(order.getTicketId());
            if (ticket != null) {
                vo.setTicketName(ticket.getName());
                Show show = showMap.get(ticket.getShowId());
                if (show != null) {
                    vo.setShowTitle(show.getTitle());
                    vo.setVenue(show.getVenue());
                    vo.setShowTime(show.getShowTime());
                }
            }
            return vo;
        }).collect(Collectors.toList());
    }
}
