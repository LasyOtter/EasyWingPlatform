# 历史数据迁移工具

原系统为 SQL Server `sskscm`，新系统为 MySQL `scm`。
本目录提供可执行的迁移链路，**已用真实数据验证通过**（2026-12-13 试迁移 101 行，中文/UUID/日期均正确）。

## 现状

| 项 | 原库 | 新库 |
|---|---|---|
| 设计档案 `DS_Design` | 20542 | 3（测试数据） |
| 商品 SKC `DS_ItemSkc` | 27022 | 少量测试 |
| 采购单头 `PO_ProductHeader` | 23268 | 少量测试 |
| 采购行 `PO_ProductLine` | 31184 | — |
| 入库单头 `PDC_StorageOrderHeader` | 53261 | — |
| 物料 `MTR_Materiel` | 23523 | — |
| 供应商 `VD_Vendor` | 4157 | — |

两库款号无交集，因此此前「按款号回填」不可行；必须整表迁移。

## 为什么不用 LOAD DATA LOCAL INFILE

目标 MySQL 的 `local_infile = 0`，改配置需要 DBA 权限。
本工具改为「导出 CSV → 生成分批 INSERT」，可控且幂等。

## 迁移步骤（以设计档案为例）

```bash
cd sql/migrate

# 1) 导出（SQL Server → CSV，注意 -f 65001 指定 UTF-8）
sqlcmd -S localhost -d sskscm -E -h -1 -s"," -W -f 65001 \
  -i "H:\workspace\SCM\EasyWingPlatform\easywing-platform-scm\sql\migrate\01-export-design.sql" \
  > design_raw.csv

# 2) 转码（sqlcmd 实际输出为 GBK，必须转 UTF-8，否则中文乱码）
python -c "raw=open('design_raw.csv','rb').read(); open('design_utf8.csv','w',encoding='utf-8',newline='').write(raw.decode('gbk',errors='replace'))"

# 3) 生成分批 INSERT（500 行/批，ON DUPLICATE KEY UPDATE 保证幂等）
python gen_insert.py design_utf8.csv design_insert.sql DS_Design \
  "Id,IsEnabled,OrgId,OrganizationId,BrandCode,DesignCode,DesignYear,DesignSeason,Band,BandId,Designer,DesignerOrgId,DesignDate,PlanNewDate,Platform,Positioning,SELevel,StyleType1,ItemSpu,DevCategory,ProcessCategory,StyleDesc,SizeGroup,DsTargetCost,Remark,CreateBy,CreateDate,ModifyDate"

# 4) 导入（必须指定 utf8mb4，否则中文写坏）
mysql -uroot -p --default-character-set=utf8mb4 scm < design_insert.sql
```

## 表结构差异（已核对）

`DS_Design`：原库 122 列，新库 103 列，其中 103 列同名。

- 原库独有（不迁移）：`*Bak*` 备份列、`NkDs*`、`WxDsFZKSXJ`、`WxDsMBML`、
  `WxDsMLSC`、`WxDsSYDX`、`WxDsWXFG`、`WxDsZBLL`、`WxDsZBLLCFHL`、
  `PhySoftIndex`、`S_DevDs_Color`、`StyleType2`、`StyleType3`
- 新库独有（迁移后按业务补齐）：`DesignCodeNew`、`DesignStatus`、`TechBaseSizeName`

## 组织 / 品牌 / 波段：已从原库迁移完成（无需业务方提供）

这三类主数据原本被列为「待业务方提供」，实际核对后发现**原库就有完整数据**，已直接迁移：

| 表 | 原库 | 新库 | 说明 |
|---|---|---|---|
| `sys_organization` | 7 | **7** | 品牌/业务实体：熙世界、歌美瑞、小熙世界、品牌共用、歌美瑞-唯品会、薇作WEI ZUO、测试品牌 |
| `sys_org` | 31 | **31** | 组织树：云格服饰(30) → 总经办/财务部/人事行政部/运营中心/品牌部… |
| `ds_banddata` | 230 | **230** | 波段档案，含名称与编码 |
| `BASE_Region` | 3524 | **3524** | 省/市地区表（parent_id 链路完整，一级为「中国」）；供应商省份/城市与「城市名」联动校验依赖此表 |

## 账号体系统一（方案 A）：SYS_Member → 平台 sys_user

账号主数据已统一到平台 `maku_boot.sys_user`，SCM 不再使用本地 `SYS_Member` 作为账号来源。
迁移时 `run_migration.py` 会自动执行 `migrate_members_to_platform_users()`，把原成员映射为平台用户的
`scm_*` 业务列：

| 原字段 | 目标列 | 说明 |
|---|---|---|
| `UserName` | `username` | 平台登录名（**需唯一索引**，已补 `uk_sys_user_username`） |
| `FullName` | `real_name` | 姓名 |
| `IsEnabled` | `status` | 1→1 启用、0→0 停用 |
| `VdId` | `scm_vd_id` | **非空即供应商门户用户**，数据隔离依据 |
| `OrgId` | `scm_org_id` | SCM 组织树 |
| `DesignerIdtfCode` / `Code2` | `scm_designer_code` / `_code2` | 设计师代号 |
| `Id` | `scm_member_id` | 原成员主键，用于对账 |

映射使用 `ON DUPLICATE KEY UPDATE`，只更新 SCM 列，**不覆盖平台的密码、状态与角色**。
可用 `python run_migration.py --only SYS_Member` 单独执行（需先导出 `SYS_Member.csv`）。

> `BASE_Region` 原库为 `IDENTITY`，新库早期建表缺少自增，已补 `AUTO_INCREMENT` 并同步 `scm-schema.sql`；
> 该表已纳入 `run_migration.py` 主数据段（顺序在 `sys_org` 之后），可用 `python run_migration.py --only BASE_Region` 单独补数。

迁移脚本：`02-export-org.sql`、`03-export-org-tree.sql`、`04-export-band.sql` + `gen_insert.py`。

### 波段映射的真相（重要）

**不能用「编码 → 名称」一对一映射**。实测发现编码按年重复使用，同年同编码也对应多个名称：

```
2019 / 01A → 春2-实体 / 春2-线下 / 春5-线上
2018 / 03A → 春9 / 秋7-实体 / 秋1-共用 / 夏3
```

原因是同一编码在不同销售渠道（线上/实体/共用/唯品会）下有不同波段档案。

**正确映射路径**（与原系统 `DesignController.cs` 一致）：

```
DS_Design.BandId (GUID)  →  ds_banddata.Id  →  ds_banddata.DsBand (名称)
```

- 原系统 `Band` 字段可能存 GUID 也可能存编码，代码里用 `Guid.TryParse` 判断。
- 实际数据中 `Band` 全部是编码（17907 条），`BandId` 有 8572 条 GUID。
- 因此：**`BandId` 有值 → 按 Id 关联取名称；`BandId` 为空 → 只能显示编码。**

已验证：`BandId → Id → DsBand` 链路正确（如 `6ca6c4e3…` → `07A` → "秋1-线上"）。

## 款式类型三级（StyleType1/2/3）：已补列并迁移

原库 `DS_Design` 有三个款式类型列，均指向 `BASE_StyleType.Id`：

| 列 | 原库类型 | 填充率 | 新库处理 |
|---|---|---|---|
| `StyleType1` | `nchar(36)` | 20542 | 已有 |
| `StyleType2` | `nchar(36)` | 20535 | **新增列** |
| `StyleType3` | `nchar(36)` | 20534 | **新增列** |

层级关系由 `BASE_StyleType.LevelNum` 决定（1/2/3），原库分布：1 级 4 条、2 级 54 条、3 级 190 条、未标层级 66 条。

**已完成的处理**：

1. `BASE_StyleType` 补 `LevelNum` 列，迁移 314 条字典数据
2. `DS_Design` 补 `StyleType2`、`StyleType3` 两列
3. 回填设计档案的二级/三级类型（20535 / 20534 条，与原库一致）

**验证结果**（三层关联正确，零孤儿）：

```
S24DST101003  成衣 → T恤 → 中袖T恤
T230517-11    成衣 → 西装 → 常规西装
```

相关脚本：`05-export-style-type.sql`（字典导出）、`06-export-design-styletype.sql`（设计表两列导出）。

## 仍需业务确认的映射

1. **主键**：原库 GUID 大写，新库统一转小写（已在小写化处理中完成）。

## 迁移顺序建议

严格按外键依赖顺序：

```
sys_organization / VD_Vendor / BASE_Color / BASE_MaterielType
  → MTR_Materiel → MTR_MaterielCode → MTR_VdMateriel
  → DS_Design → DS_ItemSkc
  → DS_DevBomHeader/Line → DS_ItemBomHeader/Line
  → PO_ProductHeader/Line → PDC_OrderAllot
  → PDC_StorageOrderHeader/Line → MTR_Inventory/Transaction
  → FNC_CostAccountHeader/Line → FNC_AccountHeader/Line
```

## 迁移后必做校验

运行 `python verify.py`，自动完成：

1. 行数对比（原库 vs 新库，要求新库 ≥ 原库）
2. 主键完整性（`IS NULL OR = ''`）
3. 中文抽检（`Designer` 字段中文计数）
4. 关联孤儿数（采购行→SKC、设计→波段）

另外需人工确认：

5. 金额精度：`DECIMAL(18,3)` 截断是否造成尾差

## 一键迁移（推荐）

```bash
cd sql/migrate

# 1) 演练（强烈建议先在独立库跑通）
mysql -uroot -p -e "DROP DATABASE IF EXISTS scm_migrate_test; CREATE DATABASE scm_migrate_test DEFAULT CHARSET utf8mb4"
mysqldump -uroot -p --no-data --skip-triggers scm > struct.sql
mysql -uroot -p scm_migrate_test < struct.sql
python run_migration.py --db scm_migrate_test
SCM_DB=scm_migrate_test python verify.py

# 2) 正式迁移（原库停写后）
bash run_migration_window.sh
# 等价于：python run_migration.py && python verify.py
```

`run_migration_window.sh` 是窗口执行入口：先迁移再校验，任一步失败都会明确提示原因。
`run_migration.py` 自动完成：导出 → 编码探测 → 转 UTF-8 → 生成分批 INSERT → 导入 →
回填款式类型 → 把原 `SYS_Member` 映射到平台 `sys_user`。

`verify.py` 覆盖全部 29 张迁移表 + 账号映射行数，并校验主键完整性、
中文落库、采购行孤儿 SKC、设计档案孤儿波段、用户孤儿供应商绑定。

### 实测结果（2026-12-13 完整演练）

| 指标 | 值 |
|---|---|
| 表数 | 28 |
| 总行数 | **1,418,368** |
| 耗时 | **4 分 21 秒** |
| 行数差异 | **0**（28/28 完全一致） |

## 迁移中踩到的 6 个坑（都已在脚本中修复）

### 1. 数值列不能做字符串 REPLACE

SQL Server 会报「从数据类型 varchar 转换为 numeric 时出错」，
导致 `FNC_AccountHeader` 只导出 2 行（实际 982 行）。

**修复**：按 `INFORMATION_SCHEMA` 的 DATA_TYPE 分三路处理——
数值直接 `CONVERT(VARCHAR)`、日期 `CONVERT(...,120)`、字符串才做逗号转义。

### 2. 换行符必须单独替换 CR 和 LF

只替换 `CHAR(13)+CHAR(10)` 组合不够。单独 CR 或 LF 同样会把一条记录拆成两行，
实测 `PO_ProductLine` 有 2 行因此变成 29/37 个字段（正常 65）。

**修复**：`REPLACE(REPLACE(REPLACE(...CHAR(13),' '),CHAR(10),' '),CHAR(9),' ')`。

### 3. `AuditStep` / `AuditStepNext` 是文本不是数字

原库是 `nvarchar(50)`，值是「一审」「二审」这类文本。
按 INT 建列会报 `Incorrect integer value: '一审'`。

**修复**：新库改为 `VARCHAR(50)`。

### 4. `AuditUser` 长度不够

原库是 `nvarchar(MAX)`，按 `VARCHAR(50)` 建会报 `Data too long`。

**修复**：扩到 `VARCHAR(500)`。

### 5. `Rank` 是 MySQL 保留字

INSERT 列名裸写 `Rank` 会报 1064 语法错误。

**修复**：`gen_insert.py` 对所有列名统一加反引号。

### 6. `sqlcmd` 输出编码逐文件不同

同一批导出里，`sys_organization` 是 GBK、`BASE_StyleType` 是 UTF-8。
写死一个编码必然有一半乱码。

**修复**：`normalize_encoding()` 逐文件先试 UTF-8 再退 GBK。

## 孤儿数据说明

迁移后存在少量关联孤儿，**均为源库原生问题，非迁移引入**：

| 检查项 | 数量 | 说明 |
|---|---|---|
| 采购行 → SKC 孤儿 | 4 | 源库同样 4 条 |
| BOM 行 → 头孤儿 | 493 | 源库同样 493 条 |
| 设计 → 波段孤儿 | 2 | `BandId` 指向已删除的波段档案 |

这些是原系统历史删除留下的悬空引用，迁移忠实还原，不擅自清理。
正式迁移后如需清理，应作为独立的数据治理任务单独评估。

## 执行窗口：实测数据与建议

### 实测迁移速度

| 数据量 | 耗时 |
|---|---|
| 设计档案 20542 行（6 MB INSERT 脚本） | **1.7 秒** |
| 组织 + 组织树 + 波段 268 行 | 不到 1 秒 |

全库约 20 万行核心数据，按此速率**总导入时间在 1 分钟内**。
瓶颈不在数据库，而在导出与转码环节（`sqlcmd` 导出 20542 行约 30 秒）。

### 建议的执行窗口安排

| 阶段 | 内容 | 预计耗时 | 是否可在线 |
|---|---|---|---|
| T-1 天 | 导出全部核心表 CSV 并转码 | 30 分钟 | 可在线（只读原库） |
| T-1 天 | 在**独立库** `scm_migrate_test` 完整演练一遍 + 跑 `verify.py` | 30 分钟 | 可在线 |
| T 日 | 停写新系统（停 9 个服务或切只读） | — | 需停机 |
| T 日 | 导入全部表 | 约 5 分钟 | — |
| T 日 | 跑 `verify.py` + 人工抽检 | 20 分钟 | — |
| T 日 | 恢复新系统写入 | — | — |

**建议窗口：2 小时**（含 30 分钟缓冲），选在业务低峰（夜间或周末）。

### 停机前必须确认

1. `StyleType2` / `StyleType3` 如何处理（新库无此列）
2. 组织/品牌迁移后，新系统里的测试数据是否需要清除
3. 迁移当天的增量数据（原库仍在产生）如何补——建议：原库停写 → 全量导出 → 导入，
   而不是增量同步（增量同步需要变更捕获，成本远高于一次全量）。

### 已验证结论

- 迁移工具可用，20542 行真实数据导入成功，中文/UUID/日期/关联全部正确
- 主数据（组织 7 / 组织树 31 / 波段 230）已实际导入新库
- 设计档案已试迁移 20542 行并验证，验证后回滚为测试数据（避免影响自动化测试）
