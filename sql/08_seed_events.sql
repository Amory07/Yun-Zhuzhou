-- 08_seed_events.sql
-- 株洲特色文体活动：厂BA（篮球）与湘超（足球）
-- 资料来源：株洲市人民政府、株洲市文化旅游广电体育局、株洲日报、湖南省体育局/湖南体育网、百度百科
-- 图片来源：政府官网新闻配图，已做无水印处理，清单见 docs/图片来源清单.md

-- ----------------------------
-- 活动票种
-- ----------------------------
DROP TABLE IF EXISTS `zz_event_ticket`;
CREATE TABLE `zz_event_ticket` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `event_id` bigint NOT NULL COMMENT '活动ID',
  `ticket_name` varchar(80) NOT NULL COMMENT '票种名称',
  `price` decimal(10,2) NOT NULL COMMENT '售价',
  `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价',
  `capacity` int NOT NULL DEFAULT 0 COMMENT '可售名额',
  `sold_count` int NOT NULL DEFAULT 0 COMMENT '已售',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0停售 1在售',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_event_ticket_event` (`event_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='活动票种';

-- ----------------------------
-- 活动订单（与景区订单分离，避免污染预约统计）
-- ----------------------------
DROP TABLE IF EXISTS `zz_event_order`;
CREATE TABLE `zz_event_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no` varchar(32) NOT NULL COMMENT '订单号',
  `event_id` bigint NOT NULL COMMENT '活动ID',
  `ticket_id` bigint NOT NULL COMMENT '票种ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `ticket_name` varchar(80) DEFAULT NULL COMMENT '票种快照',
  `visitor_name` varchar(80) DEFAULT NULL COMMENT '取票人',
  `visitor_id_card` varchar(255) DEFAULT NULL COMMENT '证件号密文',
  `visitor_phone` varchar(255) DEFAULT NULL COMMENT '手机号密文',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '票数',
  `unit_price` decimal(10,2) NOT NULL COMMENT '单价',
  `total_amount` decimal(10,2) NOT NULL COMMENT '总额',
  `pay_amount` decimal(10,2) NOT NULL COMMENT '实付',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待支付 1待使用 2已核销 3已完成 4已取消',
  `qr_code` varchar(32) DEFAULT NULL COMMENT '核销码',
  `expire_time` datetime DEFAULT NULL COMMENT '支付超时时间',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_event_order_no` (`order_no`),
  KEY `idx_event_order_user` (`user_id`,`event_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='活动订单';

-- ----------------------------
-- 活动基础数据（intro 使用 JSON，与主题路线保持同一约定）
-- ----------------------------
INSERT INTO `zz_event` (`id`,`event_name`,`spot_id`,`start_time`,`end_time`,`place`,`cover_url`,`intro`,`status`) VALUES
(4, '2026株洲"厂BA"篮球锦标赛', NULL, '2026-07-03 19:30:00', '2026-08-16 21:00:00', '株洲市体育中心', '/uploads/events/cba-cover.jpg',
'{"summary":"源于株洲深厚厂矿文化的全国知名群众体育IP，2026年迎来4.0版本。7月3日在株洲市体育中心揭幕，8月16日进行总决赛，共34场比赛，14支球队同台竞技。","detail":"赛事由国家体育总局群众体育司、中国企业联合会指导，湖南省体育局、株洲市人民政府主办，株洲市文化旅游广电体育局、株洲市总工会、天元区人民政府等承办。14支队伍分为ABC三组，小组前两名及两个成绩最好的小组第三晋级八强，淘汰赛交叉对决、单场定胜负。中车株机、株硬集团、中车时代新材、千金药业、醴陵华鑫、株洲联通、汽车工程、城发集团、高科控股等老牌劲旅悉数回归，旭阳科技、渌口五中时代绝缘等本土新锐入局，广东奥普特、江苏力沛电力两支省外劲旅以及连续两届冠军湘钢集团同场竞技。赛场外全新升级神农山海市集厂牌美食区、全民狂欢区、啤酒畅享区、童趣乐园区，七周主题活动不断档，配套泼水节、电音派对、国风秀、魔术秀、星空音乐会，并推出厂矿文化文创、工业研学体验包与“看厂BA、逛工业园、游名胜地”精品线路。","organizer":"湖南省体育局、株洲市人民政府","highlights":["14支企业球队同台竞技","神农山海市集厂牌美食区","七周主题狂欢活动","厂矿文创与工业研学线路"],"images":["/uploads/events/cba-cover.jpg","/uploads/events/cba_20260703094023026xltg7s.jpg","/uploads/events/cba_202607030943175275slig8.jpg"],"source":"株洲市人民政府 2026-07-01；株洲市文旅广体局 2026-07-03；株洲日报 2026-06-30"}', 1),
(5, '2026湖南省足球联赛（湘超）株洲主场', NULL, '2026-07-25 19:38:00', '2026-10-31 22:00:00', '株洲市体育中心', '/uploads/events/xc-cover.jpg',
'{"summary":"湖南省规格最高、覆盖面最广的群众足球赛事，以“草根足球、全城参与”闻名三湘。株洲市体育中心被誉为“三湘第一主场”，2026赛季株洲队拥有6个主场、7个客场。","detail":"2026湘超于7月25日在长沙贺龙体育场揭幕，14支地市代表队参赛。常规赛主客场单循环13轮91场，前八名晋级淘汰赛；四分之一决赛与半决赛均采用主客场两回合制，总决赛单场决胜、平局直接点球。株洲队首轮客场2:0力克常德完成复仇，8月2日首个主场2:1战胜郴州拿下主场首胜。株洲主场以巨型TIFO、围巾墙、人浪和超大足球打造沉浸式观赛派对，车站与校区免费专线巴士、场馆周边美食街与文创集市联动。吉祥物“湘咚咚”头顶火焰造型，呼应湖南人“霸得蛮、不服输”的性格；本赛季常规赛单场设9.9元与19.9元两档票价，中学生球员报名新规同步落地。","organizer":"湖南省体育局","highlights":["三湘第一主场沉浸式观赛","株洲队6个主场赛事","巨型TIFO与围巾墙","体育+文旅融合消费场景"],"images":["/uploads/events/xc-cover.jpg","/uploads/events/xc_981097397dfb405fa243e5aed077d881.jpg","/uploads/events/xc_a8e8247d53b34bba8e44c31cebe30c85.jpg"],"source":"湖南省体育局/湖南体育网 2026-06-23；百度百科 2026年湖南省足球联赛"}', 1);

-- ----------------------------
-- 活动票种
-- ----------------------------
INSERT INTO `zz_event_ticket` (`id`,`event_id`,`ticket_name`,`price`,`original_price`,`capacity`,`sold_count`,`status`) VALUES
(1, 4, '厂BA 普通观赛票', 9.90, 19.90, 2000, 0, 1),
(2, 4, '厂BA 内场 VIP 票', 39.90, 59.90, 300, 0, 1),
(3, 5, '湘超 看台票', 9.90, 19.90, 5000, 0, 1),
(4, 5, '湘超 主场人气区票', 19.90, 29.90, 1000, 0, 1);
