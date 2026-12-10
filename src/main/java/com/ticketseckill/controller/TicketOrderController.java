package com.ticketseckill.controller;

import com.ticketseckill.dto.Result;
import com.ticketseckill.service.ITicketOrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 票务订单控制器
 */
@RestController
@RequestMapping("/ticket-order")
public class TicketOrderController {

    @Resource
    private ITicketOrderService ticketOrderService;

    /**
     * 抢票
     */
    @PostMapping("/seckill/{ticketId}")
    public Result seckillTicket(@PathVariable("ticketId") Long ticketId) {
        return ticketOrderService.seckillTicket(ticketId);
    }

    /**
     * 查询订单详情（异步创建，可轮询）
     */
    @GetMapping("/{orderId}")
    public Result queryOrder(@PathVariable("orderId") Long orderId) {
        return ticketOrderService.queryOrder(orderId);
    }

    /**
     * 查询我的订单
     */
    @GetMapping("/my")
    public Result queryMyOrders() {
        return ticketOrderService.queryMyOrders();
    }

    /**
     * 模拟支付
     */
    @PostMapping("/pay/{orderId}")
    public Result payOrder(@PathVariable("orderId") Long orderId) {
        return ticketOrderService.payOrder(orderId);
    }

    /**
     * 取消待支付订单
     */
    @PostMapping("/cancel/{orderId}")
    public Result cancelOrder(@PathVariable("orderId") Long orderId) {
        return ticketOrderService.cancelOrder(orderId);
    }
}
