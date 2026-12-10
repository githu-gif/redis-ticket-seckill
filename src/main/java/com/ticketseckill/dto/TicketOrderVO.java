package com.ticketseckill.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 票务订单展示对象，包含演出与票档信息
 */
@Data
public class TicketOrderVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long ticketId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long showId;

    private Integer quantity;

    private Long amount;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime payTime;

    /**
     * 演出名称
     */
    private String showTitle;

    /**
     * 场馆名称
     */
    private String venue;

    /**
     * 演出时间
     */
    private LocalDateTime showTime;

    /**
     * 票档名称
     */
    private String ticketName;
}
