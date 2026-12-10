-- 云-株洲 文旅平台初始化脚本，由 tools/gen_sql.py 生成
-- 字符集 utf8mb4 / 排序规则 utf8mb4_general_ci / MySQL 8.0+
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
INSERT INTO `sys_role` (`id`,`role_code`,`role_name`,`remark`) VALUES
(1,'TOURIST','游客','只读景点与本人订单'),(2,'MERCHANT','景区商户','管理本商户资源与核销'),(3,'OPERATOR','运营人员','审核与看板'),(4,'ADMIN','超级管理员','全部权限');
INSERT INTO `sys_permission` (`id`,`permission_code`,`permission_name`,`module`,`path`) VALUES
(1,'auth:login','登录','auth','/api/v1/auth/login'),
(2,'spot:view','景点查看','spots','/api/v1/spots'),
(3,'spot:edit','景点编辑','spots','/api/v1/operation/spots'),
(4,'ticket:edit','票种编辑','spots','/api/v1/operation/ticket-types'),
(5,'slot:edit','时段库存编辑','spots','/api/v1/operation/time-slots'),
(6,'order:create','创建订单','orders','/api/v1/orders'),
(7,'order:cancel','取消订单','orders','/api/v1/orders/{id}/cancel'),
(8,'order:view','查看订单','orders','/api/v1/orders'),
(9,'verify:scan','扫码核销','orders','/api/v1/verify/scan'),
(10,'refund:apply','发起退款','orders','/api/v1/refunds'),
(11,'refund:audit','退款审批','operation','/api/v1/operation/refunds/{id}/audit'),
(12,'content:publish','发布攻略','content','/api/v1/strategies'),
(13,'content:audit','内容审核','operation','/api/v1/operation/audits'),
(14,'resource:edit','资源编辑','operation','/api/v1/operation/resources'),
(15,'coupon:edit','优惠券编辑','operation','/api/v1/operation/coupons'),
(16,'topic:edit','专题编辑','operation','/api/v1/operation/topics'),
(17,'user:edit','用户权限编辑','operation','/api/v1/operation/users'),
(18,'analytics:view','看板查看','analytics','/api/v1/analytics/overview'),
(19,'merchant:edit','商户编辑','operation','/api/v1/operation/merchants'),
(20,'faq:edit','客服知识库编辑','operation','/api/v1/operation/faqs'),
(21,'event:edit','活动编辑','operation','/api/v1/operation/events'),
(22,'complaint:handle','投诉处理','operation','/api/v1/operation/complaints');

INSERT INTO `sys_role_permission` (`role_id`,`permission_id`) VALUES
(1,1),
(1,2),
(1,6),
(1,7),
(1,8),
(1,12),
(2,1),
(2,2),
(2,3),
(2,4),
(2,5),
(2,6),
(2,7),
(2,8),
(2,9),
(2,10),
(2,20),
(2,21),
(2,22),
(3,1),
(3,2),
(3,3),
(3,5),
(3,7),
(3,8),
(3,11),
(3,13),
(3,14),
(3,15),
(3,16),
(3,18),
(3,20),
(3,21),
(3,22),
(4,1),
(4,2),
(4,3),
(4,4),
(4,5),
(4,6),
(4,7),
(4,8),
(4,9),
(4,10),
(4,11),
(4,12),
(4,13),
(4,14),
(4,15),
(4,16),
(4,17),
(4,18),
(4,19),
(4,20),
(4,21),
(4,22);

INSERT INTO `sys_user` (`id`,`username`,`password`,`real_name`,`phone`,`id_card`,`user_type`,`status`,`point_balance`,`member_level`) VALUES
(1,'tourist','$2a$10$s62LnIVfSL84gZVQb4ZezOTUPAf9fcfrcJS5TtlW4.fDuyNgkdAU6','张游客','13800138000','430202199001011234',1,1,860,2),
(2,'merchant','$2a$10$s62LnIVfSL84gZVQb4ZezOTUPAf9fcfrcJS5TtlW4.fDuyNgkdAU6','李商户','13900139000','430203198802025678',2,1,0,1),
(3,'operator','$2a$10$s62LnIVfSL84gZVQb4ZezOTUPAf9fcfrcJS5TtlW4.fDuyNgkdAU6','王运营','13700137000','430204199303039012',3,1,0,1),
(4,'admin','$2a$10$s62LnIVfSL84gZVQb4ZezOTUPAf9fcfrcJS5TtlW4.fDuyNgkdAU6','超级管理员','13600136000','430205199404045678',4,1,0,5);
INSERT INTO `sys_user_role` (`user_id`,`role_id`) VALUES (1,1),(2,2),(3,3),(4,4);
INSERT INTO `zz_merchant` (`id`,`merchant_name`,`credit_code`,`contact_name`,`contact_phone`,`region_id`,`status`) VALUES
(1,'株洲文旅景区运营有限公司','91430200MA4XXXXXXX','李商户','13900139000',4,1),
(2,'炎帝陵景区管理中心','91430225MA4YYYYYYY','陈主任','13807331234',8,1);

INSERT INTO `zz_route` (`id`,`route_name`,`theme`,`days`,`budget_min`,`budget_max`,`intro`,`cover_url`,`status`) VALUES
(1,'寻根祭祖 1 日','古',1,0.00,200.00,'株洲主题线路，含景点序列与建议时长','/static/routes/1.jpg',1),
(2,'红色初心 2 日','红',2,0.00,500.00,'株洲主题线路，含景点序列与建议时长','/static/routes/2.jpg',1),
(3,'工业文明 1 日','蓝',1,0.00,300.00,'株洲主题线路，含景点序列与建议时长','/static/routes/3.jpg',1),
(4,'生态康养 2 日','绿',2,0.00,600.00,'株洲主题线路，含景点序列与建议时长','/static/routes/4.jpg',1),
(5,'瓷艺体验 1 日','蓝',1,0.00,400.00,'株洲主题线路，含景点序列与建议时长','/static/routes/5.jpg',1),
(6,'长株潭联游 3 日','橙',3,0.00,1200.00,'株洲主题线路，含景点序列与建议时长','/static/routes/6.jpg',1);

INSERT INTO `zz_route_spot` (`route_id`,`spot_id`,`day_no`,`sort_no`,`stay_minutes`) VALUES
(1,1,1,1,90),
(1,2,1,2,90),
(1,3,2,3,90),
(1,4,2,4,90),
(2,5,1,1,90),
(2,6,1,2,90),
(2,7,2,3,90),
(2,8,2,4,90),
(3,9,1,1,90),
(3,10,1,2,90),
(3,11,2,3,90),
(3,12,2,4,90),
(4,13,1,1,90),
(4,14,1,2,90),
(4,15,2,3,90),
(4,16,2,4,90),
(5,17,1,1,90),
(5,18,1,2,90),
(5,19,2,3,90),
(5,20,2,4,90),
(6,21,1,1,90),
(6,22,1,2,90),
(6,23,2,3,90),
(6,24,2,4,90);

INSERT INTO `zz_tag` (`id`,`tag_name`,`tag_type`) VALUES (1,'始祖文化','主题'),(2,'生态康养','主题'),(3,'红色初心','主题'),(4,'工业文明','主题'),(5,'主题游乐','主题'),(6,'亲子','人群'),(7,'研学','人群'),(8,'避暑','玩法'),(9,'摄影','玩法');
INSERT INTO `zz_spot_tag` (`spot_id`,`tag_id`) VALUES (1,1),(2,2),(3,1),(4,5),(5,1),(6,3),(7,2),(8,1),(9,3),(10,2),(12,3),(15,4),(21,1),(22,5);
INSERT INTO `zz_topic` (`id`,`topic_name`,`main_flag`,`start_time`,`end_time`,`sort_no`,`intro`,`status`) VALUES
(1,'炎帝祭祖',1,DATE_SUB(NOW(),INTERVAL 1 DAY),DATE_ADD(NOW(),INTERVAL 30 DAY),10,'炎帝陵祭祖专题',1),
(2,'醴陵瓷博会',0,DATE_SUB(NOW(),INTERVAL 1 DAY),DATE_ADD(NOW(),INTERVAL 30 DAY),9,'醴陵陶瓷文化专题',1);
INSERT INTO `zz_topic_spot` (`topic_id`,`spot_id`) VALUES (1,1),(1,3),(2,15),(2,24);
INSERT INTO `zz_coupon` (`id`,`coupon_name`,`coupon_type`,`threshold_amount`,`discount_amount`,`total_stock`,`remain_stock`,`start_time`,`end_time`,`status`) VALUES
(1,'门票满100减20',1,100.00,20.00,10000,10000,DATE_SUB(NOW(),INTERVAL 1 DAY),DATE_ADD(NOW(),INTERVAL 60 DAY),1),
(2,'炎帝陵九折券',2,0.00,NULL,5000,5000,DATE_SUB(NOW(),INTERVAL 1 DAY),DATE_ADD(NOW(),INTERVAL 60 DAY),1);
INSERT INTO `zz_coupon` (`coupon_name`,`coupon_type`,`threshold_amount`,`discount_rate`,`total_stock`,`remain_stock`,`start_time`,`end_time`,`status`) VALUES
('新客折扣券',2,0.00,0.900,3000,3000,DATE_SUB(NOW(),INTERVAL 1 DAY),DATE_ADD(NOW(),INTERVAL 60 DAY),1);
INSERT INTO `zz_user_coupon` (`user_id`,`coupon_id`,`status`) VALUES (1,1,0),(1,3,0);
INSERT INTO `zz_point_record` (`user_id`,`change_type`,`points`,`balance`,`biz_type`,`remark`) VALUES (1,1,860,860,'seed','初始化种子积分');
INSERT INTO `zz_message` (`user_id`,`msg_type`,`title`,`content`,`read_flag`) VALUES (1,'system','欢迎使用云-株洲','您的文旅之旅从这里开始，已完成实名认证的游客可直接预约购票。',0);
INSERT INTO `zz_strategy` (`id`,`title`,`author_id`,`spot_id`,`theme`,`cover_url`,`content`,`image_count`,`audit_status`,`view_count`,`like_count`,`top_flag`) VALUES
(1,'炎帝陵一日寻根之旅完整攻略',1,1,'古','/static/strategies/1.jpg','从鹿原镇入门到炎帝陵祭典的完整游览路线，包含开放时间、交通接驳与周边餐饮建议，适合首次到访株洲的游客参考。',3,1,1280,86,1),
(2,'神农谷避暑徒步路线分享',1,2,'绿','/static/strategies/2.jpg',"夏季进入神农谷，沿溪谷步道行走约三小时，沿途可观察原始次生林与瀑布群，建议携带防滑鞋与驱蚊用品。",2,1,760,42,0),
(3,'醴陵陶瓷文化体验记录',1,15,'蓝','/static/strategies/3.jpg','参观中国陶瓷谷与陶瓷博物馆后，可前往工坊体验釉下五彩绘制，全程约两小时，成品可邮寄回家。',4,0,0,0,0);
INSERT INTO `zz_strategy_image` (`strategy_id`,`image_url`,`sort_no`) VALUES (1,'/static/strategies/1_1.jpg',1),(2,'/static/strategies/2_1.jpg',1);
INSERT INTO `zz_comment` (`target_type`,`target_id`,`user_id`,`content`,`audit_status`) VALUES ('strategy',1,1,'攻略很实用，路线安排合理。',1),('spot',1,1,'景区服务很好，预约入园很顺畅。',1);
