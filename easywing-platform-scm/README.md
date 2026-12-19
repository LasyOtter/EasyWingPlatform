# EasyWing Platform SCM —— 全模块 API 骨架层

基于 EasyWingPlatform（Java 21 / Spring Boot 3.3 / MyBatis-Plus）重写 SCM 供应链管理系统。
本仓库是**广度优先的骨架层**：铺出全部模块的 Controller/Entity/Mapper/DTO 与建表脚本，
接口可连通、业务逻辑留桩，为后续逐域加深打地基。

## 一、目录结构

```
easywing-platform-scm/
├── pom.xml                    # 聚合 POM（parent = easywing-platform-parent）
├── scm-common/                # 公共库（所有服务依赖）
├── scm-system-service/        # 系统（SYS/USER/TIP + 规划扩展5~9）      :8100
├── scm-base-service/          # 基础资料（BASE/BI）                      :8110
├── scm-item-service/          # 商品（DS 商品域）✅ 已含纵切样板          :8120
├── scm-design-service/        # 设计（DS 设计/CST/EXT）                  :8130
├── scm-purchase-service/      # 采购（PO/PLN/VD）                        :8140
├── scm-inventory-service/     # 库存（MTR/WARN）                         :8150
├── scm-production-service/    # 生产履约（PDC）                          :8160
├── scm-finance-service/       # 财务（FNC/LOG）                          :8170
├── scm-sales-service/         # 销售扩展（规划扩展1~4）                  :8180
└── sql/scm-schema.sql         # MySQL 建表脚本（当前含 DS_ItemSkc）
```

九个逻辑微服务物理共享同一 MySQL 库 `scm`（对应文档单一 `SLLSKY_SCM` 库）。

## 二、scm-common 公共库

包 `com.easywing.platform.scm.common`：

| 类 | 说明 |
| --- | --- |
| `api.Result<T>` | `{code,message,data}` 统一包装；`code` 为 HTTP 风格整型（200 成功） |
| `api.PageResult<T>` | `{records,total}` 分页包装，`PageResult.of(Page)` |
| `api.PageQuery` | `{page,size,keyword}`，`toPage()` |
| `entity.ScmAuditBase` | 审计 + 扩展字段基类（CreateBy/CreateDate/ModifyBy/ModifyDate + Att1~6 + Remark） |
| `entity.ScmBaseEntity` | GUID 主键基类（`@TableId(value="Id", type=ASSIGN_UUID)`），约 40 张 GUID 表用 |
| `entity.ScmIntIdEntity` | INT 自增主键基类，SYS_Member/SYS_Role/BI_* 用 |
| `handler.ScmMetaObjectHandler` | 审计字段填充（替代平台蛇形 AuditMetaObjectHandler） |
| `exception.ScmExceptionHandler` | `@Order(HIGHEST_PRECEDENCE)`，覆盖平台 RFC 9457，统一返回 `Result` |
| `constant.ScmErrorCode` | 200/400/401/403/404/409/422/500 |
| `constant.ScmStatus` | DRAFT/PENDING/APPROVED/REJECTED/COMPLETED/CANCELLED |
| `config.ScmSecurityConfig` | 骨架期「全部放行」过滤器链（`easywing.security.enabled=false` 时生效） |

## 三、关键集成点（已核实）

- **Mapper 扫描**：平台默认 `@MapperScan("com.**.mapper")`；各服务 yaml 显式设
  `mybatis-plus.mapper-scan: com.easywing.platform.scm.<domain>.mapper`。
- **审计字段冲突**：各服务设 `easywing.data.audit-enabled: false` 关闭平台蛇形
  `AuditMetaObjectHandler`，改由 `ScmMetaObjectHandler` 填 PascalCase 字段。
- **异常处理**：平台 `GlobalExceptionHandler`（RFC 9457）以 `@Bean` 无条件注册；
  以 `@Order(HIGHEST_PRECEDENCE)` 的 `ScmExceptionHandler` 压过它。
- **安全**：`easywing.security.enabled: false` 关闭平台 JWT，`ScmSecurityConfig`
  提供最高优先级「全部放行」链覆盖 Spring Boot 默认安全链。
- **列名**：保留文档 PascalCase 列名，实体字段逐列 `@TableField("PascalCase")`。

## 四、实体生成配方（新增一张表的标准动作）

以 `DS_ItemSkc` 为样板，每个完整定义的表重复以下 5 步：

1. **entity**：继承 `ScmBaseEntity`（GUID）或 `ScmIntIdEntity`（INT）；业务字段逐列
   `@TableField("列名")`，类型映射见下表。
2. **mapper**：`interface XxxMapper extends BaseMapper<Xxx> { @Mapper }`。
3. **service**：`interface XxxService extends IService<Xxx>` + `ServiceImpl`。
4. **controller**：严格按 API 文档路径，返回 `Result<T>` / `Result<PageResult<T>>`。
5. **DDL**：按类型映射写 `DROP TABLE` + `CREATE TABLE`（无外键）。

类型映射：

| SQL Server（文档） | MySQL | Java 实体 |
| --- | --- | --- |
| UNIQUEIDENTIFIER | CHAR(36) | String（ASSIGN_UUID） |
| NVARCHAR(n) | VARCHAR(n) | String |
| BIT | TINYINT(1) | Boolean |
| INT | INT | Integer |
| FLOAT | DOUBLE | Double |
| DATETIME | DATETIME | LocalDateTime |

## 五、当前进度与待补清单

已完成：
- ✅ 聚合 POM + 根 POM 登记 + scm-common 全部类。
- ✅ 9 个服务骨架（pom / 启动类 / application.yaml）。
- ✅ `scm-item-service` 纵切样板（`DS_ItemSkc` entity/mapper/service/controller + DDL）。

已完成（本批）：
- ✅ 全部 244 张有效表的 entity/mapper/service/controller（243 张自动生成 + `DS_ItemSkc` 纵切样板）。
- ✅ 完整 `sql/scm-schema.sql`（244 张表 DDL）。
- ✅ 全量编译通过（11 模块 BUILD SUCCESS）。

已完成（设计模块加深，`scm-design-service`）：
- ✅ Task 21 设计档案（编号唯一/必填/发布状态机）。
- ✅ Task 24 BOM 编制（头状态机：编制中→已提交→已生效/作废；行用量损耗校验 + 物料唯一；头行联动删除；`/boms/{id}/lines`）。
- ✅ Task 28 影响分析（`/boms/{id}/impact` 查询下游出库校验）。
- ✅ Task 33 样品管理（编号唯一/状态机：待制作→制作中→待评审→已完成）。
- ✅ Task 34 设计评审（设计师/开发评审结论必填）。
- ✅ Task 35 成本分析（`/boms/{id}/costs`、`/designs/{id}/costs`）。
- ✅ Task 36/37 发布与归档（归档/恢复 + 归档原因必填 + 已发布/已归档编辑删除保护）。
- ✅ Task 38 生产制造单（编号唯一/关联设计必填）。
- ✅ Task 39 试穿管理（试穿人员/合体度评价必填、人员唯一）。
- ✅ Task 22 款式管理（base-service：停用校验设计引用 Feign + 新建设计校验款式存在且启用 + 列表按款式过滤）。
- ✅ Task 23 设计版本（DS_DesignVersion 快照 + V1.0→V1.1→V2.0 版本递增 + 回滚）。
- ✅ Task 25 BOM 版本（DS_DevBomVersion + 新旧版本生效切换）。
- ✅ Task 26 BOM 复制（按比例缩放用量 + 目标设计已有 BOM 拒绝）。
- ✅ Task 27 BOM 变更（变更单状态机 + 审批通过自动新版本生效）。
- ✅ Task 29 审批管理（WorkflowController 桩 + 本地状态机，SYS_FlowConfig 流程编码映射待接）。
- ✅ Task 30 设计协同（DS_DesignCollaboration/DS_DesignTask + 成员/任务指派站内通知）。
- ✅ Task 31 文件中心（base-service：扩展名白名单 + 20MB 上限 + 同名新版本 + 逻辑删除 + 预览/下载）。
- ✅ Task 32 工艺管理（工序父子树 + 删除保护 + 工艺属性启停 + `/designs/{id}/processes`）。
- ✅ Task 40 商品属性（item-service：属性必填/编码唯一/启停 + `/items/{id}/props` 按分类关联 + 属性值同分组唯一）。

已完成（跨服务 Feign 全接入，2026-08-16）：
- ✅ 全 9 服务接入 OpenFeign（design/base/purchase/inventory/production/finance/sales 各加 `spring-cloud-starter-openfeign` + `@EnableFeignClients` + yaml `scm.services.*-url` + 客户端）。
- ✅ 跨服务联动落地：质检不合格自动退货、送货完成自动入库、合同签订校验供应商、门户 overview 三域聚合、Dashboard KPI 扇出 purchase/inventory/finance。
- ✅ 19 个 Feign 客户端加 `contextId` 解决同名冲突；scm-common 加 `spring-boot-starter-data-redis`（平台 web 切面方法签名引用 StringRedisTemplate，传递依赖）。

已完成（④ 运行时联调，2026-08-19）：
- ✅ 建库导 `sql/scm-schema.sql`（含 97 条 ALTER 补齐审计列）→ 启动 9 服务全 UP（8100-8180）。
- ✅ 新端点实测全过：Task 40 商品属性全链路（四道校验：同组重复值409/缺值400/重复关联409/停用属性禁关联403）、Task 22 款式类型（停用含 Feign 设计引用校验/编码唯一）、Task 32 工艺（`/designs/{id}/processes`）、Task 31 文件中心（扩展名白名单/同名新版本/逻辑删/预览下载）。
- ✅ Feign URL 一致性：运行时探测 45 个 Feign 目标 URL 全部命中真实路由（0 缺失），19 个客户端映射路径与目标控制器路由 100% 一致。
- ✅ 真实跨服务 Feign 调用：design↔base 双向验证通过（建设计校验款式存在、停用款式校验设计引用）。
- 🔧 联调期修复 4 个运行时 Bug：①`{id}` 写坏为乱码（10 处改回）；②实体审计列与 schema 不一致（information_schema 生成 97 条 ALTER 补齐 Att1-6/Remark/CreateBy 等）；③Jackson 对 `sXxx` 字段属性名小写化（17 实体 79 字段加 `@JsonProperty`）；④`band` 是 OGNL 按位与运算符关键字致 MyBatis `<if test="band != null">` 解析失败（→`bandName` + `@TableField("Band")` + `@JsonProperty("band")`）。

已完成（采购模块加深，`scm-purchase-service`）：
- ✅ Task 41 供应商档案（编码唯一/名称类别类型必填/启用停用状态机）。
- ✅ Task 42 供应商评级（有效期不重叠校验 + 评审通过回写供应商等级）。
- ✅ Task 44 采购申请（申请单号唯一/关联设计必填/明细数量校验）。
- ✅ Task 46 采购计划（成本下限≤标准价≤上限校验）。
- ✅ Task 50 采购订单（单号唯一/状态机：草稿→已确认→已完成/已关闭）。
- ✅ Task 51 收货管理（收货单号唯一/实收数量>0 且≤订单数量）。

已完成（库存模块加深，`scm-inventory-service`）：
- ✅ Task 54 仓库管理（编码唯一/名称必填/启用停用状态机）。
- ✅ Task 56 出库管理（出库单号唯一/明细数量>0）。
- ✅ Task 59 库存调拨（单号唯一/调出调入仓库必填且不同）。
- ✅ Task 61 库存盘点（盘点单号唯一/实盘数量非负）。
- ✅ Task 63 补货建议（安全库存非负）。

待补（收尾剩余）：
- ⏳ JWT 鉴权与页面/按钮/数据三级权限（用户已确认保持 `easywing.security.enabled=false` 全放行，暂不开启）。
- ⏳ **邮件 SMTP / OMS / POS 均为虚构占位配置**，接入真实系统时只改环境变量，代码无需改动：
  - 邮件：`SCM_MAIL_HOST/PORT/SSL/FROM/USERNAME/PASSWORD`
  - OMS：`SCM_INTEGRATION_OMS_URL`；POS：`SCM_INTEGRATION_POS_URL`
- ⏳ 基础资料 25 个控制器已全部纳入前端（20 个走通用字典配置 + 1 个主从字典 + 3 个只读日历/周期 + 1 个文件中心）。
- ⏳ 生产域 33 个控制器中已覆盖 6 类（入库退货、异常、裁剪单、送货、延期申请、物料质检），其余（事故单、加价申请、样品检验、预留入库、FOB、订单分配等）**暂缓**；按用户确认均在用，后续需逐个对照原系统 `.cshtml` 视图实现。
- ⚠️ **送检清单缺历史数据**：`MtrOutCheckRegMapper` 的 SQL 已可执行，新商品已可通过表单写入 `DsId/ColorId`；但**存量商品与 `PO_ProductHeader.OrderNum` 仍为空**，需回填后送检清单才有完整结果。
- ℹ️ `PDC_MtrOutCheck` 取值已按原系统 `SLLSKY_SCM/Areas/PDC/Views/MtrOutCheck/Reg.cshtml` 核实：`ToCheckStatus` 为中文两值「未送检/已送检」；`IngredientResult`/`PhResult`/`HchoResult` 为「合格/不合格」。

已完成（前端补全销售/生产/财务三域，2026-12-12）：
- ✅ **销售域**（3 页）：销售订单（全状态机 DRAFT→PENDING→APPROVED→ALLOCATED→SHIPPED→SIGNED→COMPLETED + 取消，明细独立 CRUD）、物流管理（物流单 + 轨迹子表 + 交承运商/标记异常）、售后管理（PENDING→PROCESSING→CLOSED，处理记录时间线）。
- ✅ **生产域**（2 页）：入库与退货（入库单/退货单双 Tab，退货 DRAFT→PENDING→OUTBOUNDED→COMPLETED）、生产异常（PENDING→PROCESSING→COMPLETED，已完成锁定）。
- ✅ **财务域**（1 页）：结算与集成（预付款 / 退货结算 / OMS-POS 调用日志含重试）。
- ✅ 新增 Vite 代理 `/scm/sales|production|finance`；`api/scm.ts` 补 9 组接口封装。
- ✅ 前端 SCM 页面由 11 个增至 **17 个**，路由与页面一一对应；`vite build` 通过。
- ✅ 过程中修正：订单明细原有实现误用「订单 update 携带 lines」，经核对 `SoHeader` 无 `lines` 字段，已改为调用明细独立端点 `/api/v1/order-lines`。

已完成（前端补全商品/基础资料两域，2026-12-12）：
- ✅ **基础资料**：采用**配表驱动的通用字典页**（`scm/base/dict.vue`），一处配置覆盖 13 个高频字典（颜色/尺码/款式类型/地区/销售类别/物料类型/订单类别/质量标准/样板类型/订单编号/物料计算单位/物料项目/洗水方式），按 Tab 切换；款式类型走独立启停端点（含设计引用校验），其余走通用更新。
- ✅ **商品**：商品管理页（`scm/item/items.vue`）——多条件查询（关键字/款号/状态/年份）、审核状态机 `DRAFT→PENDING→APPROVED/REJECTED`、上下架（下架会触发未完成销售订单校验）、商品属性抽屉（按分类关联属性值）。
- ✅ 新增代理 `/scm/base`(8110)、`/scm/item`(8120)；`baseDictApi`/`styleTypeApi`/`itemApi`/`itemSubApi` 已封装。
- ✅ 前端 SCM 页面 **19 个**（9 个域全覆盖）：bom / purchase / inventory / system / sales / production / finance / item / base；路由一一对应，`vite build` 通过。

已完成（前端补全基础资料长尾，2026-12-12）：
- ✅ 通用字典 `DICTS` 由 13 项扩至 **21 项**：新增洗水图标、洗水图标关联、物料编号、年度季节计划、年度季节增减、通用数据头、必填字段配置、必填字段关联（各含主键适配：`ComDataHeader` 用 `headId`，`OPMYearSeasonPlan` 用 INT `id`）。
- ✅ 新增 **日历与周期** 页（`base/calendar.vue`）：日历周 / 年度周 / 日期周期三张只读主数据，明确标注"无写操作端点"，仅提供查询分页——避免误配成可增删改。
- ✅ 新增 **文件中心** 页（`base/files.vue`）：按"上传登记"语义实现（提交元数据 + 业务关联，服务端做类型白名单/20MB 校验/同名同源自动新版本），支持预览、下载、版本历史、逻辑删除。
- ✅ 前端 SCM 页面 **21 个**、路由 21 条一一对应；`vite build` 通过。

已完成（通用数据字典主从维护，Task 8，2026-12-12）：
- ✅ **表结构澄清**：`BASE_ComDataHeader` 为单表（无父级外键），主从关系只能靠 `HeadCode` 建立——头 = `HeadCode` 为空的行，其 `Code` 为类型编码；明细 = `HeadCode` 指向该编码的行。字段备注为空，此约定已在服务注释中固化。
- ✅ **后端新增主从能力**（`ComDataHeaderService` 重写）：类型列表（含明细数量）、按编码查明细、类型 CRUD（编码唯一）、明细 CRUD（须归属同类型）；关键约束：
  - 类型**有明细时禁止删除**；
  - 类型**改编码自动同步明细 `HeadCode`**，避免主从断链；
  - 明细不允许跨类型更新；头记录不能走明细删除端点。
- ✅ 新增主从端点 `/types`、`/types/{code}/items`，原平铺 CRUD 保留兼容。
- ✅ 新增 `ComDataHeaderMasterDetailE2ETest`（8 用例）：创建/排序、编码唯一、孤儿明细拒绝、删除保护、改码同步、越权删除、归属校验、类型列表不含明细。
- ✅ 前端新增 `base/dict-master.vue` 左右分栏主从页（左类型含明细数量徽标、右明细列表）；通用字典 `DICTS` 中移除该平铺项，避免两处维护。
- ✅ 全量回归：**103 个用例全绿**；11 模块编译通过；测试零残留。

已完成（生产域补页，2026-12-12）：
- ✅ 新增 **生产主数据** 页（`production/production-data.vue`），Tab 切换 4 类业务：裁剪单（按尺码拆分）、送货（预留入库单实际送货数）、延期申请、物料出库校验。
- ✅ 抽出可复用组件 `production/components/CrudTable.vue`（配置驱动列表+表单），避免四套近似 CRUD 页重复实现；后续补生产域长尾只需加一段配置。
- ✅ 前端 SCM 路由页 **23 个**（另 1 个复用组件不计路由）；`vite build` 通过。
- ✅ 顺带修正 `MessageChannelServiceImpl` 过时注释（原写「EMAIL 尚未接入」，实际 SMTP 投递器已实现并测试）。

已完成（生产域字段与语义修正，2026-12-12）：
- ✅ **补齐缺失字段**（对照 DDL 逐字段核对）：裁剪单补 `Qty_FreeSize`（均码）/`Qty_Total`（合计）/`ActualCutDate`；送货补 `Qty_XS`/`Qty_XXXXL`/`Qty_XXXXXL`/`Qty_FreeSize`/`Qty_Total`/`TakeDeliveryDate`/`CreateFrom`。
- ✅ **物料质检独立页**（`production/mtr-out-checks.vue`）：原 CRUD 改为状态机流程——登记 → 送检（送检人/时间） → 收样 → 录入成分/酸碱/甲醛结果 → 出结论，补齐 `ToCheckStatus/ToCheckDate/ToCheckUser/ReceiveDate/IngredientResult/PhResult/HchoResult/OperateRemark`。
- ✅ **延期申请主从页**（`production/delay-applies.vue`）：头 + 明细（生产明细/SKC/新需求入库日/财务新入库日/延期原因/是否生效），后端提供 `/delay-applies/{id}/lines`。
- ✅ 生产主数据页精简为「裁剪单 / 送货」两 Tab；延期与质检移出。
- ✅ 前端 SCM 路由页 **25 个**；`vite build` 通过。

已完成（送检清单 SQL 移植 + 表结构补齐，2026-12-12）：
- ✅ 按原系统 `PDC/MtrOutCheck/Reg_Data` 的 SQL 逻辑移植「需检测物料-送检清单」：`MtrOutCheckRegMapper`（SQL Server→MySQL：`CONCAT`/`COALESCE`/`LIMIT OFFSET`）+ `MtrOutCheckRegController`（`GET /api/v1/mtr-out-check-regs`）。
- ✅ **发现并补齐 SCM 重写版遗漏的 8 个列**（原系统有、重写版缺失，导致移植 SQL 无法执行）：
  - `DS_ItemSkc.DsId`、`DS_ItemSkc.ColorId`（商品与设计/颜色绑定，送检推导第一跳）
  - `PO_ProductHeader.DsId`、`OrderNum`、`OrgId`、`OrganizationId`
  - `PO_ProductLine.HeadId`（明细→头关联，重写版只有 LineId）
  - `FNC_CostAccountHeader.AuditStatus`、`DS_DevBomHeader.AuditStatus`（成本/BOM 审批态过滤）
  - `V_MTR_MtrInfo.IsNeedOutCheck`（是否需外检标记）
- ✅ 同步实体字段（`ItemSkc.dsId/colorId`、`ProductHeader.orderNum/dsId/orgId/organizationId`）与 `sql/scm-schema.sql` 建表语句。
- ✅ 新增 `MtrOutCheckRegSqlTest`（4 用例，真实库执行）：**该测试是本次的关键手段**——SQL 逐列报错才暴露出上述 8 处缺列，仅靠编译无法发现。
- ✅ 全量回归：**107 个用例全绿**；11 模块编译通过。

已完成（商品表单：设计与颜色级联赋值，2026-12-12）：
- ✅ 按原系统 `DS/ItemSkc/Index.cshtml` 语义实现：`DsId`/`ColorId` 为**级联选择**（先定设计，再选该设计下开发 BOM 已配置的颜色），原系统为隐藏域由选择动作回填。
- ✅ 新增 `GET /api/v1/items/options/bom-colors?dsId=`（原 `GetCombobox_DsBomColor` 移植：`SELECT DISTINCT ColorId FROM DS_DevBomHeader WHERE DsId=?`，MySQL 版 JOIN `BASE_Color` 拼接名称，去掉自定义函数依赖）。
- ✅ `ItemSkcServiceImpl` 增加 `validateDesignColor`：两者须**同时维护或同时为空**；维护时颜色必须属于该设计的开发 BOM。save 与 update 均生效。
- ✅ 前端商品表单新增「设计ID + 颜色」级联控件（未填设计时颜色下拉禁用，改动设计自动清空并重载颜色）。
- ✅ 新增 `ItemSkcDesignColorE2ETest`（6 用例）：空值放行、单填一侧拒绝、颜色不属 BOM 拒绝、匹配放行并验证落库、更新时同样校验。
- ✅ 回归：商品三套测试 17 用例 + 送检 SQL 4 用例全绿；全量编译通过。

已完成（虚构配置补全 + OMS/POS 预留接口，2026-12-12）：
- ✅ **SMTP 虚构账号**：`scm.mail` 增加 `username/password` 占位（`scm-noreply@example-mail.com` / `PLACEHOLDER-AUTH-CODE`）；`EmailMessageSender` 账号与授权码改为「渠道优先 → yaml 兜底」，两者皆空时明确拒绝。
- ✅ **OMS/POS 预留接口**：
  - 新增 `OutboundConnector` 抽象（`call(system, method, payload)` → `CallResult`）与 `HttpOutboundConnector`（RestClient，连接 3s/读 15s；调用形态 `POST {url}/{method}`）。
  - 端点配置化：`scm.integration.oms.url` / `scm.integration.pos.url`，未配置时返回明确失败原因（不抛异常）。
  - `PUT /api/v1/integrations/{id}/retry`：从"仅受理"改为**真实重发**并回写 `IsSuccess`/`ReturnContent`。
  - `PUT /api/v1/integrations/sync/{id}/retry`：状态流转 `FAILED → SYNCING → SUCCESS/FAILED`，真实推送 `ToOmsContent` 并回写 `OmsReturnContent`。
- ✅ 新增 `HttpOutboundConnectorTest`（4 用例）：未配置端点、未知系统、URL 拼接、不可达端点错误转换。
- ✅ `EmailSenderTest` 扩至 9 用例（新增默认账号回落、无账号拒绝）。
- ✅ 全量回归：**95 个用例全绿**；11 模块编译通过；测试零残留。

已完成（行级引用拦截 + 工艺属性停用审批，2026-12-12）：
- ✅ **款式类型删除保护**：`StyleTypeServiceImpl.removeById` 补关联设计档案校验（复用已有 `DesignClient`，查 `DS_Design.StyleType1`）；无子类且无引用才可删。
- ✅ **商品删除三域引用拦截**：采购/库存/生产各新增 `GET /api/v1/item-skc-refs/count`；item 服务新增 3 个 Feign 客户端（purchase/inventory/production）并聚合校验，任一域有引用即拒绝删除并提示各域明细；**下游不可用时保守拒绝**。
  - 说明：`MTR_Inventory.MtrCodeId` 指向物料编码而非商品 SKC，故未纳入统计。
- ✅ **工艺属性停用审批**：停用须走 `SYS_FlowConfig` 流程 `TECH_ATTR_DISABLE`（已补种子），末级通过才真正 `IsEnabled=false`；启用无需审批直接生效；多级未完成时保持启用并返回待审批提示；新增 `POST /api/v1/tech-attrs/{id}/status`。
- ✅ 新增 3 个测试：`StyleTypeDeleteGuardE2ETest`(5)、`ItemSkcDeleteRefE2ETest`(6)、`TechAttrDisableApprovalE2ETest`(8)。
- ✅ 全量回归：**88 个用例全绿**（系统 39 + 基础 5 + 商品 11 + 设计 8 + 采购 7 + 库存 19）；11 模块编译通过；测试零残留。

已完成（邮件 SMTP 投递器，扩展需求 9，2026-12-12）：
- ✅ `EmailMessageSender`（`EMAIL` 渠道）：`Account`=发件账号、`SecretKey`=授权码、`Att4`(JSON 可选) 覆盖 `host/port/ssl/from`，未填则回落 `scm.mail.*` 默认配置；收件人支持 `,`/`;`/空白分隔并去重；主题取正文首行（超 80 字符截断）。
- ✅ `MailTransport` 抽象 + `SmtpMailTransport`（Spring Mail，每次按渠道配置构造 `JavaMailSenderImpl`，支持多渠道不同 SMTP；SSL 465 / STARTTLS 587；连接与读写超时 10s）。
- ✅ `scm-system-service` 引入 `spring-boot-starter-mail`；新增 `scm.mail.*` 占位配置（**虚构值，待替换**）。
- ✅ `testChannel` 对邮件执行真实连通性测试（`Att5` 可指定测试收件地址），失败禁止启用。
- ✅ 新增 `EmailSenderTest`（7 用例，假传输层不外呼）：默认配置、Att4 覆盖、多收件人、格式校验、缺配置、SMTP 异常、主题提取。
- ✅ 全量回归：**70 个用例全绿**（系统 39 + 采购 7 + 商品 5 + 库存 19）；11 模块编译通过；测试零残留。

已完成（收尾修复 4 项，2026-12-12）：

已完成（收尾修复 4 项，2026-12-12）：
- ✅ **采购单审批记录落库**：审核通过/驳回经 `SystemWorkflowClient` 写入 `SYS_AuditHis`（`BsnId`=采购单 Id），审批意见与驳回原因不再丢失；新增 `SYS_FlowConfig` 种子 `PRODUCT_ORDER`；新增 `GET /api/v1/purchase/orders/{id}/audits` 查询时间线；系统服务不可用时仅告警、不阻断状态流转。
- ✅ **超储预警**：`InvWarningServiceImpl` 补 `OVER_STOCK` 生成（最高库存存 `MtrCodeSafeInv.Att2`，无需改表），按超出比例分级（>1.5 严重 / >1.2 警告 / 其余提示），并与缺货预警共用去重逻辑。
- ✅ **商品下架校验**：`ItemSkcServiceImpl.changeStatus` 下架前经 `SalesOrderClient` 查询未完成订单（排除 CANCELLED/COMPLETED），有未完成订单拒绝下架；销售服务不可用时**保守拒绝**。scm-item-service 首次接入 OpenFeign（依赖/yaml/`@EnableFeignClients`）。新增销售侧 `GET /api/v1/orders/unfinished-by-skc`。
- ✅ **清理过时注释**：BOM 版本、采购申请、消息渠道处 4 条「TODO/待接入」注释实际已完成，改为准确描述。
- ✅ 新增 3 个端到端测试：`InvWarningE2ETest`(6)、`ProductOrderAuditE2ETest`(7)、`ItemSkcOffShelfE2ETest`(5)。
- ✅ 全量回归：**63 个用例全绿**（系统 32 + 采购 7 + 商品 5 + 库存 19）；11 模块编译通过；测试零残留。

已完成（通用 HTTP 短信网关投递器，扩展需求 9，2026-12-12）：
- ✅ `SmsMessageSender`（`SMS` 渠道），不绑定厂商：
  - `Account` = HTTP 地址模板，支持 `{mobile}` `{content}` `{key}` 占位符（值自动 URL 编码）；
  - `SecretKey` = 密码/令牌，替换 `{key}`；
  - `Att4` = 可选 JSON 配置：`method`(GET/POST_FORM/POST_JSON)、`successKeyword`、`successPath`+`successValue`（点号路径取值比对，如 `data.status`=0）；均未配置时 HTTP 2xx 即成功；
  - `Att5` = 测试发送用手机号（`testChannel` 使用，缺省 13800000000）。
- ✅ `WebhookPoster` 扩展 `postForm`/`get`，`RestClientWebhookPoster` 全部实现（表单走 `APPLICATION_FORM_URLENCODED`）。
- ✅ 前端渠道弹窗支持短信专属配置：地址模板提示、请求方式下拉、成功关键字/字段/期望值、测试手机号。
- ✅ 新增 `SmsSenderTest`（7 用例，假 HTTP 层不外呼）：URL 模板替换与编码、三种请求方式、三种成功判定、配置校验、HTTP 异常。
- ✅ `testChannel` 对短信使用真实连通性测试；测试不通过则禁止启用（测试已断言）。
- ✅ 修复测试清理缺陷：短信渠道账号非 `rc-` 前缀导致残留、二次运行唯一键冲突 → 清理条件已覆盖固定测试地址，连跑两次验证幂等。
- ✅ 全量回归：**45 个用例全绿**（FlowConfig 6 + 报表中心 11 + 短信 7 + 微信钉钉 8 + 库存报表 6 + PDA 7）；11 模块编译通过；测试零残留。

已完成（微信/钉钉投递器，扩展需求 9，2026-12-12）：
- ✅ 投递器抽象 `notify/`：`MessageSender`（渠道类型 + 投递结果）、`WebhookPoster`（HTTP 抽象，便于单测注入）、`RestClientWebhookPoster`（Spring RestClient，连接 3s/读 10s，非 2xx 转异常并携带响应体）。
- ✅ 钉钉 `DingTalkMessageSender`：`Account`=机器人 Webhook、`SecretKey`=加签密钥；开启加签时按 `HmacSHA256(secret, timestamp+"\n"+secret)` → Base64 → URLEncode 追加 `timestamp`/`sign`；`errcode==0` 判成功，否则回传错误码与原因。
- ✅ 企业微信 `WeChatMessageSender`：`Account`=群机器人 Webhook；`{"msgtype":"text","text":{"content":...}}`；`errcode==0` 判成功。
- ✅ 接入 `MessageChannelServiceImpl`：按渠道类型从 `List<MessageSender>` 分派；投递失败写 `Msg_SendLog`（FAILED + 原因）不再误记成功。`testChannel` 升级为**真实连通性测试**（钉钉强制要求加签密钥；企业微信/站内仅需 Webhook）。
- ✅ 新增 `WebhookSenderTest`（8 用例，假 HTTP 层不外呼）：请求体、签名可复算、errcode 成功/失败、HTTP 异常、未配置 Webhook。
- ✅ 新增渠道级断言（ReportCenterE2ETest）：非法 Webhook 的微信/钉钉投递必须判失败并落 FAILED 日志。
- ✅ 全量回归：**38 个用例全绿**（FlowConfig 6 + 报表中心 11 + 投递器 8 + 库存报表 6 + PDA 7）；11 模块编译通过；测试零残留。

已完成（报表模板中心 + 消息推送渠道，扩展需求 8/9，2026-12-12）：
- ✅ 新建 4 表并入库：`Rpt_Template`、`Rpt_Schedule`、`Msg_ChannelConfig`、`Msg_SendLog`（DDL 已同步 `sql/scm-schema.sql`，含唯一键约束）。
- ✅ 报表模板中心 `/api/v1/reports`：模板 CRUD + 启停 + 字段候选 + 定时任务 CRUD + 启停 + 手工触发。
  - 模板：编码自动生成 `RT+时间戳`，名称/编码唯一；字段 JSON 校验（至少 1 个字段、字段必须属于所选数据源）；启用前校验完整性。
  - 任务：须关联**已启用**模板，接收人/周期/发送方式必填；周期支持 `ONCE/DAILY/WEEKLY/MONTHLY`，按 `CycleConfig(JSON)` 计算下次执行。
  - **停用模板 → 关联任务自动暂停并清空下次执行时间**（PRD 验收 3）。
- ✅ 调度器 `ReportScheduleJob`：`@EnableScheduling` + 每分钟扫描到期任务（可配 `scm.report.schedule-scan-ms`）；分布式部署需自加锁。
- ✅ 消息渠道 `/api/v1/notifications/channels`、`/send-logs`（注意 `/notifications` 根路径已被 SYS_Notice 占用）：渠道 CRUD、密钥脱敏（`AB****YZ`）、同类型同账号唯一、测试通过方可启用；发送日志 + 重试（连续失败 3 次转 `MANUAL` 需人工处理）；站内通知落 `SYS_Notice`。
- ✅ 新增 `ReportCenterE2ETest`（10 用例，真实 MySQL）：覆盖 PRD 四项验收（建模板/重名拒绝、任务执行并送达、停用模板暂停任务、手工触发）+ 字段校验 + 周期计算 + 密钥脱敏 + 渠道启用守卫 + 发送重试 + 删除守卫。
- ✅ 修复两处真实缺陷：`SYS_Notice.Id` 缺 `AUTO_INCREMENT`（实体为自增主键，站内通知插入失败）→ 已改列并写入脚本；`updateById` 对 `null` 字段跳过导致停用任务时 `NextRunDate` 未清空 → 改用 `LambdaUpdateWrapper` 显式 set。
- ✅ 前端新增 `scm/system/report-center.vue`（模板/任务/渠道/日志四区），路由 `/scm/inventory/report-center`，新增 `/scm/system` 代理。
- ✅ 全量回归：**29 个端到端用例全绿**（FlowConfig 6 + 报表中心 10 + 库存报表 6 + PDA 7）；后端 11 模块编译通过；前端 `vite build` 通过；测试零残留。

已完成（Task 67 库存报表，2026-12-12）：
- ✅ 新增 `ReportService`/`ReportServiceImpl` + `ReportController`，路径按 PRD：`/api/v1/inventory/reports/{summary,detail,dimension,export}`。
- ✅ 收发存汇总：期间必填，`groupBy=mtr/warehouse/day/month`；**勾稽口径**：期末 = 现存 − 期间后净变动，期初 = 期末 − 期间净变动，每行输出 `balanced` 标记；合计行汇总期初/入/出/期末。
  - 修正过程：初版用「现存 − 全历史净变动」倒推期初，导致期初被错算为 0；已改为按期间后流水倒推，测试用 3 组期间内/外流水验证。
- ✅ 流水明细：期间/仓库/物料过滤、入出方向标注（含 `PDA_*`）、分页。
- ✅ 多维度统计：物料/仓库/日/月；按仓库统计经 `Warehouse.ParentId` 把库位归仓。
- ✅ CSV 导出：UTF-8 BOM（Excel 直接打开），summary/detail/dimension 三类。
- ✅ 新增 `InventoryReportE2ETest`（6 用例，真实 MySQL）：勾稽等式、按天滚动、仓库维度、明细分页、期间校验、CSV 导出。**连同 FlowConfig(6) + PDA(7)，累计 19 用例全绿**。
- ✅ 前端新增 `scm/inventory/reports.vue`（期间选择/维度切换/勾稽标记/导出），路由 `/scm/inventory/reports`；`reportApi` 已加入 `api/scm.ts`。

已完成（PDA 移动作业后端实现，2026-12-12）：
- ✅ 新增 `PdaService`/`PdaServiceImpl`，`PdaController` 由桩改为真实实现，三条链路全部落到 `MTR_Inventory`/`MTR_Transaction`：
  - `GET /pda/tasks`：按仓库库位聚合在库物料为待作业任务，回显今日已提交（`PDA_*` 流水），返回 `{pending, submitted, summary}`；
  - `POST /pda/scan`：条码按 `MtrCodeId`/`MtrCode` 识别，校验物料启用、颜色匹配（不匹配即时 422）、仓库/库位归属（无库存即拒绝），带出可用库存；
  - `POST /pda/submit`：`INBOUND` 同物料同库位同批次合并累加（重复扫码自动累加）、`OUTBOUND` 校验可用数量后扣减并记负数流水、`COUNT` 写 `MTR_QtyCheckHeader/Line`（实盘数量存 `InQty`）不改库存；事务回滚保证一致。
- ✅ 新增 `PdaWorkflowE2ETest`（7 用例，真实 MySQL）：扫码识别/颜色不匹配、入库累加、出库扣减与超量拒绝、冻结库存不可出、盘点落单、任务聚合、非法入参；`tests run: 7, failures: 0`。
- ✅ 前端 `scm/inventory/pda.vue` 重写对接真实接口：作业类型切换、扫码明细表、重复扫码累加、批量提交、任务概览；`api/scm.ts` 的 `pdaApi` 参数类型收敛。
- ✅ 补建 4 张视图表到实际库（`BASE_Week`/`BASE_YearWeek`/`OMS_BaseDateCycle`/`V_MTR_MtrInfo`），此前仅写入脚本未执行。
- ✅ 回归：`FlowConfigWorkflowE2ETest`(6) + `PdaWorkflowE2ETest`(7) 全绿；后端 11 模块编译通过；前端 `vite build` 通过；测试无残留。

已完成（SYS_FlowConfig 端到端验证 + 缺陷修复，2026-12-12）：
- ✅ 新增 `scm-system-service/src/test/java/.../FlowConfigWorkflowE2ETest.java`（6 用例，`@SpringBootTest` + 真实 MySQL `scm` 库），覆盖单级/两级通过、驳回、重复启动、发布校验、生命周期守卫；`tests run: 6, failures: 0`。
- ✅ 修复「提交即消耗一级」缺陷：`startApproval` 的 `CurActionId` 由 1 改为 0，两级流程原只需一次通过即 APPROVED，现需两次。
- ✅ 修复「按秒级 CreateDate 取最新记录」缺陷：`approveBsn` 改为按审批链推导状态（`instanceState`，按 `CurActionId`+`CreateDate` 稳定排序、取最大层级与终结标记），避免同秒写入时误判；驳回记录占用 `cur+1` 保持链序号单调。
- ✅ 重复启动判定改为「存在 PENDING 且无终结记录」，终结后可重新发起。
- ✅ 停用后可重新发布并升版（2026-12-12 按策略确认）：`publish` 允许 DRAFT/DISABLED 发布，已发布重复发布报 409；停用→编辑→重新发布按 `FlowFlag` 递增（V1→V2→V3），并重置 `CurLevel/AuditStatus`；升版后审批实例可正常发起与推进（测试已覆盖）。
- ✅ 运行方式：`mvn -f pom.xml -pl scm-system-service -am test -Dtest=FlowConfigWorkflowE2ETest`（需 MySQL `localhost:3306/scm`，root/root）；测试数据 `E2E_`/`e2e-` 前缀，方法前后自动清理。

已完成（前端 SCM 三域，2026-12-11）：
- ✅ 顺序：设计 BOM → 采购 → 库存 PDA。`easywing-ui` 新增 `src/api/scm.ts`（Result/PageResult 适配、page/size 分页），Vite 新增 `/scm/design|purchase|inventory` 直连代理（8130/8140/8150）。
- ✅ 页面：BOM 管理（行/成本/影响/版本/复制/变更）、供应商（含资质抽屉）、采购申请（明细/提交/通过/驳回/撤回）、物料与成品采购订单、询价比价与定标、库存台账（含冻结/解冻/流水穿透）+ V_MTR_MtrInfo、仓库管理、出入库与盘点单、PDA 作业页（对接桩接口+库存兜底）。
- ✅ 前置修复：路由 `addRoute` 注册与静态回退、`whiteList` 未定义、登录/用户信息缺失 API 兜底、请求层 `message` 兼容、失效的 `router/modules/*` 与 logo 路径、SvgIcon 具名导入、样式变量路径、缺失 `normalize.css`/`welcome.png`、AI 页图标名（Chat/Tool/Memory）。
- ✅ 构建验证：`Vite build` 通过（1864 模块，SCM 页面 chunk 齐全）；`vue-tsc` 仍有存量类型错误（AI/system 页与请求层，待单独清理），不影响 Vite 打包。

已完成（DTO 层与视图表，2026-12-11）：
- ✅ DTO 层：`scm-common` 新增 `BaseDTO`（createdBy/createdTime/updatedBy/updatedTime/remark）；按 API 文档 §13 落地 28 个 DTO，其中 22 个含实体 `fromEntity` 转换（Design/DevBom/Sample/ItemSku/Vendor/PurchaseOrder/Material/MaterialCode/Warehouse/Inventory/User/Role/SalesOrder/SalesOrderLine/Customer/CustomerContact/CustomerSettlement/Logistics/LogisticsTrack/AfterSales/AfterSalesHandle），6 个规划扩展表 DTO（PasswordResetToken/InitTask/ReportTemplate/ReportSchedule/MessageChannelConfig/MessageSendLog）先建契约类、补实体后加转换。
- ✅ 视图表建模：`BASE_Week`、`BASE_YearWeek`、`OMS_BaseDateCycle`（源 `LBI.sllsky_dw.dbo.OMS_BaseDateCycle`）落 scm-base-service，`V_MTR_MtrInfo` 落 scm-inventory-service；均无主键只读实体 + Mapper + 分页查询 Controller，DDL 已追加 `sql/scm-schema.sql` 末尾（已有库需手工建表）；生成脚本 skip 清单可后续移除。
- ✅ FlowConfig 语义修复：`startApproval` 的 `AuditHis.PageName` 统一写 `flowCode`（原写 `bsnType`，现两调用方传同值才未暴露），`bsnType` 改存 `Att1`；`approveBsn` 反查不到时回退 `Att1` 兼容存量。
- ✅ 全量编译验证：11 模块 `BUILD SUCCESS`（阿里云镜像临时 settings）。

> 97 个 PRD Task（含采购 41-53、库存 54-70、生产履约 71-97、系统/财务高级业务 76-97、销售域 71+扩展）已全部落地并加深，跨服务 Feign 全接入，④ 运行时联调通过。详见 `memory/scm-rewrite-progress.md`。

已完成（收尾补强，2026-12-11）：
- ✅ Task 43 供应商资质过期判定：`VD_Vendor` 新增 `LicenseExpireDate` 列（实体/schema 同步），到期日已过时资质状态返回 `EXPIRED`（优先于待补充，空值不参与判定）。
- ✅ Task 86 退货结算校验：`FNC_PrePayHeader` 新增 `ReturnId`/`RefundAccount`、`PDC_StorageReturnHeader` 新增 `TotalReturnAmt`；新增财务→生产 `ProductionReturnClient` Feign；`PUT /settlement/returns/{id}/submit` 提交前校验供应商/退款账号/明细退款金额必填、退款合计>0 且 ≤ 退货金额（生产服务不可用时 503 阻断）；预付款状态机由类型不一致的 Att1(Double) 迁移至 Att4(String)，save 默认 DRAFT、空 Att4 按草稿兼容。
- ✅ Task 47/48 询价比价与定标补强：比价按询价明细物料过滤设计服务报价、剔除已过期、按比较价（`itemPriceCpt` 缺失回退 `itemPrice`）升序并标注各物料最低价行；定标校验中标物料属本询价单明细，写入时携带价格/税点/含税价/有效期（缺失时按中标报价与明细单价回填，默认生效期 1 年）；设计服务 `VdMtrPriceServiceImpl.save` 增加同供应商同物料有效期不重叠校验。
- ✅ 全量编译验证：11 模块 `BUILD SUCCESS`（本地仓库 `easywing-core` 旧 jar 曾缺 `HttpHeaders.X_PERMISSIONS` 常量，已由框架源码重装；私服 `10.0.10.249` 不可达时用阿里云镜像临时 settings 编译）。

已完成（全局质量项，2026-08-20）：
- ✅ 审计字段用户上下文：`ScmMetaObjectHandler` 三级取用户（JWT principal → X-User-Id/X-Username header → "system" 兜底），CreateBy/ModifyBy 不再恒为 "system"。
- ✅ Feign 降级：8 服务 19 个客户端全加 `fallbackFactory`（统一返回 `Result.fail(503, "服务降级")`，调用方 `isSuccess()` 自动分流，零业务改动）；scm-common 加 `spring-cloud-starter-circuitbreaker-resilience4j` + `ScmErrorCode.SERVICE_UNAVAILABLE=503`；8 服务 yaml 加 `spring.cloud.openfeign.circuitbreaker.enabled: true`（**默认关闭，必加**）+ feign 超时。实测 inventory 宕机 Dashboard KPI 返回 200（旧版 500）。

## 六、构建与验证

- 平台要求 **Java 21** + **Maven 3.9+**。
- 本机已就绪：JDK 21（Dragonwell）+ Maven 3.9.16（阿里云镜像）。
- 构建命令：

```bash
# 1) 先安装平台基座
mvn -q -pl easywing-platform-bom,easywing-platform-parent,easywing-platform-framework,easywing-platform-starters -am install -DskipTests
# 2) 编译 SCM
mvn -q -pl easywing-platform-scm -am compile
# 3) 起 MySQL（docker-compose 或本地），建库 + 导 sql/scm-schema.sql
# 4) 运行样板服务
mvn -pl easywing-platform-scm/scm-item-service spring-boot:run
# 5) 验证
curl http://localhost:8120/api/v1/items   # 期望 {code:200,message:"success",data:{records:[],total:0}}
```

## 七、后续（不在本次范围）

- 接入 `easywing-platform-auth`（JWT）并开启 `easywing.security`，实现页面/按钮/数据三级权限。
- 逐域加深业务逻辑（审批流、库存事务、送货超量校验等 97 个 Task）。
- 补齐约 220 张仅表名表的真实字段与 DDL。
