package com.ticketseckill.controller;

import com.ticketseckill.dto.Result;
import com.ticketseckill.entity.Show;
import com.ticketseckill.service.IShowService;
import com.ticketseckill.service.ITicketService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 演出场次控制器
 */
@RestController
@RequestMapping("/show")
public class ShowController {

    @Resource
    private IShowService showService;

    @Resource
    private ITicketService ticketService;

    /**
     * 分页查询演出列表
     */
    @GetMapping("/list")
    public Result queryShows(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "current", defaultValue = "1") Integer current) {
        return showService.queryShows(category, keyword, current);
    }

    /**
     * 查询演出分类列表
     */
    @GetMapping("/categories")
    public Result queryCategories() {
        return showService.queryCategories();
    }

    /**
     * 查询演出详情
     */
    @GetMapping("/{id}")
    public Result queryShowById(@PathVariable("id") Long id) {
        return showService.queryById(id);
    }

    /**
     * 查询演出下的票档
     */
    @GetMapping("/{id}/tickets")
    public Result queryTickets(@PathVariable("id") Long showId) {
        return ticketService.queryTicketsByShow(showId);
    }

    /**
     * 新增演出
     */
    @PostMapping
    public Result saveShow(@RequestBody Show show) {
        return showService.saveShow(show);
    }

    /**
     * 更新演出
     */
    @PutMapping
    public Result updateShow(@RequestBody Show show) {
        return showService.updateShow(show);
    }
}
