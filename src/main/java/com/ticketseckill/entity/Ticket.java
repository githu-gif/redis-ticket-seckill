package com.ticketseckill.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 票档（一场演出下的一个票价档位）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tb_ticket")
public class Ticket implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 所属演出场次id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long showId;

    /**
     * 票档名称，例如：内场VIP、看台A、看台B
     */
    private String name;

    /**
     * 票价，单位：分
     */
    private Long price;

    /**
     * 库存
     */
    private Integer stock;

    /**
     * 抢票开始时间
     */
    private LocalDateTime beginTime;

    /**
     * 抢票结束时间
     */
    private LocalDateTime endTime;

    /**
     * 状态：1-可售 0-停售
     */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
