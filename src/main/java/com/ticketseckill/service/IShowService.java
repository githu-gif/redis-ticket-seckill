package com.ticketseckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ticketseckill.dto.Result;
import com.ticketseckill.entity.Show;

/**
 * 演出场次服务
 */
public interface IShowService extends IService<Show> {

    /**
     * 分页查询上架中的演出
     */
    Result queryShows(String category, String keyword, Integer current);

    /**
     * 查询演出分类列表
     */
    Result queryCategories();

    /**
     * 根据id查询演出详情（带缓存）
     */
    Result queryById(Long id);

    /**
     * 新增演出
     */
    Result saveShow(Show show);

    /**
     * 更新演出
     */
    Result updateShow(Show show);
}
