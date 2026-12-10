package com.ticketseckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ticketseckill.dto.Result;
import com.ticketseckill.entity.Ticket;

/**
 * 票档服务
 */
public interface ITicketService extends IService<Ticket> {

    /**
     * 新增票档，并初始化Redis库存与抢票时间
     */
    Result addTicket(Ticket ticket);

    /**
     * 查询某场演出的所有可售票档（库存以Redis为准）
     */
    Result queryTicketsByShow(Long showId);

    /**
     * 查询票档详情（库存以Redis为准）
     */
    Result queryById(Long id);
}
