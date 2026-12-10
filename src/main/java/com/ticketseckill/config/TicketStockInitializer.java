package com.ticketseckill.config;

import com.ticketseckill.entity.Ticket;
import com.ticketseckill.service.ITicketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static com.ticketseckill.utils.RedisConstants.SECKILL_BEGIN_KEY;
import static com.ticketseckill.utils.RedisConstants.SECKILL_END_KEY;
import static com.ticketseckill.utils.RedisConstants.SECKILL_STOCK_KEY;

/**
 * 启动时把数据库中可售票档的库存/抢票时间预热到 Redis。
 * 使用 setIfAbsent，避免覆盖 Redis 中已经扣减过的实时库存。
 */
@Slf4j
@Component
public class TicketStockInitializer implements ApplicationRunner {

    @Resource
    private ITicketService ticketService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void run(ApplicationArguments args) {
        try {
            List<Ticket> tickets = ticketService.query().eq("status", 1).list();
            for (Ticket ticket : tickets) {
                String id = ticket.getId().toString();
                stringRedisTemplate.opsForValue()
                        .setIfAbsent(SECKILL_STOCK_KEY + id, String.valueOf(ticket.getStock()));
                if (ticket.getBeginTime() != null) {
                    stringRedisTemplate.opsForValue()
                            .setIfAbsent(SECKILL_BEGIN_KEY + id, String.valueOf(toEpochSecond(ticket.getBeginTime())));
                }
                if (ticket.getEndTime() != null) {
                    stringRedisTemplate.opsForValue()
                            .setIfAbsent(SECKILL_END_KEY + id, String.valueOf(toEpochSecond(ticket.getEndTime())));
                }
            }
            log.info("票档库存预热完成，共 {} 个票档", tickets.size());
        } catch (Exception e) {
            log.warn("票档库存预热失败，请检查 MySQL / Redis 是否已启动：{}", e.getMessage());
        }
    }

    private long toEpochSecond(LocalDateTime time) {
        return time.atZone(ZoneId.systemDefault()).toEpochSecond();
    }
}
