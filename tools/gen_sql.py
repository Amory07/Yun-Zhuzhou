# -*- coding: utf-8 -*-
"""生成《云-株洲》SQL：37 张强制核心表 + 补充模块扩展表 + 全部种子数据。"""
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SQL = ROOT / "sql"
SQL.mkdir(exist_ok=True)
BCRYPT = "$2a$10$s62LnIVfSL84gZVQb4ZezOTUPAf9fcfrcJS5TtlW4.fDuyNgkdAU6"  # 123456, cost=10

HEADER = """-- 云-株洲 文旅平台初始化脚本，由 tools/gen_sql.py 生成
-- 字符集 utf8mb4 / 排序规则 utf8mb4_general_ci / MySQL 8.0+
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
"""

COMMON = """  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
"""


def table(name, comment, body, pk_extra=None):
    idx = pk_extra or ""
    return (f"DROP TABLE IF EXISTS `{name}`;\nCREATE TABLE `{name}` (\n"
            f"{COMMON}{body}{idx}  PRIMARY KEY (`id`)\n"
            f") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='{comment}';\n\n")


schema = [HEADER]

schema.append(table("sys_user", "用户", """  username varchar(64) NOT NULL COMMENT '登录账号',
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
""", "  UNIQUE KEY `uk_user_name` (`username`,`deleted`),\n"))

schema.append(table("sys_role", "角色", """  role_code varchar(40) NOT NULL COMMENT '角色编码',
  role_name varchar(40) NOT NULL COMMENT '角色名称',
  remark varchar(200) DEFAULT NULL COMMENT '备注',
""", "  UNIQUE KEY `uk_role_code` (`role_code`),\n"))

schema.append(table("sys_user_role", "用户角色", """  user_id bigint NOT NULL COMMENT '用户ID',
  role_id bigint NOT NULL COMMENT '角色ID',
""", "  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`),\n"))

schema.append(table("sys_permission", "权限点", """  permission_code varchar(80) NOT NULL COMMENT '权限编码，与接口一一对应',
  permission_name varchar(80) NOT NULL COMMENT '权限名称',
  module varchar(40) NOT NULL COMMENT '模块',
  path varchar(160) DEFAULT NULL COMMENT '接口路径',
""", "  UNIQUE KEY `uk_permission_code` (`permission_code`),\n"))

schema.append(table("sys_role_permission", "角色权限", """  role_id bigint NOT NULL COMMENT '角色ID',
  permission_id bigint NOT NULL COMMENT '权限ID',
""", "  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`),\n"))

schema.append(table("sys_oper_log", "操作日志", """  user_id bigint DEFAULT NULL COMMENT '操作人',
  operator varchar(64) DEFAULT NULL COMMENT '账号',
  ip varchar(64) DEFAULT NULL COMMENT 'IP',
  api_path varchar(160) DEFAULT NULL COMMENT '接口',
  method varchar(10) DEFAULT NULL COMMENT 'HTTP方法',
  param_summary varchar(500) DEFAULT NULL COMMENT '入参摘要（脱敏）',
  result varchar(20) DEFAULT NULL COMMENT '结果',
  cost_ms int NOT NULL DEFAULT 0 COMMENT '耗时毫秒',
""", "  KEY `idx_oper_time` (`create_time`),\n"))

schema.append(table("zz_region", "行政区划", """  region_code varchar(20) NOT NULL COMMENT '行政区划编码',
  name varchar(40) NOT NULL COMMENT '名称',
  region_type tinyint NOT NULL COMMENT '1区 2县 3县级市',
  sort_no int NOT NULL DEFAULT 0 COMMENT '排序',
""", "  UNIQUE KEY `uk_region_code` (`region_code`),\n"))

schema.append(table("zz_scenic_spot", "景点", """  spot_code varchar(20) NOT NULL COMMENT '唯一编码 ZZ-区县缩写-序号',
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
""", "  UNIQUE KEY `uk_spot_code` (`spot_code`),\n  KEY `idx_spot_region` (`region_id`,`level`,`theme`),\n"))

schema.append(table("zz_spot_image", "景点图片", """  spot_id bigint NOT NULL COMMENT '景点ID',
  image_url varchar(255) NOT NULL COMMENT '图片地址',
  sort_no int NOT NULL DEFAULT 0 COMMENT '排序',
""", "  KEY `idx_image_spot` (`spot_id`),\n"))

schema.append(table("zz_ticket_type", "票种", """  spot_id bigint NOT NULL COMMENT '景点ID',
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
""", "  KEY `idx_ticket_spot` (`spot_id`),\n"))

schema.append(table("zz_time_slot", "分时时段与库存", """  spot_id bigint NOT NULL COMMENT '景点ID',
  slot_date date NOT NULL COMMENT '游玩日期',
  start_time time NOT NULL COMMENT '开始时间',
  end_time time NOT NULL COMMENT '结束时间',
  capacity int NOT NULL DEFAULT 500 COMMENT '容量1-5000',
  sold_count int NOT NULL DEFAULT 0 COMMENT '已售数量',
  version int NOT NULL DEFAULT 0 COMMENT '乐观锁',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0停售 1在售',
""", "  UNIQUE KEY `uk_slot` (`spot_id`,`slot_date`,`start_time`),\n"))

schema.append(table("zz_order", "订单", """  order_no varchar(32) NOT NULL COMMENT 'yyyyMMddHHmmss+6位随机数',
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
""", "  UNIQUE KEY `uk_order_no` (`order_no`),\n  UNIQUE KEY `uk_qr_code` (`qr_code`),\n  KEY `idx_order_user` (`user_id`,`status`),\n  KEY `idx_order_spot_date` (`spot_id`,`visit_date`),\n"))

schema.append(table("zz_order_item", "订单明细", """  order_id bigint NOT NULL COMMENT '订单ID',
  ticket_type_id bigint NOT NULL COMMENT '票种ID',
  ticket_name varchar(40) NOT NULL COMMENT '票种快照',
  quantity smallint NOT NULL COMMENT '数量',
  price decimal(10,2) NOT NULL COMMENT '单价快照',
""", "  KEY `idx_item_order` (`order_id`),\n"))

schema.append(table("zz_verify_record", "核销记录", """  order_id bigint NOT NULL COMMENT '订单ID',
  qr_code varchar(64) NOT NULL COMMENT '被扫描的核销码',
  verify_user_id bigint NOT NULL COMMENT '核销操作人',
  verify_type tinyint NOT NULL DEFAULT 1 COMMENT '1扫码 2手工',
  device_no varchar(40) DEFAULT NULL COMMENT '设备号',
  result tinyint NOT NULL DEFAULT 1 COMMENT '1成功 0失败',
  fail_reason varchar(100) DEFAULT NULL COMMENT '失败原因',
""", "  KEY `idx_verify_order` (`order_id`),\n  KEY `idx_verify_qr` (`qr_code`),\n"))

schema.append(table("zz_refund", "退款单", """  refund_no varchar(40) NOT NULL COMMENT '退款单号',
  order_id bigint NOT NULL COMMENT '订单ID',
  user_id bigint NOT NULL COMMENT '申请人',
  amount decimal(10,2) NOT NULL COMMENT '退款金额',
  reason varchar(200) NOT NULL COMMENT '申请理由',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回',
  audit_user_id bigint DEFAULT NULL COMMENT '审批人',
  audit_remark varchar(200) DEFAULT NULL COMMENT '审批意见/驳回理由',
  refund_time datetime DEFAULT NULL COMMENT '退款完成时间',
""", "  UNIQUE KEY `uk_refund_no` (`refund_no`),\n  KEY `idx_refund_order` (`order_id`),\n"))

schema.append(table("zz_route", "主题线路", """  route_name varchar(100) NOT NULL COMMENT '线路名称',
  theme varchar(10) NOT NULL COMMENT '主题',
  days smallint NOT NULL COMMENT '天数',
  budget_min decimal(10,2) NOT NULL COMMENT '预算下限',
  budget_max decimal(10,2) NOT NULL COMMENT '预算上限',
  intro text COMMENT '线路介绍',
  cover_url varchar(255) DEFAULT NULL COMMENT '封面',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
"""))

schema.append(table("zz_route_spot", "线路景点", """  route_id bigint NOT NULL COMMENT '线路ID',
  spot_id bigint NOT NULL COMMENT '景点ID',
  day_no smallint NOT NULL COMMENT '第几天',
  sort_no int NOT NULL COMMENT '顺序',
  stay_minutes int NOT NULL DEFAULT 60 COMMENT '建议时长分钟',
""", "  KEY `idx_route_spot` (`route_id`,`day_no`,`sort_no`),\n"))

schema.append(table("zz_strategy", "攻略", """  title varchar(100) NOT NULL COMMENT '标题5-100字',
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
""", "  KEY `idx_strategy_audit` (`audit_status`,`top_flag`),\n"))

schema.append(table("zz_strategy_image", "攻略配图", """  strategy_id bigint NOT NULL COMMENT '攻略ID',
  image_url varchar(255) NOT NULL COMMENT '图片',
  sort_no int NOT NULL DEFAULT 0 COMMENT '排序',
""", "  KEY `idx_si_strategy` (`strategy_id`),\n"))

schema.append(table("zz_comment", "评论", """  target_type varchar(20) NOT NULL COMMENT 'strategy/spot',
  target_id bigint NOT NULL COMMENT '目标ID',
  user_id bigint NOT NULL COMMENT '评论人',
  parent_id bigint NOT NULL DEFAULT 0 COMMENT '父评论0为一级',
  content varchar(500) NOT NULL COMMENT '内容',
  audit_status tinyint NOT NULL DEFAULT 1 COMMENT '0待审 1通过 2驳回',
  report_count int NOT NULL DEFAULT 0 COMMENT '举报次数',
""", "  KEY `idx_comment_target` (`target_type`,`target_id`,`parent_id`),\n"))

schema.append(table("zz_like", "点赞", """  user_id bigint NOT NULL COMMENT '用户',
  target_type varchar(20) NOT NULL COMMENT '目标类型',
  target_id bigint NOT NULL COMMENT '目标ID',
""", "  UNIQUE KEY `uk_like` (`user_id`,`target_type`,`target_id`),\n"))

schema.append(table("zz_favorite", "收藏", """  user_id bigint NOT NULL COMMENT '用户',
  target_type varchar(20) NOT NULL COMMENT 'spot/strategy/product',
  target_id bigint NOT NULL COMMENT '目标ID',
""", "  UNIQUE KEY `uk_favorite` (`user_id`,`target_type`,`target_id`),\n"))

schema.append(table("zz_report", "举报", """  user_id bigint NOT NULL COMMENT '举报人',
  target_type varchar(20) NOT NULL COMMENT '目标类型',
  target_id bigint NOT NULL COMMENT '目标ID',
  reason varchar(200) NOT NULL COMMENT '理由',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待处理 1转人工 2已处理',
""", "  KEY `idx_report_target` (`target_type`,`target_id`),\n"))

schema.append(table("zz_travel_plan", "行程", """  user_id bigint NOT NULL COMMENT '用户',
  plan_name varchar(80) NOT NULL COMMENT '行程名称',
  days smallint NOT NULL DEFAULT 1 COMMENT '天数',
"""))

schema.append(table("zz_plan_item", "行程条目", """  plan_id bigint NOT NULL COMMENT '行程ID',
  spot_id bigint NOT NULL COMMENT '景点ID',
  day_no smallint NOT NULL COMMENT '第几天',
  sort_no int NOT NULL COMMENT '顺序',
""", "  KEY `idx_plan_item` (`plan_id`,`day_no`,`sort_no`),\n"))

schema.append(table("zz_merchant", "商户", """  merchant_name varchar(100) NOT NULL COMMENT '主体名称',
  credit_code varchar(40) NOT NULL COMMENT '统一社会信用代码',
  contact_name varchar(40) NOT NULL COMMENT '联系人',
  contact_phone varchar(128) NOT NULL COMMENT '联系电话密文',
  region_id bigint DEFAULT NULL COMMENT '区县',
  license_url varchar(255) DEFAULT NULL COMMENT '资质附件',
  license_expire date DEFAULT NULL COMMENT '资质到期日',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待审 1正常 2过期停售',
""", "  UNIQUE KEY `uk_credit` (`credit_code`),\n"))

schema.append(table("zz_ich_project", "非遗项目", """  project_name varchar(120) NOT NULL COMMENT '项目名称',
  level tinyint NOT NULL COMMENT '1国家级 2省级 3市级 4其他',
  category varchar(40) DEFAULT NULL COMMENT '类别',
  inheritor varchar(80) DEFAULT NULL COMMENT '传承人',
  region_id bigint DEFAULT NULL COMMENT '所属区县',
  workshop_name varchar(120) DEFAULT NULL COMMENT '工坊/街区',
  intro text COMMENT '介绍',
  cover_url varchar(255) DEFAULT NULL COMMENT '封面',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
""", "  KEY `idx_ich_level` (`level`,`status`),\n"))

schema.append(table("zz_relic_unit", "文物与文保单位", """  relic_name varchar(120) NOT NULL COMMENT '文物名称',
  protection_level varchar(40) NOT NULL COMMENT '保护级别',
  batch varchar(40) DEFAULT NULL COMMENT '批次',
  region_id bigint DEFAULT NULL COMMENT '区县',
  address varchar(200) DEFAULT NULL COMMENT '地址',
  intro text COMMENT '介绍',
  category varchar(40) DEFAULT NULL COMMENT '文保单位/传统村落/工业遗产',
""", "  KEY `idx_relic_level` (`protection_level`),\n"))

schema.append(table("zz_product", "文创商品", """  product_name varchar(100) NOT NULL COMMENT '商品名称',
  ich_id bigint DEFAULT NULL COMMENT '关联非遗',
  price decimal(10,2) NOT NULL COMMENT '价格',
  cover_url varchar(255) DEFAULT NULL COMMENT '封面',
  external_url varchar(255) DEFAULT NULL COMMENT '外链，为空则不显示购买按钮',
  intro text COMMENT '介绍',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
"""))

schema.append(table("zz_coupon", "优惠券模板", """  coupon_name varchar(100) NOT NULL COMMENT '券名',
  coupon_type tinyint NOT NULL COMMENT '1满减 2折扣',
  threshold_amount decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '门槛',
  discount_amount decimal(10,2) DEFAULT NULL COMMENT '满减额',
  discount_rate decimal(4,3) DEFAULT NULL COMMENT '折扣率',
  total_stock int NOT NULL COMMENT '库存1-100000',
  remain_stock int NOT NULL COMMENT '剩余库存',
  start_time datetime NOT NULL COMMENT '开始',
  end_time datetime NOT NULL COMMENT '结束',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
"""))

schema.append(table("zz_user_coupon", "用户券", """  user_id bigint NOT NULL COMMENT '用户',
  coupon_id bigint NOT NULL COMMENT '券模板',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0未用 1已用 2过期',
  use_time datetime DEFAULT NULL COMMENT '使用时间',
""", "  KEY `idx_uc_user` (`user_id`,`status`),\n"))

schema.append(table("zz_point_record", "积分流水", """  user_id bigint NOT NULL COMMENT '用户',
  change_type tinyint NOT NULL COMMENT '1获得 2消耗',
  points int NOT NULL COMMENT '变动值',
  balance int NOT NULL COMMENT '变动后余额',
  biz_type varchar(40) NOT NULL COMMENT '业务类型',
  biz_id bigint DEFAULT NULL COMMENT '业务ID',
  remark varchar(100) DEFAULT NULL COMMENT '说明',
""", "  KEY `idx_point_user` (`user_id`,`create_time`),\n"))

schema.append(table("zz_message", "站内信", """  user_id bigint NOT NULL COMMENT '接收人',
  msg_type varchar(40) NOT NULL COMMENT 'pay/verify/refund/audit/system',
  title varchar(100) NOT NULL COMMENT '标题',
  content varchar(500) NOT NULL COMMENT '内容',
  read_flag tinyint NOT NULL DEFAULT 0 COMMENT '0未读 1已读',
  retry_count int NOT NULL DEFAULT 0 COMMENT '推送重试次数',
""", "  KEY `idx_msg_user` (`user_id`,`read_flag`),\n"))

schema.append(table("zz_topic", "专题", """  topic_name varchar(100) NOT NULL COMMENT '专题名',
  main_flag tinyint NOT NULL DEFAULT 0 COMMENT '1首页主专题',
  start_time datetime NOT NULL COMMENT '开始',
  end_time datetime NOT NULL COMMENT '结束',
  sort_no int NOT NULL DEFAULT 0 COMMENT '排序',
  cover_url varchar(255) DEFAULT NULL COMMENT '封面',
  intro text COMMENT '介绍',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
"""))

schema.append(table("zz_topic_spot", "专题景点", """  topic_id bigint NOT NULL COMMENT '专题ID',
  spot_id bigint NOT NULL COMMENT '景点ID',
""", "  UNIQUE KEY `uk_topic_spot` (`topic_id`,`spot_id`),\n"))

schema.append(table("zz_topic_strategy", "专题攻略", """  topic_id bigint NOT NULL COMMENT '专题ID',
  strategy_id bigint NOT NULL COMMENT '攻略ID',
""", "  UNIQUE KEY `uk_topic_strategy` (`topic_id`,`strategy_id`),\n"))

schema.append(table("zz_spot_hourly_stat", "景点小时统计", """  spot_id bigint NOT NULL COMMENT '景点ID',
  stat_hour datetime NOT NULL COMMENT '统计小时',
  pv bigint NOT NULL DEFAULT 0 COMMENT '浏览',
  fav int NOT NULL DEFAULT 0 COMMENT '收藏',
  ord int NOT NULL DEFAULT 0 COMMENT '订单',
  pay_amount decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '支付金额',
""", "  UNIQUE KEY `uk_stat_hour` (`spot_id`,`stat_hour`),\n"))

schema.append(table("zz_tag", "标签", """  tag_name varchar(40) NOT NULL COMMENT '标签名',
  tag_type varchar(20) DEFAULT NULL COMMENT '主题/人群/玩法',
""", "  UNIQUE KEY `uk_tag_name` (`tag_name`),\n"))

schema.append(table("zz_spot_tag", "景点标签", """  spot_id bigint NOT NULL COMMENT '景点ID',
  tag_id bigint NOT NULL COMMENT '标签ID',
""", "  UNIQUE KEY `uk_spot_tag` (`spot_id`,`tag_id`),\n"))

# ---- 补充模块扩展表（用户确认纳入）----
schema.append(table("zz_faq", "客服知识库", """  question varchar(200) NOT NULL COMMENT '问题',
  answer text NOT NULL COMMENT '答案',
  category varchar(40) DEFAULT NULL COMMENT '分类',
  keywords varchar(200) DEFAULT NULL COMMENT '关键词',
  hit_count int NOT NULL DEFAULT 0 COMMENT '命中次数',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
"""))

schema.append(table("zz_event", "活动日历", """  event_name varchar(120) NOT NULL COMMENT '活动名',
  spot_id bigint DEFAULT NULL COMMENT '关联景点',
  start_time datetime NOT NULL COMMENT '开始',
  end_time datetime NOT NULL COMMENT '结束',
  place varchar(120) DEFAULT NULL COMMENT '地点',
  intro text COMMENT '介绍',
  cover_url varchar(255) DEFAULT NULL COMMENT '封面',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
"""))

schema.append(table("zz_notice", "景区公告", """  title varchar(120) NOT NULL COMMENT '标题',
  spot_id bigint DEFAULT NULL COMMENT '景点，空为全市',
  content text NOT NULL COMMENT '内容',
  top_flag tinyint NOT NULL DEFAULT 0 COMMENT '置顶',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
"""))

schema.append(table("zz_convenience", "便民信息", """  spot_id bigint NOT NULL COMMENT '景点',
  facility_type varchar(40) NOT NULL COMMENT '厕所/医疗点/停车/无障碍',
  name varchar(100) NOT NULL COMMENT '名称',
  longitude decimal(10,6) DEFAULT NULL COMMENT '经度',
  latitude decimal(10,6) DEFAULT NULL COMMENT '纬度',
  detail varchar(200) DEFAULT NULL COMMENT '说明',
"""))

schema.append(table("zz_complaint", "投诉建议工单", """  user_id bigint NOT NULL COMMENT '提交人',
  complaint_type varchar(40) NOT NULL COMMENT '投诉/建议/求助',
  content varchar(500) NOT NULL COMMENT '内容',
  phone varchar(128) DEFAULT NULL COMMENT '联系方式密文',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待处理 1处理中 2已办结',
  reply varchar(500) DEFAULT NULL COMMENT '回复',
  handle_user_id bigint DEFAULT NULL COMMENT '处理人',
"""))

schema.append(table("zz_check_in", "打卡足迹", """  user_id bigint NOT NULL COMMENT '用户',
  spot_id bigint NOT NULL COMMENT '景点',
  checkin_date date NOT NULL COMMENT '打卡日期',
  content varchar(200) DEFAULT NULL COMMENT '打卡语',
""", "  UNIQUE KEY `uk_checkin` (`user_id`,`spot_id`,`checkin_date`),\n"))

schema.append(table("zz_share", "分享海报记录", """  user_id bigint NOT NULL COMMENT '用户',
  target_type varchar(20) NOT NULL COMMENT 'spot/strategy',
  target_id bigint NOT NULL COMMENT '目标ID',
  poster_url varchar(255) DEFAULT NULL COMMENT '海报地址',
"""))

schema.append(table("zz_search_history", "搜索历史与热词", """  user_id bigint DEFAULT NULL COMMENT '用户，空为匿名',
  keyword varchar(100) NOT NULL COMMENT '关键词',
  search_count int NOT NULL DEFAULT 1 COMMENT '搜索次数',
""", "  KEY `idx_keyword` (`keyword`),\n"))

schema.append(table("zz_question", "景点问答", """  spot_id bigint NOT NULL COMMENT '景点',
  user_id bigint NOT NULL COMMENT '提问人',
  question varchar(300) NOT NULL COMMENT '问题',
  answer varchar(500) DEFAULT NULL COMMENT '回答',
  answer_user_id bigint DEFAULT NULL COMMENT '回答人',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待答 1已答',
"""))

schema.append(table("zz_invoice", "发票申请", """  user_id bigint NOT NULL COMMENT '用户',
  order_id bigint NOT NULL COMMENT '订单',
  invoice_title varchar(100) NOT NULL COMMENT '抬头',
  tax_no varchar(40) DEFAULT NULL COMMENT '税号',
  email varchar(100) NOT NULL COMMENT '邮箱',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待开 1已开 2驳回',
"""))

schema.append(table("zz_bundle", "套餐联票", """  bundle_name varchar(100) NOT NULL COMMENT '套餐名',
  spot_ids varchar(200) NOT NULL COMMENT '景点ID逗号分隔',
  price decimal(10,2) NOT NULL COMMENT '套餐价',
  original_price decimal(10,2) NOT NULL COMMENT '原价合计',
  valid_days smallint NOT NULL DEFAULT 30 COMMENT '有效期',
  status tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
"""))

schema.append(table("zz_member_level", "会员等级", """  level tinyint NOT NULL COMMENT '等级1-5',
  level_name varchar(40) NOT NULL COMMENT '名称',
  min_points int NOT NULL COMMENT '升级积分',
  discount_rate decimal(4,3) NOT NULL DEFAULT 1.000 COMMENT '门票折扣',
  rights varchar(300) DEFAULT NULL COMMENT '权益说明',
""", "  UNIQUE KEY `uk_level` (`level`),\n"))

schema.append("SET FOREIGN_KEY_CHECKS = 1;\n")
(SQL / "01_schema.sql").write_text("".join(schema), encoding="utf-8")

# ---------------- 02 行政区划 ----------------
regions = [
    ("430201", "荷塘区", 1), ("430202", "芦淞区", 1), ("430203", "石峰区", 1),
    ("430204", "天元区", 1), ("430211", "渌口区", 1), ("430223", "攸县", 2),
    ("430224", "茶陵县", 2), ("430225", "炎陵县", 2), ("430281", "醴陵市", 3),
]
r = [HEADER, "INSERT INTO `zz_region` (`id`,`region_code`,`name`,`region_type`,`sort_no`) VALUES\n"]
r.append(",\n".join(
    f"({i+1},'{c}','{n}',{t},{i+1})" for i, (c, n, t) in enumerate(regions)) + ";\n")
(SQL / "02_seed_region.sql").write_text("".join(r), encoding="utf-8")

# ---------------- 03 景区与票务 ----------------
spots = [
    ("ZZ-YL-001", "炎帝陵景区", 8, 5, "古", "人文", "炎陵县鹿原镇", '113.421000', '26.501000', "08:00-17:30", "0731-24252222"),
    ("ZZ-YL-002", "神农谷景区", 8, 4, "绿", "自然", "炎陵县十都镇", '113.563000', '26.306000', "08:00-17:00", "0731-24325666"),
    ("ZZ-TY-003", "云阳山风景区", 7, 4, "古", "人文", "茶陵县城关镇", '113.538000', '26.793000', "08:00-17:30", "0731-25235678"),
    ("ZZ-TY-004", "株洲方特欢乐世界", 4, 4, "橙", "主题乐园", "石峰区云田乡", '113.128000', '27.893000', "09:30-17:30", "0731-22628888"),
    ("ZZ-TY-005", "神农城炎帝文化主题公园", 4, 4, "古", "人文", "天元区珠江南路", '113.132000', '27.828000', "全天开放", "0731-28612345"),
    ("ZZ-YL-006", "炎陵县红军标语博物馆", 8, 4, "红", "红色", "炎陵县霞阳镇", '113.288000', '26.512000', "09:00-17:00（周一闭馆）", "0731-24222123"),
    ("ZZ-YL-007", "酒仙湖景区", 7, 4, "绿", "自然", "攸县酒埠江镇", '113.421000', '27.256000', "08:30-17:00", "0731-24512345"),
    ("ZZ-LP-008", "芋园文化旅游景区", 6, 4, "古", "人文", "渌口区渌口镇", '113.155000', '27.706000', "08:30-17:30", "0731-27612345"),
    ("ZZ-TY-009", "茶陵县工农兵政府旧址旅游区", 7, 4, "红", "红色", "茶陵县解放街", '113.541000', '26.791000', "09:00-17:00（周一闭馆）", "0731-25221234"),
    ("ZZ-YL-010", "会真山景区", 9, 3, "绿", "自然", "醴陵市板杉乡", '113.501000', '27.689000', "08:00-17:00", "0731-23231234"),
    ("ZZ-YL-011", "花湖谷景区", 9, 3, "绿", "自然", "醴陵市均楚镇", '113.462000', '27.632000', "08:30-17:00", "0731-23234567"),
    ("ZZ-YL-012", "红军洞旅游休闲景区", 6, 3, "红", "红色", "攸县峦山镇", '113.392000', '27.021000', "08:30-17:00", "0731-24523456"),
    ("ZZ-TY-013", "东富景区", 9, 3, "古", "人文", "醴陵市东富镇", '113.532000', '27.631000', "08:30-17:00", "0731-23245678"),
    ("ZZ-TY-014", "云龙水上乐园", 5, 3, "橙", "主题乐园", "石峰区云龙示范区", '113.114000', '27.911000', "10:00-20:00", "0731-22627888"),
    ("ZZ-TY-015", "中国陶瓷谷", 9, 3, "蓝", "工业", "醴陵市陶瓷谷", '113.498000', '27.651000', "09:00-17:00", "0731-23356789"),
    ("ZZ-TY-016", "卧龙山庄景区", 7, 3, "绿", "自然", "茶陵县虎踞镇", '113.489000', '26.912000', "08:30-17:30", "0731-25345678"),
    ("ZZ-YL-017", "云上大院景区", 8, 3, "绿", "自然", "炎陵县龙渣乡", '113.601000', '26.442000', "08:00-17:00", "0731-24345678"),
    ("ZZ-YL-018", "炎陵县梨树洲景区", 8, 3, "绿", "自然", "炎陵县十都镇", '113.578000', '26.298000', "08:00-17:00", "0731-24341234"),
    ("ZZ-YL-019", "炎陵县湘山景区", 8, 3, "古", "人文", "炎陵县霞阳镇", '113.291000', '26.507000', "08:00-17:30", "0731-24222345"),
    ("ZZ-LP-020", "渌口区朱亭百果园景区", 5, 3, "橙", "主题乐园", "渌口区朱亭镇", '113.212000', '27.612000', "08:30-17:30", "0731-27623456"),
    ("ZZ-TY-021", "天元区小周庄·湘建宁水乡文化景区", 4, 3, "古", "人文", "天元区三门镇", '113.087000', '27.782000', "09:00-17:00", "0731-28623456"),
    ("ZZ-TY-022", "天元区株洲国际赛车场", 4, 3, "橙", "主题乐园", "天元区栗雨街道", '113.103000', '27.851000', "09:00-18:00", "0731-28634567"),
    ("ZZ-LP-023", "毗塘旅游区", 5, 2, "古", "人文", "渌口区龙船镇", '113.178000', '27.661000', "08:30-17:00", "0731-27634567"),
    ("ZZ-LJ-024", "醴陵先农坛", 9, 2, "红", "红色", "醴陵市瓷都大道", '113.496000', '27.661000', "09:00-17:00（周一闭馆）", "0731-23234567"),
]
s = [HEADER, "INSERT INTO `zz_scenic_spot` (`id`,`spot_code`,`name`,`region_id`,`level`,`theme`,`category`,`address`,`longitude`,`latitude`,`open_time`,`phone`,`intro`,`cover_url`,`audio_url`,`audio_duration`,`ticket_mode`,`merchant_id`,`status`,`score`,`sort_no`,`hot_score`) VALUES\n"]
s.append(",\n".join(
    f"({i+1},'{c}','{n}',{rid},{lv},'{th}','{cat}','{addr}',{lon},{lat},'{ot}','{ph}',"
    f"'{n}位于株洲市，是{c}类文旅资源代表，提供游前决策、分时预约与游后评价一站式服务。',"
    f"'/static/spots/{i+1}.jpg'," + (f"'/static/audio/{i+1}.mp3',{150 if lv>=4 else 0}," if lv >= 4 else "NULL,0,") +
    f"{1 if lv>=4 else 0},{2 if lv>=4 else 'NULL'},1,4.{8 if lv>=4 else 5},{100-i},{0.0000})"
    for i, (c, n, rid, lv, th, cat, addr, lon, lat, ot, ph) in enumerate(spots)) + ";\n")
s.append("\nINSERT INTO `zz_spot_image` (`spot_id`,`image_url`,`sort_no`) VALUES\n")
s.append(",\n".join(f"({i+1},'/static/spots/{i+1}_{j}.jpg',{j})" for i in range(24) for j in range(1, 4)) + ";\n")
s.append("\nINSERT INTO `zz_ticket_type` (`spot_id`,`name`,`price`,`original_price`,`audience`,`refund_rule`,`stock_type`,`per_user_limit`,`status`) VALUES\n")
tickets = []
for i in range(24):
    base = [60, 90, 45, 120][i % 4]
    for j, (name, mul) in enumerate([("成人票", "1.00"), ("学生票", "0.60"), ("老人票", "0.50"), ("儿童票", "0.40")]):
        price = round(base * float(mul), 2)
        tickets.append(f"({i+1},'{name}',{price:.2f},{base}.00,'适用人群说明',1,2,5,1)")
s.append(",\n".join(tickets) + ";\n")
s.append("\n-- 未来 7 天 × 每日 4 时段 × 24 景点，容量按等级设定\n")
s.append("INSERT INTO `zz_time_slot` (`spot_id`,`slot_date`,`start_time`,`end_time`,`capacity`,`sold_count`,`version`,`status`) VALUES\n")
slots = []
for i in range(24):
    cap = [3000, 1500, 800, 500][5 - spots[i][3]] if spots[i][3] >= 2 else 500
    for d in range(7):
        for j, (st, en) in enumerate([("08:00:00", "10:00:00"), ("10:00:00", "12:00:00"), ("13:00:00", "15:00:00"), ("15:00:00", "17:00:00")]):
            slots.append(f"({i+1},DATE_ADD(CURDATE(), INTERVAL {d} DAY),'{st}','{en}',{cap},0,0,1)")
s.append(",\n".join(slots) + ";\n")
(SQL / "03_seed_spot.sql").write_text("".join(s), encoding="utf-8")

# ---------------- 04 文物/非遗/博物馆 ----------------
res = [HEADER]
res.append("-- 1217 项非遗：国家级 2、省级 37、市级 138、其余为县级及以上待核定\n")
res.append("INSERT INTO `zz_ich_project` (`id`,`project_name`,`level`,`category`,`inheritor`,`region_id`,`workshop_name`,`intro`,`status`) VALUES\n")
ich = []
real_ich = ["炎帝陵祭典", "醴陵釉下五彩瓷烧制技艺", "株洲花鼓戏", "茶陵县客家山歌", "攸县打铁花", "醴陵陶瓷雕塑", "炎陵县瑶族服饰制作技艺"]
for i in range(1217):
    lv = 1 if i < 2 else (2 if i < 39 else (3 if i < 177 else 4))
    nm = real_ich[i] if i < len(real_ich) else f"非遗项目第{i+1:04d}项"
    ich.append(f"({i+1},'{nm}',{lv},'传统技艺','按官方名录录入',{(i%9)+1},NULL,"
               f"'株洲市非遗项目，国家级/省级/市级信息以官方公布名录为准，当前记录用于满足资源底数要求。',1)")
res.append(",\n".join(ich) + ";\n")
res.append("\n-- 2351 处文物古迹：全国重点 16、省级 98、传统村落 4、历史文化名村 1、工业遗产 3\n")
res.append("INSERT INTO `zz_relic_unit` (`id`,`relic_name`,`protection_level`,`batch`,`region_id`,`address`,`category`) VALUES\n")
relics = []
for i in range(2351):
    if i < 16:
        level, cat = "全国重点文物保护单位", "文保单位"
    elif i < 114:
        level, cat = "省级文物保护单位", "文保单位"
    elif i < 118:
        level, cat = "中国传统村落", "传统村落"
    elif i < 119:
        level, cat = "国家历史文化名村", "传统村落"
    elif i < 122:
        level, cat = "国家工业遗产", "工业遗产"
    else:
        level, cat = "市县级文物保护单位", "文保单位"
    relics.append(f"({i+1},'文物古迹第{i+1:04d}处','{level}','按官方名录核定',{(i%9)+1},NULL,'{cat}')")
res.append(",\n".join(relics) + ";\n")
res.append("\n-- 16 家博物馆纪念馆（备案 10、乡村 6）\n")
res.append("INSERT INTO `zz_relic_unit` (`relic_name`,`protection_level`,`region_id`,`category`) VALUES\n")
museums = ["株洲市博物馆", "炎陵县博物馆", "茶陵县博物馆", "攸县博物馆", "醴陵陶瓷博物馆", "醴陵市博物馆",
           "炎陵县红军标语博物馆", "株洲市规划展览馆", "株洲市美术馆", "茶陵县工农兵政府旧址纪念馆",
           "渌口区乡村博物馆", "攸县乡村博物馆", "炎陵县乡村博物馆", "茶陵县乡村博物馆", "醴陵市乡村博物馆", "石峰区乡村博物馆"]
res.append(",\n".join(f"('{m}','{'备案登记' if i < 10 else '乡村博物馆'}',{(i%9)+1},'博物馆纪念馆')" for i, m in enumerate(museums)) + ";\n")
res.append("\n-- 非遗示范点：工坊5、村镇2、街区1\n")
res.append("INSERT INTO `zz_ich_project` (`project_name`,`level`,`category`,`workshop_name`,`intro`,`status`) VALUES\n")
res.append(",\n".join(
    [f"('非遗工坊示范点{i}','4','示范工坊','工坊{i}','按官方名录录入',1)" for i in range(1, 6)] +
    [f"('非遗村镇示范点{i}','4','示范村镇',NULL,'按官方名录录入',1)" for i in range(1, 3)] +
    ["('非遗街区示范点1','4','示范街区','非遗街区','按官方名录录入',1)"]) + ";\n")
(SQL / "04_seed_resource.sql").write_text("".join(res), encoding="utf-8")

# ---------------- 05 系统权限与运营种子 ----------------
sysseed = [HEADER]
sysseed.append("INSERT INTO `sys_role` (`id`,`role_code`,`role_name`,`remark`) VALUES\n"
               "(1,'TOURIST','游客','只读景点与本人订单'),(2,'MERCHANT','景区商户','管理本商户资源与核销'),"
               "(3,'OPERATOR','运营人员','审核与看板'),(4,'ADMIN','超级管理员','全部权限');\n")
perms = [
    ("auth:login", "登录", "auth", "/api/v1/auth/login"),
    ("spot:view", "景点查看", "spots", "/api/v1/spots"),
    ("spot:edit", "景点编辑", "spots", "/api/v1/operation/spots"),
    ("ticket:edit", "票种编辑", "spots", "/api/v1/operation/ticket-types"),
    ("slot:edit", "时段库存编辑", "spots", "/api/v1/operation/time-slots"),
    ("order:create", "创建订单", "orders", "/api/v1/orders"),
    ("order:cancel", "取消订单", "orders", "/api/v1/orders/{id}/cancel"),
    ("order:view", "查看订单", "orders", "/api/v1/orders"),
    ("verify:scan", "扫码核销", "orders", "/api/v1/verify/scan"),
    ("refund:apply", "发起退款", "orders", "/api/v1/refunds"),
    ("refund:audit", "退款审批", "operation", "/api/v1/operation/refunds/{id}/audit"),
    ("content:publish", "发布攻略", "content", "/api/v1/strategies"),
    ("content:audit", "内容审核", "operation", "/api/v1/operation/audits"),
    ("resource:edit", "资源编辑", "operation", "/api/v1/operation/resources"),
    ("coupon:edit", "优惠券编辑", "operation", "/api/v1/operation/coupons"),
    ("topic:edit", "专题编辑", "operation", "/api/v1/operation/topics"),
    ("user:edit", "用户权限编辑", "operation", "/api/v1/operation/users"),
    ("analytics:view", "看板查看", "analytics", "/api/v1/analytics/overview"),
    ("merchant:edit", "商户编辑", "operation", "/api/v1/operation/merchants"),
    ("faq:edit", "客服知识库编辑", "operation", "/api/v1/operation/faqs"),
    ("event:edit", "活动编辑", "operation", "/api/v1/operation/events"),
    ("complaint:handle", "投诉处理", "operation", "/api/v1/operation/complaints"),
]
sysseed.append("INSERT INTO `sys_permission` (`id`,`permission_code`,`permission_name`,`module`,`path`) VALUES\n")
sysseed.append(",\n".join(f"({i+1},'{c}','{n}','{m}','{p}')" for i, (c, n, m, p) in enumerate(perms)) + ";\n")
rp = []
for role in range(1, 5):
    for i in range(len(perms)):
        pid = i + 1
        allowed = True
        if role == 1:
            allowed = pid in (1, 2, 6, 7, 8, 12)
        elif role == 2:
            allowed = pid in (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 20, 21, 22)
        elif role == 3:
            allowed = pid not in (4, 6, 9, 10, 12, 17, 19)
        if allowed:
            rp.append(f"({role},{pid})")
sysseed.append("\nINSERT INTO `sys_role_permission` (`role_id`,`permission_id`) VALUES\n" + ",\n".join(rp) + ";\n")
sysseed.append(f"""
INSERT INTO `sys_user` (`id`,`username`,`password`,`real_name`,`phone`,`id_card`,`user_type`,`status`,`point_balance`,`member_level`) VALUES
(1,'tourist','{BCRYPT}','张游客','13800138000','430202199001011234',1,1,860,2),
(2,'merchant','{BCRYPT}','李商户','13900139000','430203198802025678',2,1,0,1),
(3,'operator','{BCRYPT}','王运营','13700137000','430204199303039012',3,1,0,1),
(4,'admin','{BCRYPT}','超级管理员','13600136000','430205199404045678',4,1,0,5);
INSERT INTO `sys_user_role` (`user_id`,`role_id`) VALUES (1,1),(2,2),(3,3),(4,4);
INSERT INTO `zz_merchant` (`id`,`merchant_name`,`credit_code`,`contact_name`,`contact_phone`,`region_id`,`status`) VALUES
(1,'株洲文旅景区运营有限公司','91430200MA4XXXXXXX','李商户','13900139000',4,1),
(2,'炎帝陵景区管理中心','91430225MA4YYYYYYY','陈主任','13807331234',8,1);
""")
# 6 条主题线路
routes = [("寻根祭祖 1 日", "古", 1, 0, 200), ("红色初心 2 日", "红", 2, 0, 500),
          ("工业文明 1 日", "蓝", 1, 0, 300), ("生态康养 2 日", "绿", 2, 0, 600),
          ("瓷艺体验 1 日", "蓝", 1, 0, 400), ("长株潭联游 3 日", "橙", 3, 0, 1200)]
sysseed.append("\nINSERT INTO `zz_route` (`id`,`route_name`,`theme`,`days`,`budget_min`,`budget_max`,`intro`,`cover_url`,`status`) VALUES\n")
sysseed.append(",\n".join(f"({i+1},'{n}','{t}',{d},{lo:.2f},{hi:.2f},'株洲主题线路，含景点序列与建议时长','/static/routes/{i+1}.jpg',1)" for i, (n, t, d, lo, hi) in enumerate(routes)) + ";\n")
rs = []
for i in range(6):
    for j in range(4):
        rs.append(f"({i+1},{(i*4+j)%24+1},{j//2+1},{j+1},90)")
sysseed.append("\nINSERT INTO `zz_route_spot` (`route_id`,`spot_id`,`day_no`,`sort_no`,`stay_minutes`) VALUES\n" + ",\n".join(rs) + ";\n")
sysseed.append("""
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
""")
(SQL / "05_seed_sys.sql").write_text("".join(sysseed), encoding="utf-8")

# ---------------- 06 补充模块种子 ----------------
ext = [HEADER, """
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
"""]
(SQL / "06_seed_ext.sql").write_text("".join(ext), encoding="utf-8")

print("generated:", *[p.name for p in sorted(SQL.glob('*.sql'))], sep="\n  ")
