# Redis Ticket Seckill — 演出抢票系统

基于 [黑马点评（hm-dianping）](https://gitee.com/huyi612/hm-dianping) 项目改造而来的**演出票务抢票系统**，
在保留原项目「短信登录 / 商铺缓存 / 附近商铺 / 达人探店 / 好友关注 / 签到 / UV 统计」等经典 Redis 实战场景的基础上，
将优惠券秒杀模块重构为一套完整的**演出（Show）— 票档（Ticket）— 订单（TicketOrder）抢票流程**。

## 核心亮点

### 抢票秒杀链路

```
用户请求 ──> Lua 脚本原子判断 ──> Redis Stream ──> 异步消费线程 ──> MySQL 落库
            │ 库存充足？           │ xAdd 订单消息     │ Redisson 锁防一人重复下单
            │ 一人一档？           └─ 秒杀接口毫秒返回  │ DB 库存条件扣减兜底
            │ 抢票时间窗口？                            └─ 生成订单
            └─ 扣减库存 + 记录购买用户（一次网络往返完成）
```

- **Lua 原子秒杀**（`seckill.lua`）：时间校验、库存判断、一人一档、扣减库存、投递 Stream 消息全部在一个脚本内原子完成，返回码区分「售罄 / 重复购买 / 未开始 / 已结束 / 未初始化」等 6 种情况。
- **Redis Stream 异步下单**：秒杀接口只做资格判断与消息投递，订单创建由后台单线程消费组完成，处理失败自动重读 Pending List，保证消息不丢。
- **Redisson 分布式锁**：消费订单时按用户加锁，防止并发重复下单；一人一档在 DB 层再兜底校验一次。
- **订单取消与回滚**（`cancel.lua`）：取消订单时 Lua 脚本原子回滚 Redis 库存并移除一人一档标记，数据库库存同步回滚。
- **订单状态机**：待支付(1) → 已支付(2) / 已取消(4)，支付与取消均使用条件更新防止并发篡改。

### 其他 Redis 实战场景（继承自黑马点评）

| 场景 | 技术方案 |
| --- | --- |
| 短信验证码登录 | Redis String 存储验证码 + Hash 存储用户，拦截器刷新 Token 有效期 |
| 商铺缓存 | 空值缓存防穿透、互斥锁防击穿、逻辑过期防雪崩 |
| 缓存重建 | `CacheClient` 工具类封装（穿透 / 击穿通用解决方案） |
| 附近商铺 | Redis GEO 按距离检索 |
| 点赞排行榜 | Redis Set / ZSet 实现点赞与 TopN |
| 好友关注 | 共同关注（Set 交集）+ Feed 流（Redis Stream 滚动分页） |
| 签到与 UV | BitMap 签到统计 + HyperLogLog UV 统计 |
| 全局唯一 ID | `RedisIdWorker`（时间戳 + Redis 自增） |

## 技术栈

- Java 8 / Spring Boot 2.3.12
- MyBatis-Plus 3.4.3 + MySQL 8
- Redis（Lettuce 6.1.6）+ Redisson 3.13.6
- Hutool 5.7.17 / Lombok

## 快速开始

### 1. 环境准备

- JDK 1.8、Maven 3.6+
- MySQL 8（默认 `127.0.0.1:3306`）
- Redis（默认 `127.0.0.1:6379`）

### 2. 初始化数据库

执行 [`src/main/resources/db/hmdp.sql`](src/main/resources/db/hmdp.sql)，其中包含用户、商铺、博客、
演出（tb_show）、票档（tb_ticket）、订单（tb_ticket_order）等表的建表语句与初始数据。

### 3. 修改配置（可选）

数据库与 Redis 连接参数支持通过环境变量覆盖，不设置时使用默认本地开发值：

```bash
export DB_URL=jdbc:mysql://127.0.0.1:3306/hmdp?useSSL=false&serverTimezone=Asia/Shanghai
export DB_USERNAME=root
export DB_PASSWORD=123456
export REDIS_HOST=127.0.0.1
export REDIS_PORT=6379
```

### 4. 启动

```bash
mvn spring-boot:run
# 或
mvn clean package -DskipTests
java -jar target/hm-dianping-0.0.1-SNAPSHOT.jar
```

服务默认运行在 `http://localhost:8081`。

## 抢票相关接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/show/list` | 演出列表（分页） |
| GET | `/show/categories` | 演出分类 |
| GET | `/show/{id}` | 演出详情 |
| GET | `/show/{id}/tickets` | 某演出的票档列表（实时 Redis 库存） |
| GET | `/ticket/{id}` | 票档详情 |
| POST | `/ticket` | 新增票档（同步初始化 Redis 库存与时间窗口） |
| POST | `/ticket-order/seckill/{ticketId}` | **抢票**（Lua 原子判断 + 异步下单） |
| GET | `/ticket-order/{orderId}` | 查询订单（秒杀成功后轮询获取创建结果） |
| GET | `/ticket-order/my` | 我的订单列表 |
| POST | `/ticket-order/pay/{orderId}` | 支付订单 |
| POST | `/ticket-order/cancel/{orderId}` | 取消订单（回滚库存） |

登录、探店、关注、签到等其他接口沿用黑马点评原设计，略。

## 项目结构

```
src/main/java/com/hmdp
├── config          # Redisson、CORS、MVC 拦截器、票档库存初始化等配置
├── controller      # 用户 / 商铺 / 博客 / 关注 / 演出 / 票档 / 订单
├── service         # 业务接口与实现（含秒杀、异步订单消费）
├── mapper          # MyBatis-Plus Mapper
├── entity / dto    # 实体与传输对象
└── utils           # CacheClient、RedisIdWorker、分布式锁、拦截器等工具

src/main/resources
├── seckill.lua     # 秒杀原子脚本
├── cancel.lua      # 取消订单回滚脚本
├── unlock.lua      # 分布式锁释放脚本
└── db/hmdp.sql     # 建表与初始数据
```

## 声明

本项目仅用于 Redis 高并发场景的学习与实践，未接入真实支付与短信服务。
