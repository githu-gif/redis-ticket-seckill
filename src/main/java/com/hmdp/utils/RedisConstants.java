package com.hmdp.utils;

public class RedisConstants {
    public static final String LOGIN_CODE_KEY = "login:code:";
    public static final Long LOGIN_CODE_TTL = 2L;
    public static final String LOGIN_USER_KEY = "login:token:";
    public static final Long LOGIN_USER_TTL = 36000L;

    public static final Long CACHE_NULL_TTL = 2L;

    public static final Long CACHE_SHOP_TTL = 30L;
    public static final String CACHE_SHOP_KEY = "cache:shop:";

    public static final Long CACHE_SHOW_TTL = 30L;
    public static final String CACHE_SHOW_KEY = "cache:show:";

    public static final String LOCK_SHOP_KEY = "lock:shop:";
    public static final Long LOCK_SHOP_TTL = 10L;

    public static final String SHOP_GEO_KEY = "shop:geo:";

    public static final String BLOG_LIKED_KEY = "blog:liked:";
    public static final String FEED_KEY = "feed:";
    public static final String USER_SIGN_KEY = "sign:";

    /** 票档库存，值为剩余票数 */
    public static final String SECKILL_STOCK_KEY = "seckill:stock:";
    /** 已抢到票的用户集合，用于一人一档 */
    public static final String SECKILL_ORDER_KEY = "seckill:order:";
    /** 抢票开始时间，值为秒级时间戳 */
    public static final String SECKILL_BEGIN_KEY = "seckill:begin:";
    /** 抢票结束时间，值为秒级时间戳 */
    public static final String SECKILL_END_KEY = "seckill:end:";

    /** 异步订单消息队列 */
    public static final String ORDER_STREAM_KEY = "stream.ticket.orders";
    public static final String ORDER_GROUP_NAME = "ticket-g1";
    public static final String ORDER_CONSUMER_NAME = "ticket-c1";
    /** 用户下单锁，避免同一用户并发重复下单 */
    public static final String LOCK_ORDER_KEY = "lock:order:";
}
