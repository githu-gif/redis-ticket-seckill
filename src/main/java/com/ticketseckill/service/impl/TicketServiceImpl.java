package com.ticketseckill.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ticketseckill.dto.Result;
import com.ticketseckill.entity.Ticket;
import com.ticketseckill.mapper.TicketMapper;
import com.ticketseckill.service.IShowService;
import com.ticketseckill.service.ITicketService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.ZoneId;
import java.util.List;

import static com.ticketseckill.utils.RedisConstants.SECKILL_BEGIN_KEY;
import static com.ticketseckill.utils.RedisConstants.SECKILL_END_KEY;
import static com.ticketseckill.utils.RedisConstants.SECKILL_STOCK_KEY;

/**
 * 票档服务实现
 */
@Service
public class TicketServiceImpl extends ServiceImpl<TicketMapper, Ticket> implements ITicketService {

    @Resource
    private IShowService showService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result addTicket(Ticket ticket) {
        if (ticket.getShowId() == null) {
            return Result.fail("请选择所属演出");
        }
        if (StrUtil.isBlank(ticket.getName())) {
            return Result.fail("票档名称不能为空");
        }
        if (ticket.getPrice() == null || ticket.getPrice() < 0) {
            return Result.fail("票价不合法");
        }
        if (ticket.getStock() == null || ticket.getStock() < 0) {
            return Result.fail("库存不合法");
        }
        if (ticket.getBeginTime() == null || ticket.getEndTime() == null
                || !ticket.getBeginTime().isBefore(ticket.getEndTime())) {
            return Result.fail("抢票开始/结束时间不合法");
        }
        if (showService.getById(ticket.getShowId()) == null) {
            return Result.fail("演出不存在");
        }
        if (ticket.getStatus() == null) {
            ticket.setStatus(1);
        }
        save(ticket);
        // 初始化Redis库存和抢票时间
        initRedisStock(ticket);
        return Result.ok(ticket.getId());
    }

    @Override
    public Result queryTicketsByShow(Long showId) {
        List<Ticket> tickets = query()
                .eq("show_id", showId)
                .eq("status", 1)
                .orderByAsc("price")
                .list();
        for (Ticket ticket : tickets) {
            ticket.setStock(getRedisStock(ticket));
        }
        return Result.ok(tickets);
    }

    @Override
    public Result queryById(Long id) {
        Ticket ticket = getById(id);
        if (ticket == null) {
            return Result.fail("票档不存在！");
        }
        ticket.setStock(getRedisStock(ticket));
        return Result.ok(ticket);
    }

    /**
     * 优先读取Redis库存，缺失时用数据库库存补建
     */
    private Integer getRedisStock(Ticket ticket) {
        String key = SECKILL_STOCK_KEY + ticket.getId();
        String stock = stringRedisTemplate.opsForValue().get(key);
        if (stock != null) {
            return Integer.valueOf(stock);
        }
        initRedisStock(ticket);
        return ticket.getStock();
    }

    private void initRedisStock(Ticket ticket) {
        stringRedisTemplate.opsForValue()
                .set(SECKILL_STOCK_KEY + ticket.getId(), String.valueOf(ticket.getStock()));
        stringRedisTemplate.opsForValue().set(
                SECKILL_BEGIN_KEY + ticket.getId(),
                String.valueOf(toEpochSecond(ticket.getBeginTime())));
        stringRedisTemplate.opsForValue().set(
                SECKILL_END_KEY + ticket.getId(),
                String.valueOf(toEpochSecond(ticket.getEndTime())));
    }

    private long toEpochSecond(java.time.LocalDateTime time) {
        return time.atZone(ZoneId.systemDefault()).toEpochSecond();
    }
}
