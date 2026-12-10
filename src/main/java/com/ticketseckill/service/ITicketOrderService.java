package com.ticketseckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ticketseckill.dto.Result;
import com.ticketseckill.entity.TicketOrder;

/**
 * 票务订单服务
 */
public interface ITicketOrderService extends IService<TicketOrder> {

    /**
     * 抢票：Lua脚本原子扣库存，异步创建订单
     */
    Result seckillTicket(Long ticketId);

    /**
     * 查询订单详情（仅本人可见）
     */
    Result queryOrder(Long orderId);

    /**
     * 查询我的票务订单
     */
    Result queryMyOrders();

    /**
     * 模拟支付订单
     */
    Result payOrder(Long orderId);

    /**
     * 取消待支付订单，并回滚库存
     */
    Result cancelOrder(Long orderId);
}
