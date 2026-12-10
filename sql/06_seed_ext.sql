-- 云-株洲 文旅平台初始化脚本，由 tools/gen_sql.py 生成
-- 字符集 utf8mb4 / 排序规则 utf8mb4_general_ci / MySQL 8.0+
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

INSERT INTO `zz_member_level` (`level`,`level_name`,`min_points`,`discount_rate`,`rights`) VALUES
(1,'普通会员',0,1.000,'基础预约与评价'),(2,'铜牌会员',500,0.980,'积分兑换优先权'),
(3,'银牌会员',2000,0.950,'专属客服与优惠券'),(4,'金牌会员',5000,0.920,'活动优先报名'),
(5,'钻石会员',10000,0.880,'专属行程顾问');
INSERT INTO `zz_faq` (`id`,`question`,`answer`,`category`,`keywords`,`hit_count`,`status`) VALUES
(1,'如何取消订单？','进入个人中心-我的订单，找到待支付或待使用订单，点击取消即可。待支付订单取消后库存自动回滚。','订单','取消 订单',126,1),
(2,'门票预约后可以改期吗？','已支付未核销订单可在入园前24小时申请退款，重新选择日期下单。','订单','改期 预约',89,1),
(3,'儿童票适用条件是什么？','身高1.2米以下儿童免票，1.2-1.5米可购儿童票，具体以景区公示为准。','票务','儿童票 身高',73,1),
(4,'核销码在哪里查看？','支付成功后在电子票页面查看16位核销码，入园时出示二维码或手工输入。','入园','核销码 二维码',210,1),
(5,'积分如何使用？','核销完成后按实付金额1元1分入账，100分抵1元，单笔最多抵扣订单金额30%，不可与优惠券同时使用。','积分','积分 抵扣',156,1);
INSERT INTO `zz_event` (`event_name`,`spot_id`,`start_time`,`end_time`,`place`,`intro`,`status`) VALUES
('炎帝陵祭祖大典',1,DATE_ADD(NOW(),INTERVAL 5 DAY),DATE_ADD(NOW(),INTERVAL 7 DAY),'炎帝陵景区','传统祭祖仪式与民俗展演',1),
('醴陵瓷博会',15,DATE_ADD(NOW(),INTERVAL 12 DAY),DATE_ADD(NOW(),INTERVAL 18 DAY),'中国陶瓷谷','陶瓷艺术展览与体验活动',1),
('神农谷避暑节',2,DATE_ADD(NOW(),INTERVAL 20 DAY),DATE_ADD(NOW(),INTERVAL 25 DAY),'神农谷景区','峡谷徒步与星空露营',1);
INSERT INTO `zz_notice` (`title`,`spot_id`,`content`,`top_flag`,`status`) VALUES
('关于炎帝陵景区暑期开放时间调整的通知',1,'自本月起景区开放时间调整为08:00-18:00，请游客合理安排行程。',1,1),
('全市景区分时预约温馨提示',NULL,'请游客提前7天内预约购票，入园时携带与订单一致的身份证件。',0,1);
INSERT INTO `zz_convenience` (`spot_id`,`facility_type`,`name`,`longitude`,`latitude`,`detail`) VALUES
(1,'厕所','游客中心卫生间',113.421100,26.501100,'免费开放'),
(1,'医疗点','景区医疗服务站',113.421300,26.500900,'提供基础医疗救助'),
(1,'停车','炎帝陵停车场',113.420800,26.501300,'小型车5元/小时'),
(4,'厕所','方特园区西侧卫生间',113.128100,27.893100,'免费开放'),
(4,'停车','方特欢乐世界停车场',113.127800,27.892900,'10元/次');
INSERT INTO `zz_complaint` (`user_id`,`complaint_type`,`content`,`status`) VALUES
(1,'建议','建议增加炎帝陵夜游讲解服务。',0);
INSERT INTO `zz_check_in` (`user_id`,`spot_id`,`checkin_date`,`content`) VALUES (1,1,CURDATE(),'寻根之旅打卡成功');
INSERT INTO `zz_search_history` (`user_id`,`keyword`,`search_count`) VALUES (NULL,'炎帝陵',35),(NULL,'醴陵陶瓷',21),(1,'神农谷',3);
INSERT INTO `zz_question` (`spot_id`,`user_id`,`question`,`answer`,`answer_user_id`,`status`) VALUES (1,1,'景区是否有讲解服务？','景区提供语音讲解与人工讲解两种服务。',3,1);
INSERT INTO `zz_invoice` (`user_id`,`order_id`,`invoice_title`,`tax_no`,`email`,`status`) VALUES (1,1,'株洲Example科技有限公司','91430200MA4ZZZZZZZ','finance@example.com',0);
INSERT INTO `zz_bundle` (`bundle_name`,`spot_ids`,`price`,`original_price`,`valid_days`,`status`) VALUES
('炎帝陵+神农谷联票','1,2',120.00,150.00,30,1),('工业文明体验套票','15,22,24',180.00,240.00,30,1);
