# LED 中控平台 · 建表 DDL（v2.1 - 基于 EasyWing Platform）

**基于 EasyWing Platform 开发框架** - 复用平台能力，专注 LED 业务

---

## 版本说明

**v2.1 更新内容（基于 EasyWing Platform）：**
- ✅ 复用 EasyWing Platform 系统管理服务（用户、角色、部门、字典、日志）
- ✅ 复用平台 Starter（OAuth2、OpenTelemetry、Resilience4j、Cache、Messaging）
- ✅ 只定义 LED 业务特有的表（设备域、内容域、调度域、数据源域、审核域、监控域）
- ✅ 与平台集成的最佳实践
- ✅ 微服务拆分建议

---

## 架构集成说明

### 复用 EasyWing Platform 能力

LED 中控平台作为 EasyWing Platform 的一个业务服务，**直接复用**以下平台能力：

| 平台能力 | 提供方 | LED 平台使用方式 |
|---------|--------|-----------------|
| 用户管理 | `easywing-platform-system` | 通过 Feign 调用 `SysUserService` |
| 角色权限 | `easywing-platform-system` | 通过 Feign 调用 `SysRoleService` |
| 部门管理 | `easywing-platform-system` | 通过 Feign 调用 `SysDeptService`，复用数据范围 |
| 数据字典 | `easywing-platform-system` | 通过 Feign 调用 `SysDictService` |
| 操作日志 | `easywing-platform-system` | 使用 `@Log` 注解自动记录 |
| OAuth2 安全 | `easywing-boot-starter-security-oauth2` | 引入 Starter 自动配置 |
| 可观测性 | `easywing-boot-starter-otel` | 自动追踪、指标、日志关联 |
| 容错保护 | `easywing-boot-starter-resilience4j` | 熔断、限流、重试 |
| 多级缓存 | `easywing-boot-starter-cache` | Redis + Caffeine |
| 消息驱动 | `easywing-boot-starter-messaging` | RabbitMQ/Kafka |
| 数据访问 | `easywing-boot-starter-data` | MyBatis-Plus + 动态数据源 |

### LED 平台微服务拆分

```
led-platform/
├── led-device-service/           # 设备管理服务
│   ├── 设备档案、屏型管理
│   ├── 设备探测、心跳监控
│   └── 设备控制（开关屏、亮度）
│
├── led-content-service/          # 内容管理服务
│   ├── 素材库、版式模板
│   ├── 节目编排
│   └── 可视化编排器
│
├── led-scheduler-service/        # 调度服务
│   ├── 发布任务管理
│   ├── 定时计划
│   └── 任务队列
│
├── led-datasource-service/       # 数据源服务
│   ├── MES/ERP 数据接入
│   ├── 数据绑定
│   └── 防刷屏引擎
│
├── led-review-service/           # 审核服务
│   ├── 审核流程
│   ├── 审核工作台
│   └── 提醒通知
│
├── led-monitor-service/          # 监控服务
│   ├── 状态采样
│   ├── 告警规则
│   └── 统计分析
│
└── led-sender-cluster/           # Sender 集群（独立部署）
    ├── 灵信 SDK 执行器
    ├── BX SDK 执行器
    └── 任务消费者
```

---

## 核心设计决策

这 5 个设计决策如果后面改，代价很大：

| 决策 | 选择 | 理由 |
|---|---|---|
| 用户体系 | **复用** `easywing-platform-system` | 避免重复建设，统一认证授权 |
| 设备编码 | `device_code` 全局唯一业务主键 | 屏会换卡、换 IP，编码不变 |
| 能力存储 | `capabilities_json` 结构化 JSON | 两品牌能力差异大，做字段会爆列 |
| 内容模型 | `program_model_json` 存中立模型 | 各品牌自行翻译，不强行统一协议 |
| 快照 | `rendered_content_json` 存**渲染后**内容 | 留痕要的是"当时显示了什么"，不是模板 |

---

## 数据库设计原则

### 1. 租户隔离（继承平台规范）

所有业务表继承 `BaseEntity`，自动包含：
- `tenant_id`：租户ID（多租户隔离）
- `create_by`、`create_time`：创建信息
- `update_by`、`update_time`：更新信息
- `deleted`：逻辑删除标记

### 2. 表命名规范

```
led_{domain}_{table}

示例：
- led_device_info           # 设备信息（设备域）
- led_content_program       # 节目表（内容域）
- led_schedule_task         # 调度任务（调度域）
```

### 3. 外键关联

- 用户ID：关联 `easywing-platform-system.sys_user.id`
- 部门ID：关联 `easywing-platform-system.sys_dept.id`
- 角色ID：关联 `easywing-platform-system.sys_role.id`

---

## 一、设备域（led-device-service）

```sql
-- ========================================
-- 设备域：屏型、设备、探测、心跳
-- ========================================

-- 屏型表
CREATE TABLE `led_device_screen_model` (
  `id`             BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`      BIGINT      NOT NULL DEFAULT 0 COMMENT '租户ID',
  `model_code`     VARCHAR(64) NOT NULL COMMENT '屏型编码，如 BX6E1-320x64',
  `model_name`     VARCHAR(128) NOT NULL,
  `provider_code`  VARCHAR(32) NOT NULL COMMENT 'LXD / BX',
  `card_model`     VARCHAR(64) DEFAULT NULL COMMENT 'BX_6E1 / 灵信C2M...',
  `comm_type`      VARCHAR(16) NOT NULL DEFAULT 'TCP' COMMENT 'TCP/UDP/SERIAL/WAN',
  `color_type`     TINYINT     NOT NULL COMMENT '1单色 2双色 3三色 4全彩',
  `gray_level`     TINYINT     NOT NULL DEFAULT 0,
  `led_width`      INT         NOT NULL COMMENT '点数',
  `led_height`     INT         NOT NULL COMMENT '点数',
  `capabilities_json` JSON     NOT NULL COMMENT '能力矩阵',
  `default_template_id` BIGINT DEFAULT NULL COMMENT '默认版式',
  `remark`         VARCHAR(500) DEFAULT NULL,
  `create_by`      BIGINT      DEFAULT NULL,
  `create_time`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by`      BIGINT      DEFAULT NULL,
  `update_time`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`        TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_model` (`tenant_id`, `model_code`, `deleted`),
  KEY `idx_provider` (`provider_code`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='屏型（品牌+卡型+点数+能力集）';

-- 能力矩阵 JSON 示例：
-- {"dynamicArea":true,"dynamicAreaMax":32,"neima":false,"voice":true,
--  "qrcode":false,"relay":false,"sensor":true,"flashProgram":true,
--  "ramProgram":false,"statusQuery":true,"maxAreaCount":12}

-- 设备信息表
CREATE TABLE `led_device_info` (
  `id`             BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`      BIGINT      NOT NULL DEFAULT 0 COMMENT '租户ID',
  `device_code`    VARCHAR(64) NOT NULL COMMENT '业务唯一编码',
  `device_name`    VARCHAR(128) NOT NULL,
  `dept_id`        BIGINT      NOT NULL COMMENT '所属部门（关联 sys_dept.id）',
  `screen_model_id` BIGINT     NOT NULL,
  `provider_code`  VARCHAR(32) NOT NULL COMMENT '实际使用品牌',
  `provider_source` TINYINT    NOT NULL DEFAULT 2 COMMENT '1手动指定 2自动探测 3兜底',
  `comm_type`      VARCHAR(16) NOT NULL DEFAULT 'TCP',
  `comm_addr`      VARCHAR(255) NOT NULL COMMENT 'IP / UDP:IP / 串口串 / 广域网ID',
  `port`           INT         DEFAULT NULL,
  `card_address`   INT         DEFAULT NULL COMMENT '屏号/地址（BX Address，0xfffe为广播）',
  `card_model_actual` VARCHAR(64) DEFAULT NULL COMMENT '探测到的实际卡型',
  `controller_type` INT        DEFAULT NULL COMMENT 'BX ControllerType 原始值',
  `firmware_version` VARCHAR(64) DEFAULT NULL,
  `network_id`     VARCHAR(32)  DEFAULT NULL COMMENT '广域网ID/MAC',
  `install_location` VARCHAR(255) DEFAULT NULL COMMENT '安装位置',
  `owner_user_id`  BIGINT      DEFAULT NULL COMMENT '责任人（关联 sys_user.id）',
  `online_status`  TINYINT     NOT NULL DEFAULT 0 COMMENT '0离线 1在线 2未知',
  `last_heartbeat_at` DATETIME  DEFAULT NULL,
  `current_program` VARCHAR(64) DEFAULT NULL COMMENT '当前节目名',
  `brightness`     TINYINT     DEFAULT NULL,
  `on_off_status`  TINYINT     DEFAULT NULL COMMENT '0关机 1开机',
  `status_json`    JSON        DEFAULT NULL COMMENT '完整状态快照（含传感器）',
  `status_at`      DATETIME    DEFAULT NULL COMMENT '状态采集时间',
  `warranty_expire_at` DATE    DEFAULT NULL COMMENT '质保到期日',
  `install_at`     DATE        DEFAULT NULL COMMENT '安装日期',
  `maintenance_at` DATE        DEFAULT NULL COMMENT '上次维护日期',
  `extra_json`     JSON        DEFAULT NULL,
  `create_by`      BIGINT      DEFAULT NULL,
  `create_time`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by`      BIGINT      DEFAULT NULL,
  `update_time`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`        TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_device` (`tenant_id`, `device_code`, `deleted`),
  KEY `idx_dept` (`dept_id`),
  KEY `idx_model` (`screen_model_id`),
  KEY `idx_provider` (`provider_code`),
  KEY `idx_comm_addr` (`comm_addr`),
  KEY `idx_online` (`online_status`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备信息';

-- 设备心跳表（高频更新，独立表）
CREATE TABLE `led_device_heartbeat` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `device_id`   BIGINT      NOT NULL,
  `device_code` VARCHAR(64) NOT NULL,
  `online_status` TINYINT   NOT NULL COMMENT '0离线 1在线',
  `ping_ms`     INT         DEFAULT NULL COMMENT 'Ping延迟',
  `last_error`  VARCHAR(255) DEFAULT NULL,
  `error_count_24h` INT     NOT NULL DEFAULT 0 COMMENT '24小时故障次数',
  `heartbeat_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_device` (`device_id`),
  KEY `idx_status` (`online_status`),
  KEY `idx_heartbeat_at` (`heartbeat_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备心跳（高频更新，独立表）';

-- 设备变更历史
CREATE TABLE `led_device_change_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT       NOT NULL DEFAULT 0,
  `device_id`   BIGINT       NOT NULL,
  `change_type` VARCHAR(32)  NOT NULL COMMENT 'CREATE/UPDATE/DELETE/TRANSFER',
  `field_name`  VARCHAR(64)  DEFAULT NULL COMMENT '变更字段',
  `old_value`   VARCHAR(512) DEFAULT NULL,
  `new_value`   VARCHAR(512) DEFAULT NULL,
  `operator_id` BIGINT       DEFAULT NULL COMMENT '操作人（关联 sys_user.id）',
  `remark`      VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_device_time` (`device_id`, `create_time`),
  KEY `idx_change_type` (`change_type`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备变更历史';

-- 探测发现记录
CREATE TABLE `led_device_discover_record` (
  `id`           BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`    BIGINT      NOT NULL DEFAULT 0,
  `device_id`    BIGINT      DEFAULT NULL,
  `comm_addr`    VARCHAR(255) NOT NULL,
  `provider_code` VARCHAR(32) DEFAULT NULL,
  `card_model`   VARCHAR(64) DEFAULT NULL,
  `controller_type` INT      DEFAULT NULL,
  `color_type`   TINYINT     DEFAULT NULL,
  `led_width`    INT         DEFAULT NULL,
  `led_height`   INT         DEFAULT NULL,
  `firmware_version` VARCHAR(64) DEFAULT NULL,
  `confidence`   TINYINT     NOT NULL DEFAULT 0 COMMENT '置信度',
  `discovered_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_device` (`device_id`),
  KEY `idx_addr` (`comm_addr`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='探测发现记录';
```

---

## 二、内容域（led-content-service）

```sql
-- ========================================
-- 内容域：素材、模板、节目模型、节目版本
-- ========================================

-- 素材分组
CREATE TABLE `led_content_material_folder` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT       NOT NULL DEFAULT 0,
  `folder_name` VARCHAR(128) NOT NULL,
  `parent_id`   BIGINT       DEFAULT NULL,
  `path`        VARCHAR(512) NOT NULL,
  `create_by`   BIGINT       DEFAULT NULL,
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted`     TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_parent` (`parent_id`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='素材分组';

-- 素材库
CREATE TABLE `led_content_material` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT      NOT NULL DEFAULT 0,
  `material_name` VARCHAR(128) NOT NULL,
  `material_type` VARCHAR(16) NOT NULL COMMENT 'IMAGE/TXT/RTF/VIDEO',
  `file_path`   VARCHAR(512) NOT NULL COMMENT 'OSS路径或服务端路径',
  `file_url`    VARCHAR(512) DEFAULT NULL COMMENT '访问URL',
  `file_size`   BIGINT      DEFAULT NULL,
  `file_md5`    VARCHAR(32) DEFAULT NULL,
  `width`       INT         DEFAULT NULL COMMENT '图片/视频宽度',
  `height`      INT         DEFAULT NULL,
  `duration_sec` INT        DEFAULT NULL COMMENT '视频/动图时长',
  `folder_id`   BIGINT      DEFAULT NULL COMMENT '分组ID',
  `dept_id`     BIGINT      DEFAULT NULL COMMENT '可见范围（关联 sys_dept.id）',
  `tags`        VARCHAR(255) DEFAULT NULL COMMENT '标签，逗号分隔',
  `create_by`   BIGINT      DEFAULT NULL,
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted`     TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_type` (`material_type`),
  KEY `idx_folder` (`folder_id`),
  KEY `idx_create_by` (`create_by`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='素材库';

-- 节目/版式
CREATE TABLE `led_content_program` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT      NOT NULL DEFAULT 0,
  `program_code` VARCHAR(64) NOT NULL,
  `program_name` VARCHAR(128) NOT NULL,
  `program_type` VARCHAR(16) NOT NULL DEFAULT 'PROGRAM'
    COMMENT 'PROGRAM 节目 / DYNAMIC 动态区版式',
  `screen_model_id` BIGINT  DEFAULT NULL COMMENT '适用屏型，NULL为通用',
  `preview_thumb` VARCHAR(512) DEFAULT NULL COMMENT '预览图URL',
  `current_version_id` BIGINT DEFAULT NULL,
  `dept_id`     BIGINT      DEFAULT NULL COMMENT '所属部门',
  `create_by`   BIGINT      DEFAULT NULL,
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by`   BIGINT      DEFAULT NULL,
  `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_program` (`tenant_id`, `program_code`, `deleted`),
  KEY `idx_model` (`screen_model_id`),
  KEY `idx_type` (`program_type`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='节目/版式';

-- 节目版本
CREATE TABLE `led_content_program_version` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT      NOT NULL DEFAULT 0,
  `program_id`  BIGINT      NOT NULL,
  `version_no`  INT         NOT NULL,
  `model_json`  JSON        NOT NULL COMMENT '中立节目模型 ProgramModel',
  `variables_json` JSON     DEFAULT NULL COMMENT '变量定义与默认值',
  `render_sample_json` JSON DEFAULT NULL COMMENT '变量示例渲染结果',
  `check_result_json` JSON  DEFAULT NULL COMMENT '预检结果',
  `status`      VARCHAR(16) NOT NULL DEFAULT 'DRAFT'
    COMMENT 'DRAFT/PUBLISHED/OBSOLETE',
  `create_by`   BIGINT      DEFAULT NULL,
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_program_ver` (`program_id`, `version_no`),
  KEY `idx_program` (`program_id`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='节目版本（model_json 为核心）';

-- 版式模板库
CREATE TABLE `led_content_template` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT       NOT NULL DEFAULT 0,
  `template_code` VARCHAR(64) NOT NULL,
  `template_name` VARCHAR(128) NOT NULL,
  `category`    VARCHAR(32)  NOT NULL COMMENT '行业分类：MES/KANBAN/NOTICE/SAFETY',
  `screen_model_id` BIGINT    DEFAULT NULL,
  `preview_thumb` VARCHAR(512) DEFAULT NULL,
  `program_id`  BIGINT       NOT NULL COMMENT '关联的节目',
  `is_public`   TINYINT      NOT NULL DEFAULT 0 COMMENT '是否公开到模板市场',
  `use_count`   INT          NOT NULL DEFAULT 0 COMMENT '使用次数',
  `rating`      DECIMAL(3,2) DEFAULT NULL COMMENT '评分',
  `create_by`   BIGINT       DEFAULT NULL,
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted`     TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_template` (`tenant_id`, `template_code`, `deleted`),
  KEY `idx_category` (`category`),
  KEY `idx_model` (`screen_model_id`),
  KEY `idx_public` (`is_public`, `use_count`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='版式模板库';
```

### ProgramModel JSON 结构

```json
{
  "programId": 0,
  "playTimes": 0,
  "timeSpan": 0,
  "areas": [
    {
      "areaId": 1,
      "type": "TEXT_MULTI",
      "x": 0, "y": 0, "width": 320, "height": 32,
      "reserved": true,
      "pages": [{
        "content": "{line_name}",
        "fontName": "simsun.ttc",
        "fontSize": 16,
        "color": 65535,
        "inStyle": 0, "speed": 5, "stayTime": 5,
        "align": 2, "valign": 1
      }]
    }
  ]
}
```

---

## 三、调度域（led-scheduler-service）

```sql
-- ========================================
-- 调度域：发布任务、设备任务、定时计划
-- ========================================

-- 发布任务
CREATE TABLE `led_schedule_task` (
  `id`           BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`    BIGINT      NOT NULL DEFAULT 0,
  `task_no`      VARCHAR(64) NOT NULL COMMENT '任务号',
  `task_name`    VARCHAR(128) NOT NULL,
  `channel`      VARCHAR(16) NOT NULL COMMENT 'PROGRAM/DYNAMIC/VOICE/QR/COMMAND',
  `target_type`  TINYINT     NOT NULL COMMENT '1单屏 2分组 3屏型 4全部',
  `target_ids`   JSON        DEFAULT NULL COMMENT '目标ID数组或分组',
  `program_id`   BIGINT      DEFAULT NULL,
  `program_version_id` BIGINT DEFAULT NULL,
  `variables_json` JSON      DEFAULT NULL COMMENT '发布时变量取值',
  `command_json` JSON        DEFAULT NULL COMMENT '指令型任务的参数',
  `priority`     TINYINT     NOT NULL DEFAULT 5 COMMENT '1最高，数字越小越优先',
  `plan_time`    DATETIME    DEFAULT NULL COMMENT '计划执行时间，NULL为立即',
  `expire_time`  DATETIME    DEFAULT NULL COMMENT '过期不执行',
  `status`       VARCHAR(16)  NOT NULL DEFAULT 'PENDING'
    COMMENT 'PENDING/APPROVED/REJECTED/QUEUED/RUNNING/DONE/PARTIAL/FAILED/CANCELED',
  `total_count`  INT          NOT NULL DEFAULT 0,
  `success_count` INT         NOT NULL DEFAULT 0,
  `fail_count`   INT          NOT NULL DEFAULT 0,
  `review_id`    BIGINT       DEFAULT NULL,
  `emergency`    TINYINT      NOT NULL DEFAULT 0 COMMENT '1紧急插播（免审）',
  `emergency_expire_at` DATETIME DEFAULT NULL COMMENT '插播自动撤下时间',
  `create_by`    BIGINT       NOT NULL,
  `create_time`  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `finished_at`  DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_status` (`status`),
  KEY `idx_plan_time` (`plan_time`),
  KEY `idx_review` (`review_id`),
  KEY `idx_create_by` (`create_by`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发布任务';

-- 设备级执行明细
CREATE TABLE `led_schedule_device_task` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `task_id`     BIGINT      NOT NULL,
  `device_id`   BIGINT      NOT NULL,
  `device_code` VARCHAR(64) NOT NULL,
  `provider_code` VARCHAR(32) NOT NULL,
  `status`      VARCHAR(16)  NOT NULL DEFAULT 'PENDING'
    COMMENT 'PENDING/QUEUED/RUNNING/SUCCESS/FAILED/CANCELED',
  `retry_count` INT          NOT NULL DEFAULT 0,
  `max_retry`   INT          NOT NULL DEFAULT 3,
  `retry_class` VARCHAR(16)  DEFAULT NULL COMMENT 'NETWORK/CONFIG/BUSY/HARDWARE/NONE',
  `error_code`  VARCHAR(32)  DEFAULT NULL,
  `error_msg`   VARCHAR(512) DEFAULT NULL,
  `cost_ms`     INT          DEFAULT NULL,
  `sent_at`     DATETIME(3)  DEFAULT NULL,
  `finished_at` DATETIME(3)  DEFAULT NULL,
  `shard_key`   VARCHAR(64)  NOT NULL COMMENT '分片键=device_id，保证同屏串行',
  `sender_node` VARCHAR(64)  DEFAULT NULL COMMENT '执行节点',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_device` (`task_id`, `device_id`),
  KEY `idx_device_status` (`device_id`, `status`),
  KEY `idx_status` (`status`),
  KEY `idx_retry` (`status`, `retry_count`, `max_retry`),
  KEY `idx_sender_status` (`sender_node`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备级执行明细';

-- 任务执行统计
CREATE TABLE `led_schedule_task_stats` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT,
  `task_id`     BIGINT   NOT NULL,
  `total_devices` INT    NOT NULL COMMENT '目标设备数',
  `success_devices` INT  NOT NULL DEFAULT 0,
  `failed_devices` INT   NOT NULL DEFAULT 0,
  `avg_cost_ms` INT     DEFAULT NULL COMMENT '平均耗时',
  `max_cost_ms` INT     DEFAULT NULL COMMENT '最大耗时',
  `min_cost_ms` INT     DEFAULT NULL COMMENT '最小耗时',
  `total_retry` INT     NOT NULL DEFAULT 0 COMMENT '总重试次数',
  `start_at`    DATETIME(3) DEFAULT NULL,
  `finish_at`   DATETIME(3) DEFAULT NULL,
  `duration_sec` INT    DEFAULT NULL COMMENT '总耗时（秒）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务执行统计';

-- 定时发布计划
CREATE TABLE `led_schedule_plan` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT      NOT NULL DEFAULT 0,
  `plan_name`   VARCHAR(128) NOT NULL,
  `program_id`  BIGINT      DEFAULT NULL,
  `channel`     VARCHAR(16) NOT NULL DEFAULT 'PROGRAM',
  `target_type` TINYINT     NOT NULL,
  `target_ids`  JSON        DEFAULT NULL,
  `cron_expr`   VARCHAR(64) NOT NULL COMMENT 'Quartz Cron',
  `variables_json` JSON     DEFAULT NULL,
  `priority`    TINYINT     NOT NULL DEFAULT 5,
  `need_review` TINYINT     NOT NULL DEFAULT 1,
  `status`      TINYINT     NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
  `last_fire_at` DATETIME    DEFAULT NULL,
  `next_fire_at` DATETIME    DEFAULT NULL,
  `create_by`   BIGINT      NOT NULL,
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_next_fire` (`next_fire_at`, `status`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时发布计划';

-- 定时开关屏计划
CREATE TABLE `led_schedule_power_plan` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT      NOT NULL DEFAULT 0,
  `plan_name`   VARCHAR(128) NOT NULL,
  `dept_id`     BIGINT      DEFAULT NULL,
  `screen_model_id` BIGINT  DEFAULT NULL,
  `device_ids`  JSON        DEFAULT NULL COMMENT '为空则由 dept_id/model 决定',
  `power_on_time`  VARCHAR(8) NOT NULL COMMENT 'HH:mm',
  `power_off_time` VARCHAR(8) NOT NULL,
  `week_value`  INT         DEFAULT NULL COMMENT '星期位掩码',
  `sync_to_card` TINYINT    NOT NULL DEFAULT 1 COMMENT '是否双写卡端',
  `status`      TINYINT     NOT NULL DEFAULT 1,
  `create_by`   BIGINT      NOT NULL,
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时开关屏计划';
```

---

## 四、数据源域（led-datasource-service）

```sql
-- ========================================
-- 数据源域：数据源、数据绑定、推送日志、健康监控
-- ========================================

-- 数据源
CREATE TABLE `led_datasource_source` (
  `id`           BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`    BIGINT      NOT NULL DEFAULT 0,
  `source_code`  VARCHAR(64) NOT NULL,
  `source_name`  VARCHAR(128) NOT NULL,
  `protocol`     VARCHAR(16) NOT NULL COMMENT 'DB/HTTP/MQ',
  `conn_info`    TEXT        NOT NULL COMMENT '连接信息（AES-256加密）',
  `refresh_mode` VARCHAR(16) NOT NULL DEFAULT 'POLL' COMMENT 'POLL/SUBSCRIBE',
  `refresh_interval_sec` INT NOT NULL DEFAULT 5,
  `sql_text`     TEXT        DEFAULT NULL COMMENT 'DB 模式的查询语句',
  `timeout_sec`  INT         NOT NULL DEFAULT 10,
  `circuit_breaker_config` JSON DEFAULT NULL COMMENT '熔断配置',
  `health_check_interval` INT DEFAULT 30 COMMENT '健康检查间隔（秒）',
  `status`       TINYINT     NOT NULL DEFAULT 1,
  `last_poll_at` DATETIME(3) DEFAULT NULL,
  `last_error`   VARCHAR(512) DEFAULT NULL,
  `create_by`    BIGINT      DEFAULT NULL,
  `create_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by`    BIGINT      DEFAULT NULL,
  `update_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_source` (`tenant_id`, `source_code`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源';

-- 数据绑定（数据源 → 屏）
CREATE TABLE `led_datasource_binding` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT      NOT NULL DEFAULT 0,
  `binding_name` VARCHAR(128) NOT NULL,
  `source_id`   BIGINT      NOT NULL,
  `target_type` TINYINT     NOT NULL COMMENT '1屏型 2分组 3单屏',
  `target_ids`  JSON        NOT NULL,
  `program_id`  BIGINT      DEFAULT NULL,
  `channel`     VARCHAR(16) NOT NULL DEFAULT 'DYNAMIC' COMMENT 'PROGRAM/DYNAMIC',
  `filter_rule` VARCHAR(512) DEFAULT NULL COMMENT '记录过滤，如 line_code=...',
  `variable_map_json` JSON  NOT NULL COMMENT '字段→变量映射',
  `min_interval_sec` INT    NOT NULL DEFAULT 3 COMMENT '最小刷新间隔',
  `change_threshold_json` JSON DEFAULT NULL COMMENT '变化阈值',
  `silent_start` VARCHAR(8) DEFAULT NULL COMMENT '静默时段起 HH:mm',
  `silent_end`   VARCHAR(8) DEFAULT NULL,
  `need_review` TINYINT     NOT NULL DEFAULT 0,
  `status`      TINYINT     NOT NULL DEFAULT 1,
  `last_push_at` DATETIME(3) DEFAULT NULL,
  `create_by`   BIGINT      DEFAULT NULL,
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_source` (`source_id`),
  KEY `idx_target` (`target_type`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据绑定';

-- 数据推送日志（防刷屏依据，保留7天）
CREATE TABLE `led_datasource_push_log` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `binding_id`  BIGINT      NOT NULL,
  `payload_json` JSON       NOT NULL COMMENT '本次取到的数据',
  `hash_value`  VARCHAR(64) NOT NULL COMMENT '内容哈希',
  `changed`     TINYINT     NOT NULL DEFAULT 1,
  `skipped_reason` VARCHAR(32) DEFAULT NULL COMMENT 'NO_CHANGE/SILENT/THRESHOLD',
  `task_id`     BIGINT      DEFAULT NULL,
  `create_time` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_binding_time` (`binding_id`, `create_time`),
  KEY `idx_hash` (`hash_value`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据推送日志';

-- 数据源健康监控
CREATE TABLE `led_datasource_health` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `source_id`   BIGINT      NOT NULL,
  `status`      VARCHAR(16) NOT NULL COMMENT 'HEALTHY/DEGRADED/DOWN',
  `last_sync_at` DATETIME(3) DEFAULT NULL,
  `sync_success_rate` DECIMAL(5,2) DEFAULT NULL COMMENT '成功率%',
  `avg_latency_ms` INT        DEFAULT NULL,
  `error_count_1h` INT        NOT NULL DEFAULT 0,
  `continuous_fail` INT       NOT NULL DEFAULT 0,
  `last_error`  VARCHAR(512) DEFAULT NULL,
  `check_at`    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_source` (`source_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源健康状态';
```

---

## 五、审核域（led-review-service）

```sql
-- ========================================
-- 审核域：审核单、审核节点、审核模板
-- ========================================

-- 审核单
CREATE TABLE `led_review_record` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT      NOT NULL DEFAULT 0,
  `review_no`   VARCHAR(64) NOT NULL,
  `title`       VARCHAR(255) NOT NULL,
  `biz_type`    VARCHAR(32) NOT NULL COMMENT 'TASK/PROGRAM/SCHEDULE/EMERGENCY',
  `biz_id`      BIGINT      DEFAULT NULL,
  `content_type` VARCHAR(16) DEFAULT NULL,
  `content_version_id` BIGINT DEFAULT NULL,
  `target_desc` VARCHAR(512) DEFAULT NULL COMMENT '影响范围描述',
  `device_count` INT        NOT NULL DEFAULT 0,
  `preview_json` JSON       DEFAULT NULL COMMENT '各屏型预览结果',
  `diff_json`   JSON        DEFAULT NULL COMMENT '与上一版本差异',
  `status`      VARCHAR(16)  NOT NULL DEFAULT 'PENDING'
    COMMENT 'PENDING/APPROVED/REJECTED/CANCELED',
  `submitter_id` BIGINT      NOT NULL COMMENT '提交人（关联 sys_user.id）',
  `submit_at`   DATETIME(3)  DEFAULT NULL,
  `finish_at`   DATETIME(3)  DEFAULT NULL,
  `create_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_review_no` (`review_no`),
  KEY `idx_status` (`status`),
  KEY `idx_biz` (`biz_type`, `biz_id`),
  KEY `idx_submitter` (`submitter_id`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核单';

-- 审核节点
CREATE TABLE `led_review_node` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `review_id`   BIGINT      NOT NULL,
  `node_order`  INT         NOT NULL DEFAULT 1,
  `node_name`   VARCHAR(64) NOT NULL COMMENT '初审/复审/车间主任',
  `auditor_id`  BIGINT      DEFAULT NULL COMMENT '审核人（关联 sys_user.id）',
  `timeout_hours` INT       DEFAULT NULL COMMENT '超时小时数',
  `notified`    TINYINT     NOT NULL DEFAULT 0 COMMENT '是否已提醒',
  `status`      VARCHAR(16)  NOT NULL DEFAULT 'PENDING'
    COMMENT 'PENDING/APPROVED/REJECTED/TRANSFERRED',
  `opinion`     VARCHAR(512) DEFAULT NULL,
  `acted_at`    DATETIME(3)  DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_review` (`review_id`, `node_order`),
  KEY `idx_auditor` (`auditor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核节点';

-- 审核流程模板
CREATE TABLE `led_review_template` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT       NOT NULL DEFAULT 0,
  `template_code` VARCHAR(64) NOT NULL,
  `template_name` VARCHAR(128) NOT NULL,
  `biz_type`    VARCHAR(32)  NOT NULL,
  `nodes_json`  JSON         NOT NULL COMMENT '审核节点定义',
  `remark`      VARCHAR(500) DEFAULT NULL,
  `status`      TINYINT      NOT NULL DEFAULT 1,
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_template` (`tenant_id`, `template_code`),
  KEY `idx_biz_type` (`biz_type`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核流程模板';
```

---

## 六、监控域（led-monitor-service）

```sql
-- ========================================
-- 监控域：内容快照、状态采样、告警规则、设备统计
-- ========================================

-- 内容快照（留痕核心表，3个月后归档）
CREATE TABLE `led_trace_snapshot` (
  `id`           BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`    BIGINT      NOT NULL DEFAULT 0,
  `snapshot_no`  VARCHAR(64) NOT NULL,
  `task_id`      BIGINT      DEFAULT NULL,
  `device_task_id` BIGINT    DEFAULT NULL,
  `device_id`    BIGINT      NOT NULL,
  `device_code`  VARCHAR(64) NOT NULL,
  `screen_model_id` BIGINT   NOT NULL,
  `channel`      VARCHAR(16) NOT NULL,
  `rendered_content_json` JSON NOT NULL COMMENT '★ 最终上屏内容',
  `program_version_id` BIGINT DEFAULT NULL,
  `binding_id`   BIGINT      DEFAULT NULL,
  `source_data_json` JSON    DEFAULT NULL,
  `variable_values_json` JSON DEFAULT NULL,
  `review_id`    BIGINT      DEFAULT NULL,
  `operator_id`  BIGINT      DEFAULT NULL COMMENT '操作人（关联 sys_user.id）',
  `operator_name` VARCHAR(64) DEFAULT NULL,
  `result`       TINYINT      NOT NULL DEFAULT 1 COMMENT '1成功 0失败',
  `error_msg`    VARCHAR(512) DEFAULT NULL,
  `retain_until` DATE         DEFAULT NULL COMMENT '留存到期日',
  `archived`     TINYINT      NOT NULL DEFAULT 0,
  `create_time`  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_snapshot_no` (`snapshot_no`),
  KEY `idx_device_time` (`device_id`, `create_time`),
  KEY `idx_task` (`task_id`),
  KEY `idx_retain` (`retain_until`, `archived`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容快照（留痕核心表）';

-- 历史归档表
CREATE TABLE `led_trace_snapshot_archive` LIKE `led_trace_snapshot`;

-- 状态采样（按月分区，保留6个月）
CREATE TABLE `led_monitor_status_sample` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `device_id`   BIGINT      NOT NULL,
  `online_status` TINYINT   NOT NULL,
  `on_off_status` TINYINT   DEFAULT NULL,
  `brightness`  TINYINT     DEFAULT NULL,
  `temperature1` DECIMAL(6,2) DEFAULT NULL,
  `temperature2` DECIMAL(6,2) DEFAULT NULL,
  `humidity`    DECIMAL(6,2) DEFAULT NULL,
  `pm25`        INT         DEFAULT NULL,
  `raw_json`    JSON        DEFAULT NULL,
  `sampled_at`  DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`, `sampled_at`),
  KEY `idx_device` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='状态采样（按月分区）'
PARTITION BY RANGE (TO_DAYS(`sampled_at`)) (
  PARTITION p202601 VALUES LESS THAN (TO_DAYS('2026-02-01')),
  PARTITION p202602 VALUES LESS THAN (TO_DAYS('2026-03-01')),
  PARTITION p202603 VALUES LESS THAN (TO_DAYS('2026-04-01')),
  PARTITION p202604 VALUES LESS THAN (TO_DAYS('2026-05-01')),
  PARTITION p202605 VALUES LESS THAN (TO_DAYS('2026-06-01')),
  PARTITION p202606 VALUES LESS THAN (TO_DAYS('2026-07-01')),
  PARTITION pmax VALUES LESS THAN MAXVALUE
);

-- 设备日度统计
CREATE TABLE `led_monitor_device_stats` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT,
  `device_id`   BIGINT   NOT NULL,
  `stat_date`   DATE     NOT NULL,
  `online_rate` DECIMAL(5,2) DEFAULT NULL COMMENT '在线率%',
  `avg_brightness` TINYINT DEFAULT NULL,
  `avg_temperature` DECIMAL(6,2) DEFAULT NULL,
  `max_temperature` DECIMAL(6,2) DEFAULT NULL,
  `alarm_count` INT     NOT NULL DEFAULT 0,
  `task_count`  INT     NOT NULL DEFAULT 0,
  `success_rate` DECIMAL(5,2) DEFAULT NULL,
  `avg_response_ms` INT DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_device_date` (`device_id`, `stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备日度统计';

-- 告警规则
CREATE TABLE `led_monitor_alarm_rule` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT      NOT NULL DEFAULT 0,
  `rule_name`   VARCHAR(128) NOT NULL,
  `rule_type`   VARCHAR(32) NOT NULL COMMENT 'OFFLINE/TEMP/HUMIDITY/FAIL_RATE',
  `target_type` TINYINT     NOT NULL DEFAULT 3 COMMENT '1分组 2屏型 3全部',
  `target_ids`  JSON        DEFAULT NULL,
  `condition_json` JSON     NOT NULL COMMENT '阈值条件',
  `duration_sec` INT        NOT NULL DEFAULT 0,
  `level`       VARCHAR(16)  NOT NULL DEFAULT 'WARN' COMMENT 'INFO/WARN/CRITICAL',
  `notify_type` VARCHAR(32)  DEFAULT NULL COMMENT 'WECHAT/DINGTALK/SMS',
  `notify_target` VARCHAR(512) DEFAULT NULL,
  `status`      TINYINT     NOT NULL DEFAULT 1,
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警规则';

-- 告警记录
CREATE TABLE `led_monitor_alarm_record` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `tenant_id`   BIGINT      NOT NULL DEFAULT 0,
  `rule_id`     BIGINT      DEFAULT NULL,
  `device_id`   BIGINT      DEFAULT NULL,
  `alarm_type`  VARCHAR(32) NOT NULL,
  `level`       VARCHAR(16)  NOT NULL,
  `content`     VARCHAR(512) NOT NULL,
  `status`      VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/RECOVERED',
  `active_at`   DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `recover_at`  DATETIME(3)  DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_device` (`device_id`, `status`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警记录';
```

---

## 七、Sender 节点管理

```sql
-- ========================================
-- Sender 节点注册表（用于服务发现和负载均衡）
-- ========================================

CREATE TABLE `led_sender_node` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `node_id`     VARCHAR(64) NOT NULL COMMENT '节点标识',
  `node_name`   VARCHAR(128) DEFAULT NULL,
  `ip_address`  VARCHAR(64) NOT NULL,
  `port`        INT         NOT NULL,
  `status`      VARCHAR(16) NOT NULL DEFAULT 'UP' COMMENT 'UP/DOWN/BUSY',
  `provider_support` JSON   DEFAULT NULL COMMENT '支持的品牌["LXD","BX"]',
  `concurrent_limit` INT    NOT NULL DEFAULT 32,
  `current_load` INT        NOT NULL DEFAULT 0,
  `last_heartbeat_at` DATETIME(3) NOT NULL,
  `registered_at` DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_node_id` (`node_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Sender节点注册';
```

---

## 八、与 EasyWing Platform 集成

### 1. 依赖配置（pom.xml）

```xml
<parent>
    <groupId>com.easywing.platform</groupId>
    <artifactId>easywing-platform-parent</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</parent>

<dependencies>
    <!-- Web + OpenAPI + RFC 9457 -->
    <dependency>
        <groupId>com.easywing.platform</groupId>
        <artifactId>easywing-boot-starter-web</artifactId>
    </dependency>
    
    <!-- OAuth2.1 资源服务器 -->
    <dependency>
        <groupId>com.easywing.platform</groupId>
        <artifactId>easywing-boot-starter-security-oauth2</artifactId>
    </dependency>
    
    <!-- OpenTelemetry 可观测性 -->
    <dependency>
        <groupId>com.easywing.platform</groupId>
        <artifactId>easywing-boot-starter-otel</artifactId>
    </dependency>
    
    <!-- Resilience4j 容错 -->
    <dependency>
        <groupId>com.easywing.platform</groupId>
        <artifactId>easywing-boot-starter-resilience4j</artifactId>
    </dependency>
    
    <!-- 多级缓存 -->
    <dependency>
        <groupId>com.easywing.platform</groupId>
        <artifactId>easywing-boot-starter-cache</artifactId>
    </dependency>
    
    <!-- 消息驱动 -->
    <dependency>
        <groupId>com.easywing.platform</groupId>
        <artifactId>easywing-boot-starter-messaging</artifactId>
    </dependency>
    
    <!-- 数据访问 -->
    <dependency>
        <groupId>com.easywing.platform</groupId>
        <artifactId>easywing-boot-starter-data</artifactId>
    </dependency>
    
    <!-- Feign 声明式客户端 -->
    <dependency>
        <groupId>com.easywing.platform</groupId>
        <artifactId>easywing-boot-starter-feign</artifactId>
    </dependency>
</dependencies>
```

### 2. 调用系统服务（Feign Client）

```java
// LED 设备服务调用系统服务
@FeignClient(name = "easywing-platform-system", path = "/system")
public interface SystemServiceClient {
    
    /**
     * 获取用户信息
     */
    @GetMapping("/users/{userId}")
    SysUserVO getUser(@PathVariable Long userId);
    
    /**
     * 获取部门信息
     */
    @GetMapping("/depts/{deptId}")
    SysDeptVO getDept(@PathVariable Long deptId);
    
    /**
     * 获取字典数据
     */
    @GetMapping("/dict/data/type/{dictType}")
    List<SysDictDataVO> getDictDataByType(@PathVariable String dictType);
    
    /**
     * 记录操作日志
     */
    @PostMapping("/oper-logs")
    void saveOperLog(@RequestBody SysOperLog operLog);
}
```

### 3. 使用平台注解

```java
@RestController
@RequestMapping("/led/devices")
public class LedDeviceController {
    
    // 使用平台操作日志注解（自动记录到 sys_oper_log）
    @Log(title = "设备管理", businessType = BusinessType.INSERT)
    @PostMapping
    public ResponseEntity<Long> createDevice(@RequestBody LedDeviceDTO dto) {
        // 自动记录操作日志到平台
        return ResponseEntity.ok(deviceService.create(dto));
    }
    
    // 使用 OAuth2 权限控制
    @PreAuthorize("hasAuthority('led:device:edit')")
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateDevice(
        @PathVariable Long id, 
        @RequestBody LedDeviceDTO dto) {
        deviceService.update(id, dto);
        return ResponseEntity.ok().build();
    }
}
```

### 4. 实体继承平台基类

```java
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("led_device_info")
public class LedDeviceInfo extends BaseEntity {
    // BaseEntity 自动提供：
    // - tenant_id（租户ID）
    // - create_by、create_time
    // - update_by、update_time
    // - deleted
    
    private String deviceCode;
    private String deviceName;
    private Long deptId;  // 关联 sys_dept.id
    // ...其他业务字段
}
```

### 5. 配置文件（application.yml）

```yaml
spring:
  application:
    name: led-device-service
  cloud:
    nacos:
      discovery:
        server-addr: ${NACOS_SERVER:localhost:8848}
      config:
        server-addr: ${NACOS_SERVER:localhost:8848}
        file-extension: yml
        
# EasyWing Platform 配置
easywing:
  security:
    oauth2:
      resource-server:
        jwt:
          issuer-uri: http://localhost:9000
  observability:
    otel:
      enabled: true
      endpoint: http://localhost:4317
  resilience4j:
    circuitbreaker:
      enabled: true
      failure-rate-threshold: 50
```

---

## 九、数据字典定义（存储到 sys_dict_data）

```sql
-- LED 业务字典（通过系统服务 API 写入）
INSERT INTO sys_dict_data (dict_type, dict_label, dict_value, dict_sort) VALUES
-- 设备状态
('led_device_status', '离线', '0', 1),
('led_device_status', '在线', '1', 2),
('led_device_status', '未知', '2', 3),

-- 品牌类型
('led_provider_code', '灵信', 'LXD', 1),
('led_provider_code', 'BX', 'BX', 2),

-- 颜色类型
('led_color_type', '单色', '1', 1),
('led_color_type', '双色', '2', 2),
('led_color_type', '三色', '3', 3),
('led_color_type', '全彩', '4', 4),

-- 通道类型
('led_channel', '节目', 'PROGRAM', 1),
('led_channel', '动态区', 'DYNAMIC', 2),
('led_channel', '语音', 'VOICE', 3),
('led_channel', '二维码', 'QR', 4),

-- 任务状态
('led_task_status', '待审核', 'PENDING', 1),
('led_task_status', '已批准', 'APPROVED', 2),
('led_task_status', '已驳回', 'REJECTED', 3),
('led_task_status', '队列中', 'QUEUED', 4),
('led_task_status', '执行中', 'RUNNING', 5),
('led_task_status', '已完成', 'DONE', 6),
('led_task_status', '部分成功', 'PARTIAL', 7),
('led_task_status', '失败', 'FAILED', 8);
```

---

## 十、性能优化建议

| 优化项 | 策略 | 说明 |
|---|---|---|
| 读写分离 | 主库写，从库读 | 利用平台动态数据源能力 |
| 多级缓存 | Redis + Caffeine | 使用 `easywing-boot-starter-cache` |
| 消息队列 | RabbitMQ | 使用 `easywing-boot-starter-messaging` |
| 熔断限流 | Resilience4j | 使用 `easywing-boot-starter-resilience4j` |
| 可观测性 | OpenTelemetry | 自动追踪、指标、日志关联 |
| 虚拟线程 | Java 21+ | 使用 `easywing-boot-starter-virtual-thread` |

---

## 十一、部署架构

```
                        ┌─────────────────┐
                        │   API Gateway   │
                        │   (Platform)    │
                        └────────┬────────┘
                                 │
                ┌────────────────┼────────────────┐
                │                │                │
         ┌──────▼──────┐  ┌─────▼─────┐  ┌─────▼─────┐
         │ System      │  │ LED       │  │ LED       │
         │ Service     │  │ Device    │  │ Content   │
         │ (Platform)  │  │ Service   │  │ Service   │
         └─────────────┘  └───────────┘  └───────────┘
                │                │                │
                └────────────────┼────────────────┘
                                 │
                        ┌────────▼────────┐
                        │     Nacos       │
                        │  (Discovery)    │
                        └─────────────────┘
                                 │
                        ┌────────▼────────┐
                        │   RabbitMQ      │
                        └────────┬────────┘
                                 │
                        ┌────────▼────────┐
                        │ Sender Cluster  │
                        │  (LXD + BX)     │
                        └─────────────────┘
```

---

## 十二、开发清单

### Phase 0：环境准备
- [ ] 搭建 EasyWing Platform 基础设施（Nacos、MySQL、Redis、RabbitMQ）
- [ ] 启动 `easywing-platform-system` 服务
- [ ] 配置 OAuth2 认证服务器

### Phase 1：设备管理服务
- [ ] 创建 `led-device-service` 模块
- [ ] 实现设备 CRUD + 心跳监控
- [ ] 集成平台 OAuth2、OpenTelemetry、Resilience4j

### Phase 2：内容管理服务
- [ ] 创建 `led-content-service` 模块
- [ ] 实现素材库 + 节目编排
- [ ] 对接 OSS（阿里云/MinIO）

### Phase 3：调度服务
- [ ] 创建 `led-scheduler-service` 模块
- [ ] 实现任务队列 + 批量发布
- [ ] 集成 RabbitMQ

### Phase 4：Sender 集群
- [ ] 独立 Java 应用（非 Spring Boot）
- [ ] 加载灵信 + BX SDK（.so 隔离）
- [ ] 实现任务消费者

### Phase 5：数据源服务
- [ ] 创建 `led-datasource-service` 模块
- [ ] MES/ERP 数据接入
- [ ] 防刷屏引擎

### Phase 6：审核 + 监控服务
- [ ] 审核流程引擎
- [ ] 监控大盘 + 告警

---

## 十三、FAQ

### Q1：为什么不在 LED 平台重新建用户表？
**A**：复用 `easywing-platform-system` 的用户体系，实现统一认证授权，避免重复建设。通过 Feign 调用系统服务获取用户信息。

### Q2：操作日志怎么记录？
**A**：使用平台提供的 `@Log` 注解，自动记录到 `sys_oper_log` 表。也可通过 Feign 调用 `SystemServiceClient.saveOperLog()` 手动记录。

### Q3：租户隔离怎么实现？
**A**：所有表继承 `BaseEntity`，包含 `tenant_id` 字段。平台自动在 SQL 拦截器中注入租户条件。

### Q4：如何使用平台的多级缓存？
**A**：引入 `easywing-boot-starter-cache`，使用 `@Cacheable`、`@CacheEvict` 等注解，自动使用 Redis + Caffeine 二级缓存。

### Q5：Sender 集群怎么部署？
**A**：Sender 是独立 Java 应用（非 Spring Boot），通过 RabbitMQ 消费任务，加载 .so 文件执行。部署在 LED 屏所在网络环境。

---

**文档版本：** v2.1  
**更新日期：** 2026-01-15  
**基于框架：** EasyWing Platform v1.0.0  
**维护人员：** LED 中控平台开发组
