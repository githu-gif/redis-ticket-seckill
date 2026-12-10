package com.ticketseckill.controller;

import com.ticketseckill.dto.Result;
import com.ticketseckill.entity.Ticket;
import com.ticketseckill.service.ITicketService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 票档控制器
 */
@RestController
@RequestMapping("/ticket")
public class TicketController {

    @Resource
    private ITicketService ticketService;

    /**
     * 查询某场演出的票档列表
     */
    @GetMapping("/list/{showId}")
    public Result queryTicketsByShow(@PathVariable("showId") Long showId) {
        return ticketService.queryTicketsByShow(showId);
    }

    /**
     * 查询票档详情
     */
    @GetMapping("/{id}")
    public Result queryTicketById(@PathVariable("id") Long id) {
        return ticketService.queryById(id);
    }

    /**
     * 新增票档（会同步初始化Redis库存）
     */
    @PostMapping
    public Result addTicket(@RequestBody Ticket ticket) {
        return ticketService.addTicket(ticket);
    }
}
