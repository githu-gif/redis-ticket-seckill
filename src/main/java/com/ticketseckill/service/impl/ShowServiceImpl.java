package com.ticketseckill.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ticketseckill.dto.Result;
import com.ticketseckill.entity.Show;
import com.ticketseckill.mapper.ShowMapper;
import com.ticketseckill.service.IShowService;
import com.ticketseckill.utils.CacheClient;
import com.ticketseckill.utils.SystemConstants;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.ticketseckill.utils.RedisConstants.CACHE_SHOW_KEY;
import static com.ticketseckill.utils.RedisConstants.CACHE_SHOW_TTL;

/**
 * 演出场次服务实现
 */
@Service
public class ShowServiceImpl extends ServiceImpl<ShowMapper, Show> implements IShowService {

    @Resource
    private CacheClient cacheClient;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result queryShows(String category, String keyword, Integer current) {
        Page<Show> page = query()
                .eq("status", 1)
                .eq(StrUtil.isNotBlank(category), "category", category)
                .and(StrUtil.isNotBlank(keyword), wrapper -> wrapper
                        .like("title", keyword)
                        .or()
                        .like("venue", keyword))
                .orderByAsc("show_time")
                .page(new Page<>(current, SystemConstants.SHOW_PAGE_SIZE));
        return Result.ok(page.getRecords(), page.getTotal());
    }

    @Override
    public Result queryCategories() {
        QueryWrapper<Show> wrapper = new QueryWrapper<>();
        wrapper.select("category")
                .eq("status", 1)
                .isNotNull("category")
                .groupBy("category")
                .orderByAsc("category");
        List<String> categories = list(wrapper).stream()
                .map(Show::getCategory)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toList());
        return Result.ok(categories);
    }

    @Override
    public Result queryById(Long id) {
        // 缓存穿透 + 空值缓存
        Show show = cacheClient.queryWithPassThrough(
                CACHE_SHOW_KEY, id, Show.class, this::getById, CACHE_SHOW_TTL, TimeUnit.MINUTES);
        if (show == null) {
            return Result.fail("演出不存在！");
        }
        return Result.ok(show);
    }

    @Override
    public Result saveShow(Show show) {
        if (StrUtil.isBlank(show.getTitle()) || show.getShowTime() == null) {
            return Result.fail("演出名称和演出时间不能为空");
        }
        if (show.getStatus() == null) {
            show.setStatus(1);
        }
        save(show);
        return Result.ok(show.getId());
    }

    @Override
    public Result updateShow(Show show) {
        if (show.getId() == null) {
            return Result.fail("演出id不能为空");
        }
        updateById(show);
        // 删除缓存
        stringRedisTemplate.delete(CACHE_SHOW_KEY + show.getId());
        return Result.ok();
    }
}
