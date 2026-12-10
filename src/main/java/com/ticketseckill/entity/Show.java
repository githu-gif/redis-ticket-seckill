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
 * 演出场次
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tb_show")
public class Show implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 演出名称
     */
    private String title;

    /**
     * 演出类型，例如：演唱会、话剧、音乐剧、体育赛事
     */
    private String category;

    /**
     * 场馆名称
     */
    private String venue;

    /**
     * 场馆地址
     */
    private String address;

    /**
     * 演出海报，多个图片以','隔开
     */
    private String images;

    /**
     * 演出介绍
     */
    private String description;

    /**
     * 演出时间
     */
    private LocalDateTime showTime;

    /**
     * 演出时长，单位：分钟
     */
    private Integer duration;

    /**
     * 状态：1-上架 0-下架
     */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
