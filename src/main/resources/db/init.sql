/*
 演出抢票系统初始化脚本
 含用户、演出、票档、订单四张核心表及示例数据
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for tb_user
-- ----------------------------
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '手机号码',
  `password` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '密码，加密存储',
  `nick_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '昵称，默认是用户id',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '人物头像',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uniqe_key_phone`(`phone`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of tb_user
-- ----------------------------
INSERT INTO `tb_user` VALUES (1, '13686869696', '', '小鱼同学', '/imgs/shows/eason.svg', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO `tb_user` VALUES (2, '13838411438', '', '可可今天不吃肉', '/imgs/shows/leiyu.svg', '2026-12-01 10:00:00', '2026-12-01 10:00:00');

-- ----------------------------
-- Table structure for tb_show
-- ----------------------------
DROP TABLE IF EXISTS `tb_show`;
CREATE TABLE `tb_show`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '演出名称',
  `category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '演出类型：演唱会/话剧/音乐剧/体育赛事',
  `venue` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '场馆名称',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '场馆地址',
  `images` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '演出海报，多个图片以逗号隔开',
  `description` varchar(2048) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '演出介绍',
  `show_time` datetime NULL DEFAULT NULL COMMENT '演出时间',
  `duration` int(8) UNSIGNED NULL DEFAULT NULL COMMENT '演出时长，单位：分钟',
  `status` tinyint(1) UNSIGNED NOT NULL DEFAULT 1 COMMENT '1-上架 0-下架',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of tb_show
-- ----------------------------
INSERT INTO `tb_show` VALUES (1, '陈奕迅 FEAR AND DREAMS 巡回演唱会·杭州站', '演唱会', '杭州奥体中心体育场', '杭州市萧山区博奥路2657号', '/imgs/shows/eason.svg', '华语乐坛天王陈奕迅巡演杭州站，现场演绎经典曲目与新专辑作品。', '2027-03-14 19:30:00', 150, 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO `tb_show` VALUES (2, '话剧《雷雨》杭州站', '话剧', '杭州大剧院·歌剧院', '杭州市上城区钱江新城新业路39号', '/imgs/shows/leiyu.svg', '曹禺经典话剧《雷雨》，以周、鲁两家八个人物的纠葛展现时代悲剧。', '2027-02-20 19:30:00', 120, 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO `tb_show` VALUES (3, '音乐剧《剧院魅影》中文版', '音乐剧', '杭州临平大剧院', '杭州市临平区南苑街道望梅路1588号', '/imgs/shows/phantom.svg', '韦伯经典音乐剧《剧院魅影》中文版，重现巴黎歌剧院的浪漫与悬疑。', '2027-05-01 19:30:00', 160, 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO `tb_show` VALUES (4, '周杰伦「嘉年华」世界巡回演唱会·杭州站', '演唱会', '杭州奥体中心体育场', '杭州市萧山区博奥路2657号', '/imgs/shows/jay.svg', '周杰伦嘉年华世界巡回演唱会杭州站，经典金曲与全新舞台设计一次看够。', '2027-04-18 19:30:00', 150, 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO `tb_show` VALUES (5, '脱口秀《今晚不加班》杭州专场', '脱口秀', '杭州运河大剧院', '杭州市拱墅区小河路480号', '/imgs/shows/standup.svg', '打工人解压专场，用九十分钟的笑声治愈一周的疲惫。', '2027-01-16 20:00:00', 90, 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO `tb_show` VALUES (6, '亲子剧《小王子》', '儿童剧', '杭州蜂巢剧场', '杭州市西湖区黄龙路1号', '/imgs/shows/prince.svg', '改编自圣埃克苏佩里经典童话，适合全家一起观看的温暖舞台剧。', '2027-06-01 15:00:00', 75, 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO `tb_show` VALUES (7, '音乐剧《猫》原版引进', '音乐剧', '杭州大剧院·歌剧院', '杭州市上城区钱江新城新业路39号', '/imgs/shows/cats.svg', '安德鲁·劳埃德·韦伯传世音乐剧《猫》原版引进，经典唱段现场呈现。', '2027-07-10 19:30:00', 150, 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00');

-- ----------------------------
-- Table structure for tb_ticket
-- ----------------------------
DROP TABLE IF EXISTS `tb_ticket`;
CREATE TABLE `tb_ticket`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `show_id` bigint(20) UNSIGNED NOT NULL COMMENT '所属演出场次id',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '票档名称',
  `price` bigint(20) NOT NULL COMMENT '票价，单位：分',
  `stock` int(11) NOT NULL COMMENT '库存',
  `begin_time` datetime NOT NULL COMMENT '抢票开始时间',
  `end_time` datetime NOT NULL COMMENT '抢票结束时间',
  `status` tinyint(1) UNSIGNED NOT NULL DEFAULT 1 COMMENT '1-可售 0-停售',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_show_id`(`show_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of tb_ticket
-- ----------------------------
INSERT INTO `tb_ticket` (`id`, `show_id`, `name`, `price`, `stock`, `begin_time`, `end_time`, `status`) VALUES
(1, 1, '内场VIP', 128000, 100, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(2, 1, '看台A区', 68000, 500, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(3, 1, '看台B区', 38000, 1000, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(4, 2, '一楼池座', 28000, 300, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(5, 2, '二楼楼座', 18000, 600, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(6, 3, 'VIP乐池', 88000, 80, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(7, 3, '一楼正厅', 58000, 400, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(8, 3, '二楼包厢', 38000, 200, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(9, 4, '内场VIP', 168000, 60, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(10, 4, '看台A区', 88000, 300, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(11, 4, '看台B区', 48000, 600, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(12, 5, '前排互动座', 38000, 80, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(13, 5, '普通座', 18000, 200, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(14, 6, '亲子套票（2大1小）', 52000, 120, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(15, 6, '单人票', 19900, 200, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(16, 7, '乐池VIP', 108000, 50, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(17, 7, '一楼正厅', 68000, 250, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1);

-- ----------------------------
-- Table structure for tb_ticket_order
-- ----------------------------
DROP TABLE IF EXISTS `tb_ticket_order`;
CREATE TABLE `tb_ticket_order`  (
  `id` bigint(20) NOT NULL COMMENT '主键，由RedisIdWorker生成',
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT '下单用户id',
  `ticket_id` bigint(20) UNSIGNED NOT NULL COMMENT '票档id',
  `show_id` bigint(20) UNSIGNED NOT NULL COMMENT '演出场次id',
  `quantity` int(8) UNSIGNED NOT NULL DEFAULT 1 COMMENT '购买数量',
  `amount` bigint(20) NOT NULL COMMENT '订单金额，单位：分',
  `status` tinyint(1) UNSIGNED NOT NULL DEFAULT 1 COMMENT '1-未支付 2-已支付 3-已使用 4-已取消 5-退款中 6-已退款',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `pay_time` timestamp NULL DEFAULT NULL COMMENT '支付时间',
  `use_time` timestamp NULL DEFAULT NULL COMMENT '使用时间',
  `refund_time` timestamp NULL DEFAULT NULL COMMENT '退款时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_ticket_id`(`ticket_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Compact;

SET FOREIGN_KEY_CHECKS = 1;
