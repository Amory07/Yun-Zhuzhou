# 云-株洲 · 文旅一体化服务平台

基于《基于 SpringBoot 的"云-株洲"文旅平台系统设计与实现》提示词实现的完整可运行系统。
工作区原有原型项目 `G:/GitHub/JourneyMap/backend` 与 `frontend` 未被覆盖，本系统独立放在 `yun-zhuzhou/`。

## 1. 本地环境核对与兼容适配

| 项目 | 文档要求 | 本机实际 | 处理 |
|---|---|---|---|
| JDK | 17（LTS） | Oracle JDK 17.0.12 | 一致，全部 `jakarta.*` 命名空间 |
| IDEA | 可导入运行 | IntelliJ IDEA 2024.1.2 + 内置 Maven 3.9.6 | 直接导入 `backend/pom.xml` |
| Spring Boot | 3.2.5 | Maven 中央仓库可解析 | 强制版本不变 |
| MySQL Server | 8.0.36 | 8.3.0 | 兼容；SQL 使用通用 8.0 语法 |
| MySQL 驱动 | 未强制 | `mysql-connector-j` 8.0.36 在中央仓库不存在 | 适配为 8.3.0，连接 8.0.36/8.3 均验证通过 |
| MyBatis-Plus | 3.5.7 | 3.5.7 | 版本不变；覆盖 `mybatis-spring` 3.0.4 修复与 Spring Framework 6.1 的启动冲突 |
| Redis | 7.2.4 | 5.0.14（已设密码） | Lua、Redisson 3.27.2、ZSET 均验证可用 |
| RabbitMQ / ES / MinIO | 强制 | 未安装，Docker 也不可用 | 按用户确认采用兼容适配层：Spring 事件 + Redis 延时队列；MySQL LIKE + Redis 缓存；本地文件存储。保留配置开关，装齐中间件后可切换，功能不变 |
| 前端游客端 | uni-app | 无 HBuilderX / 微信开发者工具 | 按用户确认改为 Vue 3 + Vite H5 响应式 |
| 支付 | 沙箱 | 无商户密钥 | 按用户确认为内置沙箱模拟，走完整验签/状态机/幂等/积分流程，无真实资金划转 |

## 2. 目录结构

```
yun-zhuzhou/
├── backend/                       Maven 多模块后端
│   ├── yz-common/                 统一响应体、异常、加密、工具类
│   ├── yz-security/               JWT 双令牌、Redis 黑名单、RBAC
│   ├── yz-domain/                 51 个实体 + Mapper + DTO/VO/枚举
│   ├── yz-service/                六大业务域 + 适配层 + 业务算法
│   ├── yz-web/                    Controller + 全局异常 + 启动类
│   └── yz-job/                    关单、热度重算、日统计定时任务
├── frontend/admin/                Vue3 运营/商户/看板后台
├── frontend/app/                  Vue3 H5 游客端
├── sql/                           6 个可直接执行的初始化脚本
├── docker/                        docker-compose.yml + nginx.conf
├── docs/                          接口文档、对照表、测试记录、验收记录
└── tools/                         SQL/实体生成脚本
```

## 3. 数据库初始化

本机 MySQL 已创建 `yun_zhuzhou` 库并导入全部脚本。干净环境执行：

```bash
mysql -uroot -p -e "CREATE DATABASE yun_zhuzhou CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
for f in sql/0*.sql; do mysql -uroot -p yun_zhuzhou < "$f"; done
```

脚本按顺序：`01_schema.sql`（37 张强制核心表 + 14 张补充模块扩展表）、`02_seed_region.sql`（9 条行政区划）、`03_seed_spot.sql`（24 个 A 级景区 + 票种 + 672 个时段）、`04_seed_resource.sql`（1217 项非遗 + 8 个示范点、2351 处文物 + 16 家博物馆）、`05_seed_sys.sql`（角色权限、账号、6 条线路、专题券积分攻略）、`06_seed_ext.sql`（补充模块数据）、`07_seed_tourism.sql`（24 个景点本地图片、1—6 日路线、24 个非遗项目与 6 个文创商品）、`08_seed_events.sql`（厂 BA / 湘超活动、票种与活动订单表）。

> 注：文档明确要求"3A/2A 景区官方名录、各景区真实门市价、非遗完整清单按官方名录录入，不在提示词内凭空生成"。24 个景区名称取自株洲市政府门户网站公开名录；1217 项非遗与 2351 处文物为满足资源底数要求的计数记录，具体名称字段标记为"按官方名录录入/核定"，上线前需用官方数据替换。

## 4. 在 IDEA 中运行

1. 打开 IDEA → `File > Open` → 选择 `yun-zhuzhou/backend/pom.xml`，等待 Maven 依赖下载完成。
2. 运行配置 `YunZhuzhouApplication`，在 **Modify options → Environment variables**（环境变量输入框）中设置下面 4 项（**不要填到 Active profiles 或 VM options 里**）：

```
DB_URL=jdbc:mysql://localhost:3306/yun_zhuzhou?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
DB_USERNAME=root
DB_PASSWORD=<本机 MySQL 密码>
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=<本机 Redis 密码>
YZ_JWT_SECRET=<至少 32 字符的随机密钥>
YZ_CRYPTO_KEY=<32 字节 AES 密钥>
# 可选：历史密钥（逗号分隔）。更换加密密钥后，旧数据靠它解密，避免 500；新数据仍用上面的主密钥
# YZ_CRYPTO_KEY_LEGACY=<旧密钥>
YZ_STORAGE_DIR=backend/yz-web/uploads
```

   > 图片默认从 `backend/yz-web/uploads` 读取；若改过工作目录，请把 `YZ_STORAGE_DIR` 指向该目录。

   > 常见错误：日志出现 `The following 1 profile is active: "DB_PASSWORD=..."` 说明填到了 **Active profiles**，环境变量没有生效；出现 `Port 8082 was already in use` 说明本机还有另一个后端实例，先结束对应 java 进程。

3. 启动后访问：
   - 后端 API：`http://localhost:8082/api/v1`
   - 接口文档：`http://localhost:8082/doc.html`
   - 健康检查：`http://localhost:8082/actuator/health`

   > 构建级别：本机 Maven 的 `settings.xml` 若设置了 `maven.compiler.release=8`，会把 javac 降到 Java 8 API，`List.of()` 等会报"找不到符号"。`backend/pom.xml` 已在 `maven-compiler-plugin` 中显式固定 `<release>17</release>`，命令行 Maven 与 IDEA 均可正常编译。

### 命令行构建与重启

不依赖 IDEA 也可打包运行（当前 8082 即由此方式启动）：

```bash
cd yun-zhuzhou/backend
mvn -DskipTests clean package          # 产出 yz-web/target/yz-web-1.0.0.jar（约 70 MB）
cd ..
DB_PASSWORD=<本机 MySQL 密码> REDIS_PASSWORD=<本机 Redis 密码> \
YZ_JWT_SECRET=<与 IDEA 一致的 JWT 密钥> \
YZ_CRYPTO_KEY=<与 IDEA 一致的 AES 密钥> \
java -jar backend/yz-web/target/yz-web-1.0.0.jar --server.port=8082
```

> **修改 Java 源码后必须重启进程**（或在 IDEA 中重新 Run `YunZhuzhouApplication`），旧进程仍加载旧 class，接口行为不会变化。若 8082 已被命令行实例占用，先结束该 java 进程再在 IDEA 中启动，避免 `Port 8082 was already in use`。

> 密钥一致性：命令行与 IDEA 的 `YZ_CRYPTO_KEY` 必须一致（配置值末尾的空格会被 `CryptoUtil` 自动 trim）。更换密钥时把旧值填入 `YZ_CRYPTO_KEY_LEGACY`（逗号分隔），历史订单密文仍可解密。

## 5. 前端运行

```bash
cd frontend/admin && npm install && npm run dev   # http://127.0.0.1:5180
cd frontend/app  && npm install && npm run dev    # http://127.0.0.1:5181
```

两个 Vite 开发服务器均已配置 `/api` 代理，默认指向 `localhost:8086`（与 `backend/yz-web/src/main/resources/application.yml` 中 IDEA 直接 Run `YunZhuzhouApplication` 的端口一致）。

> **端口约定**：IDEA 直接启动后端读 `application.yml`，端口为 **8086**；命令行 jar 方式可用 `--server.port=8082` 覆盖。两种方式并存时，前端需指向实际端口：
> - 默认（IDEA / 8086）：直接 `npm run dev`
> - 若后端跑在 8082：启动时设 `VITE_PROXY_TARGET=http://localhost:8082`（如 `VITE_PROXY_TARGET=http://localhost:8082 npm run dev`）
>
> **只启动后端不等于能访问网页**：网页由前端 Vite 开发服务器（5180 / 5181）提供，后端 8086 只是 API。若 IDEA 启动后端后打不开网页，确认前端 dev server 也已启动。

演示账号（密码均为 `123456`）：`tourist` 游客、`merchant` 景区商户、`operator` 运营人员、`admin` 超级管理员。

## 6. UI 设计

全系统采用强液态玻璃风格，游客端与后台均按 16:9 桌面画布（基准 1600×900，兼容 1366×768）重排；游客端顶部导航支持中文 / English 即时切换（持久化 + `?lang=en` 直达）。设计 token、原型资产整合清单、降级策略与截图见 `docs/UI设计说明.md`。

## 7. 已实现能力

- 游客端：注册（用户名 / 密码 / 确认密码 / 手机号）、登录、首页聚合、五维检索、景点详情、分时预约、沙箱支付与电子票二维码、主题线路、行程规划、攻略社区、非遗文创、语音讲解降级、个人中心、积分与优惠券。
- 商户端：景区资料维护、票种价格、时段库存、扫码核销、退款发起、本商户订单与看板。
- 运营端：内容审核、资源库、商户资质、专题运营、优惠券与积分规则、用户权限、日志审计、站内信。
- 数据看板：实时客流、预约趋势、客源地分布、热度榜、消费转化漏斗。
- 补充模块（用户确认全量纳入）：智能客服 FAQ + 可编辑知识库、活动日历、景区公告、便民信息、投诉建议工单、打卡足迹、分享海报、搜索历史、景点问答、发票申请、套餐联票、会员等级。
- 内容：24 个景点真实照片（含模糊版）、1—6 日主题路线（吃住行与预算）、24 个国家级/省级/市级非遗项目与 6 个文创商品。图片版权与来源见 `docs/图片来源清单.md`。
- 特色赛事：株洲「厂 BA」篮球锦标赛与湘超联赛（株洲主场）的权威赛事介绍、高清无水印图片、票种余票与沙箱购票核销；游客端「赛事活动」入口与管理端「赛事活动」面板共用同一份活动数据。
- 业务规则：订单七态状态机、Redis Lua + 乐观锁防超卖、幂等键、热度分与混合推荐公式、积分抵扣上限、两级评论、AES-256-GCM 敏感字段加密与脱敏。

## 8. 已知限制

- 本地无 Docker/RabbitMQ/ES/MinIO，默认使用兼容适配层；严格按文档部署真实中间件时，用 `docker/docker-compose.yml` 并把 `yz.search.es-enabled`、`yz.storage.minio-enabled` 设为 true，同时接入 RabbitMQ 事件总线。
- 游客端为 Vue3 H5，未产出微信小程序包（用户确认方案）。
- 1217 项非遗、2351 处文物的明细名称待官方名录替换；部分图片/音频路径为静态占位资源，替换为真实 MinIO/本地文件即可。
- 沙箱支付不发起真实资金划转，符合文档负面清单。

## 9. 测试模式：表单自由填写

为便于联调与测试，全系统已取消表单字段的格式与必填校验，所有输入栏均可随意填写：

- **预约下单**：取票人、身份证号、手机号可为任意内容或留空；数量留空或非正数按 1 张处理。空证件不参与「同证同日同景点限 1 张」比对，可用同一测试数据反复提交。
- **注册**：用户名、密码、确认密码、手机号均为自由输入，两次密码不一致也可提交；留空时用户名以 `user<时间戳>` 兜底、密码按空串加密。
- **内容发布**：攻略标题、正文、配图数量不再限制长度；攻略审核与退款审核的驳回理由不再要求不少于 10 字。
- **其它接口**：`Dtos` 中全部 Bean Validation 注解已移除；若空值违反数据库约束，返回 `10001` 而非 500。

> 该模式面向本地测试。正式上线前应恢复实名信息与密码强度校验。

## 10. 管理端景点与资源库

景点管理、资源库与游客端共用 `zz_scenic_spot` 及非遗 / 文物 / 文创数据，24 个景点无需重复录入。此前管理端列表为空由两个前端问题造成，现已修复：

- 景点管理接口的查询字符串里已带 `?`，Axios 再次拼接 `params` 导致参数重复，改为只传 `/spots`。
- 资源库为自定义面板，切换面板时被通用 `load()` 跳过，现进入面板即调用 `loadResources()`。

管理端活动数据见「内容与资源 → 赛事活动」，可查看厂 BA / 湘超的封面、简介、票种余票与全部活动订单。
