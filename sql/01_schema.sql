-- 云-株洲 文旅平台初始化脚本，由 tools/gen_sql.py 生成
-- 字符集 utf8mb4 / 排序规则 utf8mb4_general_ci / MySQL 8.0+
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  username varchar(64) NOT NULL COMMENT '登录账号',
  password varchar(100) NOT NULL COMMENT 'BCrypt cost=10',
  real_name varchar(40) DEFAULT NULL COMMENT '真实姓名',
  phone varchar(128) DEFAULT NULL COMMENT '手机号 AES-256-GCM',
  id_card varchar(128) DEFAULT NULL COMMENT '身份证 AES-256-GCM',
  user_type tinyint NOT NULL DEFAULT 1 COMMENT '1游客 2商户 3运营 4超管',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
  point_balance int NOT NULL DEFAULT 0 COMMENT '积分余额',
  member_level tinyint NOT NULL DEFAULT 1 COMMENT '会员等级 1-5',
  avatar_url varchar(255) DEFAULT NULL COMMENT '头像',
  last_login_time datetime DEFAULT NULL COMMENT '最后登录时间',
  UNIQUE KEY `uk_user_name` (`username`,`deleted`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户';

DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  role_code varchar(40) NOT NULL COMMENT '角色编码',
  role_name varchar(40) NOT NULL COMMENT '角色名称',
  remark varchar(200) DEFAULT NULL COMMENT '备注',
  UNIQUE KEY `uk_role_code` (`role_code`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色';

DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '用户ID',
  role_id bigint NOT NULL COMMENT '角色ID',
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户角色';

DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  permission_code varchar(80) NOT NULL COMMENT '权限编码，与接口一一对应',
  permission_name varchar(80) NOT NULL COMMENT '权限名称',
  module varchar(40) NOT NULL COMMENT '模块',
  path varchar(160) DEFAULT NULL COMMENT '接口路径',
  UNIQUE KEY `uk_permission_code` (`permission_code`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='权限点';

DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  role_id bigint NOT NULL COMMENT '角色ID',
  permission_id bigint NOT NULL COMMENT '权限ID',
  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色权限';

DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint DEFAULT NULL COMMENT '操作人',
  operator varchar(64) DEFAULT NULL COMMENT '账号',
  ip varchar(64) DEFAULT NULL COMMENT 'IP',
  api_path varchar(160) DEFAULT NULL COMMENT '接口',
  method varchar(10) DEFAULT NULL COMMENT 'HTTP方法',
  param_summary varchar(500) DEFAULT NULL COMMENT '入参摘要（脱敏）',
  result varchar(20) DEFAULT NULL COMMENT '结果',
  cost_ms int NOT NULL DEFAULT 0 COMMENT '耗时毫秒',
  KEY `idx_oper_time` (`create_time`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志';

DROP TABLE IF EXISTS `zz_region`;
CREATE TABLE `zz_region` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  region_code varchar(20) NOT NULL COMMENT '行政区划编码',
  name varchar(40) NOT NULL COMMENT '名称',
  region_type tinyint NOT NULL COMMENT '1区 2县 3县级市',
  sort_no int NOT NULL DEFAULT 0 COMMENT '排序',
  UNIQUE KEY `uk_region_code` (`region_code`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='行政区划';

DROP TABLE IF EXISTS `zz_scenic_spot`;
CREATE TABLE `zz_scenic_spot` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  spot_code varchar(20) NOT NULL COMMENT '唯一编码 ZZ-区县缩写-序号',
  name varchar(80) NOT NULL COMMENT '景点全称',
  region_id bigint NOT NULL COMMENT '所属区县',
  level tinyint NOT NULL DEFAULT 3 COMMENT 'A级 2/3/4/5',
  theme varchar(10) NOT NULL DEFAULT '古' COMMENT '古绿红蓝橙',
  category varchar(20) NOT NULL DEFAULT '人文' COMMENT '人文/自然/主题乐园/工业/红色',
  address varchar(200) NOT NULL COMMENT '详细地址',
  longitude decimal(10,6) DEFAULT NULL COMMENT '经度',
  latitude decimal(10,6) DEFAULT NULL COMMENT '纬度',
  open_time varchar(50) DEFAULT NULL COMMENT '开放时间',
  phone varchar(20) DEFAULT NULL COMMENT '咨询电话',
  intro text COMMENT '图文介绍',
  cover_url varchar(255) NOT NULL COMMENT '封面图',
  audio_url varchar(255) DEFAULT NULL COMMENT '语音讲解',
  audio_duration int NOT NULL DEFAULT 0 COMMENT '讲解秒数，不超过180',
  ticket_mode tinyint NOT NULL DEFAULT 0 COMMENT '0免费 1购票',
  merchant_id bigint DEFAULT NULL COMMENT '运营商户',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  score decimal(2,1) NOT NULL DEFAULT 5.0 COMMENT '评分',
  view_count bigint NOT NULL DEFAULT 0 COMMENT '浏览量',
  favorite_count int NOT NULL DEFAULT 0 COMMENT '收藏量',
  sort_no int NOT NULL DEFAULT 0 COMMENT '越大越前',
  hot_score decimal(10,4) NOT NULL DEFAULT 0.0000 COMMENT '热度分',
  UNIQUE KEY `uk_spot_code` (`spot_code`),
  KEY `idx_spot_region` (`region_id`,`level`,`theme`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='景点';

DROP TABLE IF EXISTS `zz_spot_image`;
CREATE TABLE `zz_spot_image` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  spot_id bigint NOT NULL COMMENT '景点ID',
  image_url varchar(255) NOT NULL COMMENT '图片地址',
  sort_no int NOT NULL DEFAULT 0 COMMENT '排序',
  KEY `idx_image_spot` (`spot_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='景点图片';

DROP TABLE IF EXISTS `zz_ticket_type`;
CREATE TABLE `zz_ticket_type` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  spot_id bigint NOT NULL COMMENT '景点ID',
  name varchar(40) NOT NULL COMMENT '成人票/学生票/老人票/儿童票',
  price decimal(10,2) NOT NULL COMMENT '售价',
  original_price decimal(10,2) NOT NULL COMMENT '门市价',
  audience varchar(60) DEFAULT NULL COMMENT '适用人群',
  refund_rule tinyint NOT NULL DEFAULT 1 COMMENT '0不可退 1未核销可退 2随时可退',
  refund_deadline_hour smallint NOT NULL DEFAULT 24 COMMENT '退款截止小时',
  stock_type tinyint NOT NULL DEFAULT 2 COMMENT '0不限 1按日 2按时段',
  daily_limit int DEFAULT NULL COMMENT '日上限',
  per_user_limit tinyint NOT NULL DEFAULT 5 COMMENT '单笔限购',
  valid_days smallint NOT NULL DEFAULT 1 COMMENT '有效期天数',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0停售 1在售',
  KEY `idx_ticket_spot` (`spot_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='票种';

DROP TABLE IF EXISTS `zz_time_slot`;
CREATE TABLE `zz_time_slot` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  spot_id bigint NOT NULL COMMENT '景点ID',
  slot_date date NOT NULL COMMENT '游玩日期',
  start_time time NOT NULL COMMENT '开始时间',
  end_time time NOT NULL COMMENT '结束时间',
  capacity int NOT NULL DEFAULT 500 COMMENT '容量1-5000',
  sold_count int NOT NULL DEFAULT 0 COMMENT '已售数量',
  version int NOT NULL DEFAULT 0 COMMENT '乐观锁',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0停售 1在售',
  UNIQUE KEY `uk_slot` (`spot_id`,`slot_date`,`start_time`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分时时段与库存';

DROP TABLE IF EXISTS `zz_order`;
CREATE TABLE `zz_order` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  order_no varchar(32) NOT NULL COMMENT 'yyyyMMddHHmmss+6位随机数',
  user_id bigint NOT NULL COMMENT '用户ID',
  merchant_id bigint DEFAULT NULL COMMENT '商户ID',
  spot_id bigint NOT NULL COMMENT '景点ID',
  slot_id bigint NOT NULL COMMENT '时段ID',
  visit_date date NOT NULL COMMENT '入园日期',
  visitor_name varchar(40) NOT NULL COMMENT '取票人',
  visitor_id_card varchar(128) NOT NULL COMMENT '身份证密文',
  visitor_phone varchar(128) NOT NULL COMMENT '手机号密文',
  quantity smallint NOT NULL DEFAULT 1 COMMENT '张数1-5',
  unit_price decimal(10,2) NOT NULL COMMENT '单价快照',
  total_amount decimal(10,2) NOT NULL COMMENT '应收',
  discount_amount decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠',
  pay_amount decimal(10,2) NOT NULL COMMENT '实付',
  coupon_id bigint DEFAULT NULL COMMENT '用户券ID',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待支付1待使用2已核销3已完成4已取消5退款中6已退款',
  pay_channel tinyint DEFAULT NULL COMMENT '1微信2支付宝3沙箱',
  pay_time datetime DEFAULT NULL COMMENT '支付时间',
  verify_time datetime DEFAULT NULL COMMENT '核销时间',
  expire_time datetime NOT NULL COMMENT '创建+30分钟',
  qr_code varchar(64) NOT NULL COMMENT '16位核销码',
  cancel_reason varchar(100) DEFAULT NULL COMMENT '取消/驳回原因',
  version int NOT NULL DEFAULT 0 COMMENT '乐观锁',
  UNIQUE KEY `uk_order_no` (`order_no`),
  UNIQUE KEY `uk_qr_code` (`qr_code`),
  KEY `idx_order_user` (`user_id`,`status`),
  KEY `idx_order_spot_date` (`spot_id`,`visit_date`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单';

DROP TABLE IF EXISTS `zz_order_item`;
CREATE TABLE `zz_order_item` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  order_id bigint NOT NULL COMMENT '订单ID',
  ticket_type_id bigint NOT NULL COMMENT '票种ID',
  ticket_name varchar(40) NOT NULL COMMENT '票种快照',
  quantity smallint NOT NULL COMMENT '数量',
  price decimal(10,2) NOT NULL COMMENT '单价快照',
  KEY `idx_item_order` (`order_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单明细';

DROP TABLE IF EXISTS `zz_verify_record`;
CREATE TABLE `zz_verify_record` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  order_id bigint NOT NULL COMMENT '订单ID',
  qr_code varchar(64) NOT NULL COMMENT '被扫描的核销码',
  verify_user_id bigint NOT NULL COMMENT '核销操作人',
  verify_type tinyint NOT NULL DEFAULT 1 COMMENT '1扫码 2手工',
  device_no varchar(40) DEFAULT NULL COMMENT '设备号',
  result tinyint NOT NULL DEFAULT 1 COMMENT '1成功 0失败',
  fail_reason varchar(100) DEFAULT NULL COMMENT '失败原因',
  KEY `idx_verify_order` (`order_id`),
  KEY `idx_verify_qr` (`qr_code`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='核销记录';

DROP TABLE IF EXISTS `zz_refund`;
CREATE TABLE `zz_refund` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  refund_no varchar(40) NOT NULL COMMENT '退款单号',
  order_id bigint NOT NULL COMMENT '订单ID',
  user_id bigint NOT NULL COMMENT '申请人',
  amount decimal(10,2) NOT NULL COMMENT '退款金额',
  reason varchar(200) NOT NULL COMMENT '申请理由',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回',
  audit_user_id bigint DEFAULT NULL COMMENT '审批人',
  audit_remark varchar(200) DEFAULT NULL COMMENT '审批意见/驳回理由',
  refund_time datetime DEFAULT NULL COMMENT '退款完成时间',
  UNIQUE KEY `uk_refund_no` (`refund_no`),
  KEY `idx_refund_order` (`order_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='退款单';

DROP TABLE IF EXISTS `zz_route`;
CREATE TABLE `zz_route` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  route_name varchar(100) NOT NULL COMMENT '线路名称',
  theme varchar(10) NOT NULL COMMENT '主题',
  days smallint NOT NULL COMMENT '天数',
  budget_min decimal(10,2) NOT NULL COMMENT '预算下限',
  budget_max decimal(10,2) NOT NULL COMMENT '预算上限',
  intro text COMMENT '线路介绍',
  cover_url varchar(255) DEFAULT NULL COMMENT '封面',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='主题线路';

DROP TABLE IF EXISTS `zz_route_spot`;
CREATE TABLE `zz_route_spot` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  route_id bigint NOT NULL COMMENT '线路ID',
  spot_id bigint NOT NULL COMMENT '景点ID',
  day_no smallint NOT NULL COMMENT '第几天',
  sort_no int NOT NULL COMMENT '顺序',
  stay_minutes int NOT NULL DEFAULT 60 COMMENT '建议时长分钟',
  KEY `idx_route_spot` (`route_id`,`day_no`,`sort_no`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='线路景点';

DROP TABLE IF EXISTS `zz_strategy`;
CREATE TABLE `zz_strategy` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  title varchar(100) NOT NULL COMMENT '标题5-100字',
  author_id bigint NOT NULL COMMENT '作者',
  spot_id bigint DEFAULT NULL COMMENT '关联景点',
  theme varchar(10) DEFAULT NULL COMMENT '主题',
  cover_url varchar(255) NOT NULL COMMENT '封面',
  content mediumtext NOT NULL COMMENT '正文50-5000字',
  image_count tinyint NOT NULL DEFAULT 0 COMMENT '配图1-9',
  audit_status tinyint NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回',
  audit_user_id bigint DEFAULT NULL COMMENT '审核人',
  audit_remark varchar(200) DEFAULT NULL COMMENT '驳回理由不少于10字',
  view_count bigint NOT NULL DEFAULT 0 COMMENT '浏览量',
  like_count int NOT NULL DEFAULT 0 COMMENT '点赞量',
  top_flag tinyint NOT NULL DEFAULT 0 COMMENT '0普通 1置顶',
  KEY `idx_strategy_audit` (`audit_status`,`top_flag`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='攻略';

DROP TABLE IF EXISTS `zz_strategy_image`;
CREATE TABLE `zz_strategy_image` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  strategy_id bigint NOT NULL COMMENT '攻略ID',
  image_url varchar(255) NOT NULL COMMENT '图片',
  sort_no int NOT NULL DEFAULT 0 COMMENT '排序',
  KEY `idx_si_strategy` (`strategy_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='攻略配图';

DROP TABLE IF EXISTS `zz_comment`;
CREATE TABLE `zz_comment` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  target_type varchar(20) NOT NULL COMMENT 'strategy/spot',
  target_id bigint NOT NULL COMMENT '目标ID',
  user_id bigint NOT NULL COMMENT '评论人',
  parent_id bigint NOT NULL DEFAULT 0 COMMENT '父评论0为一级',
  content varchar(500) NOT NULL COMMENT '内容',
  audit_status tinyint NOT NULL DEFAULT 1 COMMENT '0待审 1通过 2驳回',
  report_count int NOT NULL DEFAULT 0 COMMENT '举报次数',
  KEY `idx_comment_target` (`target_type`,`target_id`,`parent_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='评论';

DROP TABLE IF EXISTS `zz_like`;
CREATE TABLE `zz_like` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '用户',
  target_type varchar(20) NOT NULL COMMENT '目标类型',
  target_id bigint NOT NULL COMMENT '目标ID',
  UNIQUE KEY `uk_like` (`user_id`,`target_type`,`target_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='点赞';

DROP TABLE IF EXISTS `zz_favorite`;
CREATE TABLE `zz_favorite` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '用户',
  target_type varchar(20) NOT NULL COMMENT 'spot/strategy/product',
  target_id bigint NOT NULL COMMENT '目标ID',
  UNIQUE KEY `uk_favorite` (`user_id`,`target_type`,`target_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='收藏';

DROP TABLE IF EXISTS `zz_report`;
CREATE TABLE `zz_report` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '举报人',
  target_type varchar(20) NOT NULL COMMENT '目标类型',
  target_id bigint NOT NULL COMMENT '目标ID',
  reason varchar(200) NOT NULL COMMENT '理由',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待处理 1转人工 2已处理',
  KEY `idx_report_target` (`target_type`,`target_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='举报';

DROP TABLE IF EXISTS `zz_travel_plan`;
CREATE TABLE `zz_travel_plan` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '用户',
  plan_name varchar(80) NOT NULL COMMENT '行程名称',
  days smallint NOT NULL DEFAULT 1 COMMENT '天数',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='行程';

DROP TABLE IF EXISTS `zz_plan_item`;
CREATE TABLE `zz_plan_item` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  plan_id bigint NOT NULL COMMENT '行程ID',
  spot_id bigint NOT NULL COMMENT '景点ID',
  day_no smallint NOT NULL COMMENT '第几天',
  sort_no int NOT NULL COMMENT '顺序',
  KEY `idx_plan_item` (`plan_id`,`day_no`,`sort_no`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='行程条目';

DROP TABLE IF EXISTS `zz_merchant`;
CREATE TABLE `zz_merchant` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  merchant_name varchar(100) NOT NULL COMMENT '主体名称',
  credit_code varchar(40) NOT NULL COMMENT '统一社会信用代码',
  contact_name varchar(40) NOT NULL COMMENT '联系人',
  contact_phone varchar(128) NOT NULL COMMENT '联系电话密文',
  region_id bigint DEFAULT NULL COMMENT '区县',
  license_url varchar(255) DEFAULT NULL COMMENT '资质附件',
  license_expire date DEFAULT NULL COMMENT '资质到期日',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待审 1正常 2过期停售',
  UNIQUE KEY `uk_credit` (`credit_code`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商户';

DROP TABLE IF EXISTS `zz_ich_project`;
CREATE TABLE `zz_ich_project` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  project_name varchar(120) NOT NULL COMMENT '项目名称',
  level tinyint NOT NULL COMMENT '1国家级 2省级 3市级 4其他',
  category varchar(40) DEFAULT NULL COMMENT '类别',
  inheritor varchar(80) DEFAULT NULL COMMENT '传承人',
  region_id bigint DEFAULT NULL COMMENT '所属区县',
  workshop_name varchar(120) DEFAULT NULL COMMENT '工坊/街区',
  intro text COMMENT '介绍',
  cover_url varchar(255) DEFAULT NULL COMMENT '封面',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  KEY `idx_ich_level` (`level`,`status`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='非遗项目';

DROP TABLE IF EXISTS `zz_relic_unit`;
CREATE TABLE `zz_relic_unit` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  relic_name varchar(120) NOT NULL COMMENT '文物名称',
  protection_level varchar(40) NOT NULL COMMENT '保护级别',
  batch varchar(40) DEFAULT NULL COMMENT '批次',
  region_id bigint DEFAULT NULL COMMENT '区县',
  address varchar(200) DEFAULT NULL COMMENT '地址',
  intro text COMMENT '介绍',
  category varchar(40) DEFAULT NULL COMMENT '文保单位/传统村落/工业遗产',
  KEY `idx_relic_level` (`protection_level`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文物与文保单位';

DROP TABLE IF EXISTS `zz_product`;
CREATE TABLE `zz_product` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  product_name varchar(100) NOT NULL COMMENT '商品名称',
  ich_id bigint DEFAULT NULL COMMENT '关联非遗',
  price decimal(10,2) NOT NULL COMMENT '价格',
  cover_url varchar(255) DEFAULT NULL COMMENT '封面',
  external_url varchar(255) DEFAULT NULL COMMENT '外链，为空则不显示购买按钮',
  intro text COMMENT '介绍',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文创商品';

DROP TABLE IF EXISTS `zz_coupon`;
CREATE TABLE `zz_coupon` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  coupon_name varchar(100) NOT NULL COMMENT '券名',
  coupon_type tinyint NOT NULL COMMENT '1满减 2折扣',
  threshold_amount decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '门槛',
  discount_amount decimal(10,2) DEFAULT NULL COMMENT '满减额',
  discount_rate decimal(4,3) DEFAULT NULL COMMENT '折扣率',
  total_stock int NOT NULL COMMENT '库存1-100000',
  remain_stock int NOT NULL COMMENT '剩余库存',
  start_time datetime NOT NULL COMMENT '开始',
  end_time datetime NOT NULL COMMENT '结束',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='优惠券模板';

DROP TABLE IF EXISTS `zz_user_coupon`;
CREATE TABLE `zz_user_coupon` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '用户',
  coupon_id bigint NOT NULL COMMENT '券模板',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0未用 1已用 2过期',
  use_time datetime DEFAULT NULL COMMENT '使用时间',
  KEY `idx_uc_user` (`user_id`,`status`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户券';

DROP TABLE IF EXISTS `zz_point_record`;
CREATE TABLE `zz_point_record` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '用户',
  change_type tinyint NOT NULL COMMENT '1获得 2消耗',
  points int NOT NULL COMMENT '变动值',
  balance int NOT NULL COMMENT '变动后余额',
  biz_type varchar(40) NOT NULL COMMENT '业务类型',
  biz_id bigint DEFAULT NULL COMMENT '业务ID',
  remark varchar(100) DEFAULT NULL COMMENT '说明',
  KEY `idx_point_user` (`user_id`,`create_time`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='积分流水';

DROP TABLE IF EXISTS `zz_message`;
CREATE TABLE `zz_message` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '接收人',
  msg_type varchar(40) NOT NULL COMMENT 'pay/verify/refund/audit/system',
  title varchar(100) NOT NULL COMMENT '标题',
  content varchar(500) NOT NULL COMMENT '内容',
  read_flag tinyint NOT NULL DEFAULT 0 COMMENT '0未读 1已读',
  retry_count int NOT NULL DEFAULT 0 COMMENT '推送重试次数',
  KEY `idx_msg_user` (`user_id`,`read_flag`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='站内信';

DROP TABLE IF EXISTS `zz_topic`;
CREATE TABLE `zz_topic` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  topic_name varchar(100) NOT NULL COMMENT '专题名',
  main_flag tinyint NOT NULL DEFAULT 0 COMMENT '1首页主专题',
  start_time datetime NOT NULL COMMENT '开始',
  end_time datetime NOT NULL COMMENT '结束',
  sort_no int NOT NULL DEFAULT 0 COMMENT '排序',
  cover_url varchar(255) DEFAULT NULL COMMENT '封面',
  intro text COMMENT '介绍',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='专题';

DROP TABLE IF EXISTS `zz_topic_spot`;
CREATE TABLE `zz_topic_spot` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  topic_id bigint NOT NULL COMMENT '专题ID',
  spot_id bigint NOT NULL COMMENT '景点ID',
  UNIQUE KEY `uk_topic_spot` (`topic_id`,`spot_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='专题景点';

DROP TABLE IF EXISTS `zz_topic_strategy`;
CREATE TABLE `zz_topic_strategy` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  topic_id bigint NOT NULL COMMENT '专题ID',
  strategy_id bigint NOT NULL COMMENT '攻略ID',
  UNIQUE KEY `uk_topic_strategy` (`topic_id`,`strategy_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='专题攻略';

DROP TABLE IF EXISTS `zz_spot_hourly_stat`;
CREATE TABLE `zz_spot_hourly_stat` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  spot_id bigint NOT NULL COMMENT '景点ID',
  stat_hour datetime NOT NULL COMMENT '统计小时',
  pv bigint NOT NULL DEFAULT 0 COMMENT '浏览',
  fav int NOT NULL DEFAULT 0 COMMENT '收藏',
  ord int NOT NULL DEFAULT 0 COMMENT '订单',
  pay_amount decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '支付金额',
  UNIQUE KEY `uk_stat_hour` (`spot_id`,`stat_hour`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='景点小时统计';

DROP TABLE IF EXISTS `zz_tag`;
CREATE TABLE `zz_tag` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  tag_name varchar(40) NOT NULL COMMENT '标签名',
  tag_type varchar(20) DEFAULT NULL COMMENT '主题/人群/玩法',
  UNIQUE KEY `uk_tag_name` (`tag_name`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='标签';

DROP TABLE IF EXISTS `zz_spot_tag`;
CREATE TABLE `zz_spot_tag` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  spot_id bigint NOT NULL COMMENT '景点ID',
  tag_id bigint NOT NULL COMMENT '标签ID',
  UNIQUE KEY `uk_spot_tag` (`spot_id`,`tag_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='景点标签';

DROP TABLE IF EXISTS `zz_faq`;
CREATE TABLE `zz_faq` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  question varchar(200) NOT NULL COMMENT '问题',
  answer text NOT NULL COMMENT '答案',
  category varchar(40) DEFAULT NULL COMMENT '分类',
  keywords varchar(200) DEFAULT NULL COMMENT '关键词',
  hit_count int NOT NULL DEFAULT 0 COMMENT '命中次数',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='客服知识库';

DROP TABLE IF EXISTS `zz_event`;
CREATE TABLE `zz_event` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  event_name varchar(120) NOT NULL COMMENT '活动名',
  spot_id bigint DEFAULT NULL COMMENT '关联景点',
  start_time datetime NOT NULL COMMENT '开始',
  end_time datetime NOT NULL COMMENT '结束',
  place varchar(120) DEFAULT NULL COMMENT '地点',
  intro text COMMENT '介绍',
  cover_url varchar(255) DEFAULT NULL COMMENT '封面',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='活动日历';

DROP TABLE IF EXISTS `zz_notice`;
CREATE TABLE `zz_notice` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  title varchar(120) NOT NULL COMMENT '标题',
  spot_id bigint DEFAULT NULL COMMENT '景点，空为全市',
  content text NOT NULL COMMENT '内容',
  top_flag tinyint NOT NULL DEFAULT 0 COMMENT '置顶',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='景区公告';

DROP TABLE IF EXISTS `zz_convenience`;
CREATE TABLE `zz_convenience` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  spot_id bigint NOT NULL COMMENT '景点',
  facility_type varchar(40) NOT NULL COMMENT '厕所/医疗点/停车/无障碍',
  name varchar(100) NOT NULL COMMENT '名称',
  longitude decimal(10,6) DEFAULT NULL COMMENT '经度',
  latitude decimal(10,6) DEFAULT NULL COMMENT '纬度',
  detail varchar(200) DEFAULT NULL COMMENT '说明',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='便民信息';

DROP TABLE IF EXISTS `zz_complaint`;
CREATE TABLE `zz_complaint` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '提交人',
  complaint_type varchar(40) NOT NULL COMMENT '投诉/建议/求助',
  content varchar(500) NOT NULL COMMENT '内容',
  phone varchar(128) DEFAULT NULL COMMENT '联系方式密文',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待处理 1处理中 2已办结',
  reply varchar(500) DEFAULT NULL COMMENT '回复',
  handle_user_id bigint DEFAULT NULL COMMENT '处理人',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投诉建议工单';

DROP TABLE IF EXISTS `zz_check_in`;
CREATE TABLE `zz_check_in` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '用户',
  spot_id bigint NOT NULL COMMENT '景点',
  checkin_date date NOT NULL COMMENT '打卡日期',
  content varchar(200) DEFAULT NULL COMMENT '打卡语',
  UNIQUE KEY `uk_checkin` (`user_id`,`spot_id`,`checkin_date`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='打卡足迹';

DROP TABLE IF EXISTS `zz_share`;
CREATE TABLE `zz_share` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '用户',
  target_type varchar(20) NOT NULL COMMENT 'spot/strategy',
  target_id bigint NOT NULL COMMENT '目标ID',
  poster_url varchar(255) DEFAULT NULL COMMENT '海报地址',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分享海报记录';

DROP TABLE IF EXISTS `zz_search_history`;
CREATE TABLE `zz_search_history` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint DEFAULT NULL COMMENT '用户，空为匿名',
  keyword varchar(100) NOT NULL COMMENT '关键词',
  search_count int NOT NULL DEFAULT 1 COMMENT '搜索次数',
  KEY `idx_keyword` (`keyword`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='搜索历史与热词';

DROP TABLE IF EXISTS `zz_question`;
CREATE TABLE `zz_question` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  spot_id bigint NOT NULL COMMENT '景点',
  user_id bigint NOT NULL COMMENT '提问人',
  question varchar(300) NOT NULL COMMENT '问题',
  answer varchar(500) DEFAULT NULL COMMENT '回答',
  answer_user_id bigint DEFAULT NULL COMMENT '回答人',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待答 1已答',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='景点问答';

DROP TABLE IF EXISTS `zz_invoice`;
CREATE TABLE `zz_invoice` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  user_id bigint NOT NULL COMMENT '用户',
  order_id bigint NOT NULL COMMENT '订单',
  invoice_title varchar(100) NOT NULL COMMENT '抬头',
  tax_no varchar(40) DEFAULT NULL COMMENT '税号',
  email varchar(100) NOT NULL COMMENT '邮箱',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待开 1已开 2驳回',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='发票申请';

DROP TABLE IF EXISTS `zz_bundle`;
CREATE TABLE `zz_bundle` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  bundle_name varchar(100) NOT NULL COMMENT '套餐名',
  spot_ids varchar(200) NOT NULL COMMENT '景点ID逗号分隔',
  price decimal(10,2) NOT NULL COMMENT '套餐价',
  original_price decimal(10,2) NOT NULL COMMENT '原价合计',
  valid_days smallint NOT NULL DEFAULT 30 COMMENT '有效期',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='套餐联票';

DROP TABLE IF EXISTS `zz_member_level`;
CREATE TABLE `zz_member_level` (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  level tinyint NOT NULL COMMENT '等级1-5',
  level_name varchar(40) NOT NULL COMMENT '名称',
  min_points int NOT NULL COMMENT '升级积分',
  discount_rate decimal(4,3) NOT NULL DEFAULT 1.000 COMMENT '门票折扣',
  rights varchar(300) DEFAULT NULL COMMENT '权益说明',
  UNIQUE KEY `uk_level` (`level`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='会员等级';

SET FOREIGN_KEY_CHECKS = 1;
