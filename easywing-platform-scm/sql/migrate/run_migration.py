#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
历史数据迁移 · 一键编排（原库停写后全量导出 → 导入新库）

前提：
  1. 原库 sskscm 已停写（本脚本不做增量捕获）
  2. sqlcmd / mysql 在 PATH 中，Windows 认证可连原库
  3. 目标库 scm 已建表（结构与原库同名列兼容）

用法：
  python run_migration.py              # 全量迁移
  python run_migration.py --only DS_Design,PO_ProductHeader   # 只迁指定表
  python run_migration.py --dry-run    # 只导出不导入

设计要点：
  - 按外键依赖顺序迁移（主数据 → 设计 → 商品 → BOM → 采购 → 生产 → 库存 → 财务）
  - 每张表：导出 CSV → 探测编码 → 转 UTF-8 → 生成 INSERT → 导入
  - 列取「原库与新库同名交集」，新库独有列走默认值，原库独有列丢弃
  - 主键统一转小写；`Rank` 等保留字由 gen_insert.py 加反引号
"""
import csv
import os
import subprocess
import sys

WORK_DIR = os.path.dirname(os.path.abspath(__file__))
# MySQL 凭据从环境变量读取，避免把口令硬编码进仓库
MYSQL_USER = os.environ.get('SCM_MYSQL_USER', 'root')
MYSQL_PWD = os.environ.get('SCM_MYSQL_PASSWORD', '')
CSV_DIR = os.path.join(WORK_DIR, '_work')

# 目标库（可用 --db 覆盖，用于演练库）
TARGET_DB = 'scm'

# (表名, 主键列, 迁移顺序说明)
# 顺序严格按依赖：被引用的表在前
PLAN = [
    # 1. 主数据
    ('sys_organization', 'OrganizationId'),
    ('sys_org', 'OrgId'),
    ('BASE_Region', 'Id'),   # 省/市地区：供应商省份/城市与城市名校验依赖
    ('BASE_StyleType', 'Id'),
    ('ds_banddata', 'Id'),
    ('VD_Vendor', 'Id'),
    ('MTR_Materiel', 'Id'),
    ('MTR_MaterielCode', 'Id'),
    ('MTR_VdMateriel', 'Id'),
    ('CST_VdMtrPrice', 'Id'),
    # 2. 设计
    ('DS_Design', 'Id'),
    ('DS_ItemSkc', 'Id'),
    ('DS_DevBomHeader', 'HeadId'),
    ('DS_DevBomLine', 'LineId'),
    ('CST_ProcessCost', 'Id'),
    # 3. 商品 BOM
    ('DS_ItemBomHeader', 'HeadId'),
    ('DS_ItemBomLine', 'LineId'),
    # 4. 采购
    ('PO_ProductHeader', 'HeadId'),
    ('PO_ProductLine', 'LineId'),
    # 5. 生产
    ('PDC_OrderAllot', 'Id'),
    ('PDC_CutOrder', 'Id'),
    ('PDC_StorageOrderHeader', 'HeadId'),
    ('PDC_StorageOrderLine', 'LineId'),
    # 6. 库存
    ('MTR_Inventory', 'Id'),
    ('MTR_Transaction', 'Id'),
    # 7. 财务
    ('FNC_CostAccountHeader', 'HeadId'),
    ('FNC_CostAccountLine', 'LineId'),
    ('FNC_AccountHeader', 'HeadId'),
    ('FNC_AccountLine', 'LineId'),
]

# 原库有、新库无，或语义不一致，需显式排除的列
SKIP_COLS = {
    'DS_Design': {'StyleType2', 'StyleType3'},  # 单独用 UPDATE 回填，避免大批量 INSERT 过宽
}

# 列名模式排除（新库无对应列，且属于可重算的聚合值或历史备份）
SKIP_PATTERNS = [
    'S_',          # S_ 前缀：视图聚合列（库存/销量/在途等实时可算）
    'Bak',         # 历史备份列（PlanNewDate_Bak20211103 等）
    'NkDs',        # 旧款设计扩展字段，新库未建模
    'WxDs',        # 薇作扩展字段，新库未建模
]


def should_skip_column(col):
    """判断某列是否应排除在迁移之外"""
    low = col.lower()
    for p in SKIP_PATTERNS:
        if p.startswith('S_') and low.startswith('s_'):
            # 例外：S_ItemClass 是真实品类数据，必须迁
            return low != 's_itemclass'
        if p.lower() in low:
            return True
    return False


def run(cmd, **kw):
    return subprocess.run(cmd, capture_output=True, **kw)


def old_columns(table):
    q = ("SET NOCOUNT ON; SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS "
         "WHERE TABLE_NAME='%s' ORDER BY ORDINAL_POSITION" % table)
    r = run(['sqlcmd', '-S', 'localhost', '-d', 'sskscm', '-E', '-h', '-1', '-W', '-Q', q])
    out = r.stdout.decode('gbk', errors='replace')
    return [l.strip() for l in out.splitlines() if l.strip()]


def old_column_types(table):
    """返回 {列名小写: 数据类型}，用于区分数值/日期/字符串"""
    q = ("SET NOCOUNT ON; SELECT COLUMN_NAME + '|' + DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS "
         "WHERE TABLE_NAME='%s'" % table)
    r = run(['sqlcmd', '-S', 'localhost', '-d', 'sskscm', '-E', '-h', '-1', '-W', '-Q', q])
    out = r.stdout.decode('gbk', errors='replace')
    types = {}
    for line in out.splitlines():
        line = line.strip()
        if '|' in line:
            name, dtype = line.split('|', 1)
            types[name.strip().lower()] = dtype.strip().lower()
    return types


def new_columns(table):
    q = ("SELECT column_name FROM information_schema.columns "
         "WHERE table_schema='%s' AND table_name='%s'" % (TARGET_DB, table))
    r = run(['mysql', '-u' + MYSQL_USER, *((['-p' + MYSQL_PWD]) if MYSQL_PWD else []), '-N', '-e', q, TARGET_DB])
    out = r.stdout.decode('utf-8', errors='replace')
    return {l.strip().lower() for l in out.splitlines() if l.strip()}


def pk_columns(table, pk):
    """主键可能是复合的，这里简化：单主键按约定，复合表用全部列"""
    return pk


NUMERIC_TYPES = {'decimal', 'numeric', 'float', 'real', 'money', 'smallmoney',
                 'int', 'bigint', 'smallint', 'tinyint', 'bit'}
DATE_TYPES = {'datetime', 'datetime2', 'smalldatetime', 'date', 'time'}


def build_select(table, cols):
    """按真实列类型生成 SELECT 表达式。

    关键：数值列绝不能做字符串 REPLACE —— SQL Server 会报
    「从数据类型 varchar 转换为 numeric 时出错」。实测 FNC_AccountHeader 因此只导出 2 行。
    """
    types = old_column_types(table)
    parts = []
    for c in cols:
        low = c.lower()
        dtype = types.get(low, '')
        if dtype in NUMERIC_TYPES:
            # 数值：直接输出，NULL 保持 NULL（gen_insert 会转成 NULL）
            parts.append("ISNULL(CONVERT(VARCHAR(50), [%s]), 'NULL')" % c)
        elif dtype in DATE_TYPES:
            parts.append("ISNULL(CONVERT(VARCHAR(19), [%s], 120), 'NULL')" % c)
        elif low in ('id', 'headid', 'lineid', 'organizationid', 'orgid') or low.endswith('id'):
            # GUID/标识列：转小写并去空白
            parts.append("LOWER(CONVERT(VARCHAR(36), NULLIF(LTRIM(RTRIM([%s])),'')))" % c)
        else:
            # 字符串：逗号、换行（CR/LF 各自）、制表符都要转义。
            # 只替换 CHAR(13)+CHAR(10) 组合不够：单独 CR 或 LF 同样会把一条记录拆成两行
            # （实测 PO_ProductLine 有 2 行因此变成 29/37 个字段）。
            parts.append(
                "REPLACE(REPLACE(REPLACE(REPLACE(ISNULL([%s],''), ',', '，'), "
                "CHAR(13), ' '), CHAR(10), ' '), CHAR(9), ' ')" % c)
    return 'SELECT ' + ', '.join(parts) + ' FROM [%s]' % table


def export_table(table, cols):
    sql_path = os.path.join(CSV_DIR, table + '.sql')
    raw_path = os.path.join(CSV_DIR, table + '.raw.csv')
    with open(sql_path, 'w', encoding='utf-8') as f:
        f.write('SET NOCOUNT ON;\n')
        f.write(build_select(table, cols) + ';\n')
    # 注意：sqlcmd 在 Git Bash 下必须用相对路径重定向
    cwd = os.getcwd()
    os.chdir(CSV_DIR)
    try:
        with open(table + '.raw.csv', 'wb') as out:
            r = subprocess.run(
                ['sqlcmd', '-S', 'localhost', '-d', 'sskscm', '-E', '-h', '-1',
                 '-s', ',', '-W', '-f', '65001', '-i', table + '.sql'],
                stdout=out, stderr=subprocess.DEVNULL)
    finally:
        os.chdir(cwd)
    return raw_path


def normalize_encoding(raw_path):
    """逐文件探测编码（sqlcmd 输出可能是 GBK 或 UTF-8）"""
    data = open(raw_path, 'rb').read()
    for enc in ('utf-8', 'gbk'):
        try:
            text = data.decode(enc)
            return text, enc
        except UnicodeDecodeError:
            continue
    return data.decode('gbk', errors='replace'), 'gbk-replace'


def migrate_table(table, pk):
    print('\n=== %s ===' % table)
    ocols = old_columns(table)
    ncols = new_columns(table)
    if not ocols:
        print('  跳过：原库无此表或无列')
        return False, 0

    # 取同名交集，并排除显式跳过的列与模式匹配列
    skip = SKIP_COLS.get(table, set())
    cols = [c for c in ocols
            if c.lower() in ncols and c not in skip and not should_skip_column(c)]
    if not cols:
        print('  跳过：无同名可迁列')
        return False, 0
    dropped = [c for c in ocols if c.lower() not in ncols]
    print('  列：%d 可迁 / %d 原库 / %d 新库%s'
          % (len(cols), len(ocols), len(ncols),
             ('，丢弃 %s' % ','.join(dropped[:6]) + ('…' if len(dropped) > 6 else '')) if dropped else ''))

    raw = export_table(table, cols)
    text, enc = normalize_encoding(raw)
    utf8 = os.path.join(CSV_DIR, table + '.csv')
    with open(utf8, 'w', encoding='utf-8', newline='') as f:
        f.write(text)
    rows = sum(1 for _ in open(utf8, encoding='utf-8'))
    print('  导出：%d 行（源编码 %s）' % (rows, enc))
    return True, rows


def import_table(table, pk):
    utf8 = os.path.join(CSV_DIR, table + '.csv')
    if not os.path.exists(utf8):
        return 0
    ocols = old_columns(table)
    ncols = new_columns(table)
    skip = SKIP_COLS.get(table, set())
    cols = [c for c in ocols
            if c.lower() in ncols and c not in skip and not should_skip_column(c)]

    ins = os.path.join(CSV_DIR, table + '.insert.sql')
    r = run([sys.executable, os.path.join(WORK_DIR, 'gen_insert.py'),
             utf8, ins, table, ','.join(cols), pk])
    if r.returncode != 0:
        print('  生成 INSERT 失败：%s' % r.stderr.decode('utf-8', errors='replace')[:200])
        return 0

    with open(ins, 'rb') as f:
        r = run(['mysql', '-u' + MYSQL_USER, *((['-p' + MYSQL_PWD]) if MYSQL_PWD else []), '--default-character-set=utf8mb4', TARGET_DB],
                stdin=f)
    if r.returncode != 0:
        err = r.stderr.decode('utf-8', errors='replace')
        print('  导入失败：%s' % err[:300])
        return 0
    # 统计
    q = 'SELECT COUNT(*) FROM `%s`' % table
    r = run(['mysql', '-u' + MYSQL_USER, *((['-p' + MYSQL_PWD]) if MYSQL_PWD else []), '-N', '-e', q, TARGET_DB])
    return int(r.stdout.decode().strip() or 0)


def backfill_design_styletype():
    """回填 DS_Design.StyleType2/StyleType3

    这两列不放进主 INSERT（会让 20542 行的语句过宽），单独用 CASE WHEN 批量 UPDATE。
    必须在 DS_Design 导入完成后执行。
    """
    print('\n=== 回填 DS_Design.StyleType2/3 ===')
    sql_path = os.path.join(CSV_DIR, 'DS_Design_styletype.sql')
    raw_path = os.path.join(CSV_DIR, 'DS_Design_styletype.csv')
    with open(sql_path, 'w', encoding='utf-8') as f:
        f.write('SET NOCOUNT ON;\n')
        f.write("SELECT LOWER(CONVERT(VARCHAR(36), Id)), "
                "ISNULL(NULLIF(LTRIM(RTRIM(StyleType2)),''),'NULL'), "
                "ISNULL(NULLIF(LTRIM(RTRIM(StyleType3)),''),'NULL') "
                "FROM DS_Design ORDER BY CreateDate;\n")
    cwd = os.getcwd()
    os.chdir(CSV_DIR)
    try:
        with open('DS_Design_styletype.csv', 'wb') as out:
            subprocess.run(['sqlcmd', '-S', 'localhost', '-d', 'sskscm', '-E', '-h', '-1',
                            '-s', ',', '-W', '-f', '65001', '-i', 'DS_Design_styletype.sql'],
                           stdout=out, stderr=subprocess.DEVNULL)
    finally:
        os.chdir(cwd)

    text, _ = normalize_encoding(raw_path)
    with open(raw_path, 'w', encoding='utf-8', newline='') as f:
        f.write(text)

    rows = list(csv.reader(open(raw_path, encoding='utf-8')))
    upd = os.path.join(CSV_DIR, 'DS_Design_styletype.update.sql')
    with open(upd, 'w', encoding='utf-8', newline='\n') as f:
        f.write('SET NAMES utf8mb4;\nSTART TRANSACTION;\n')
        for i in range(0, len(rows), 500):
            chunk = rows[i:i + 500]
            f.write('UPDATE DS_Design SET StyleType2 = CASE Id\n')
            for r in chunk:
                if len(r) > 1 and r[1].strip().upper() != 'NULL':
                    f.write("  WHEN '%s' THEN '%s'\n" % (r[0].strip(), r[1].strip().lower()))
            f.write('  ELSE StyleType2 END, StyleType3 = CASE Id\n')
            for r in chunk:
                if len(r) > 2 and r[2].strip().upper() != 'NULL':
                    f.write("  WHEN '%s' THEN '%s'\n" % (r[0].strip(), r[2].strip().lower()))
            f.write('  ELSE StyleType3 END\nWHERE Id IN (%s);\n'
                    % ','.join("'%s'" % r[0].strip() for r in chunk))
        f.write('COMMIT;\n')

    with open(upd, 'rb') as f:
        r = run(['mysql', '-u' + MYSQL_USER, *((['-p' + MYSQL_PWD]) if MYSQL_PWD else []), '--default-character-set=utf8mb4', TARGET_DB], stdin=f)
    if r.returncode != 0:
        print('  回填失败：%s' % r.stderr.decode('utf-8', errors='replace')[:300])
        return
    q = ("SELECT COUNT(*) FROM DS_Design WHERE StyleType2 IS NOT NULL AND StyleType2<>''")
    r = run(['mysql', '-u' + MYSQL_USER, *((['-p' + MYSQL_PWD]) if MYSQL_PWD else []), '-N', '-e', q, TARGET_DB])
    print('  回填完成，StyleType2 有值行数：%s' % r.stdout.decode().strip())


def migrate_members_to_platform_users():
    """把原 SYS_Member 映射进平台 sys_user 的 SCM 业务列（方案 A）。

    账号体系已统一到平台 sys_user：登录/密码/角色由平台负责，
    SCM 只保留业务维度（供应商绑定、组织、品牌、设计师代号）。
    映射规则：
      - username       <- SYS_Member.UserName
      - real_name      <- SYS_Member.FullName
      - status         <- IsEnabled
      - scm_vd_id      <- VdId（非空即供应商门户用户）
      - scm_org_id     <- OrgId
      - scm_designer_code / code2 <- DesignerIdtfCode / DesignerIdtfCode2
      - scm_member_id  <- 原 SYS_Member.Id（用于对账）
    已存在同名平台账号则只更新 SCM 列，不覆盖平台密码与状态。
    """
    src = os.path.join(CSV_DIR, 'SYS_Member.csv')
    if not os.path.exists(src):
        print('  跳过：未导出 SYS_Member.csv')
        return

    sql_path = os.path.join(CSV_DIR, '_member_to_platform.sql')
    # migrate_table 导出的是**无表头** CSV，列顺序与 old_columns() 一致，必须按序号取值
    member_cols = old_columns('SYS_Member')
    idx = {name.lower(): i for i, name in enumerate(member_cols)}

    def col(row, name):
        i = idx.get(name.lower())
        return row[i] if i is not None and i < len(row) else ''

    rows = []
    with open(src, 'r', encoding='utf-8', errors='replace', newline='') as f:
        for r in csv.reader(f):
            if r:
                rows.append(r)
    if not rows:
        print('  SYS_Member 无数据，跳过')
        return

    def q(v):
        if v is None or v == '' or v.upper() == 'NULL':
            return 'NULL'
        return "'" + str(v).replace("\\", "\\\\").replace("'", "''") + "'"

    with open(sql_path, 'w', encoding='utf-8') as f:
        f.write('START TRANSACTION;\n')
        for r in rows:
            name = col(r, 'UserName') or ''
            if not name.strip():
                continue
            enabled = (col(r, 'IsEnabled') or '1').strip()
            status = '0' if enabled in ('0', 'False', 'false') else '1'
            f.write(
                "INSERT INTO maku_boot.sys_user "
                "(username, password, real_name, status, deleted, scm_vd_id, scm_org_id,"
                " scm_designer_code, scm_designer_code2, scm_member_id) VALUES ("
                + q(name) + ", NULL, " + q(col(r, 'FullName')) + ", " + status + ", 0, "
                + q(col(r, 'VdId')) + ", " + (col(r, 'OrgId') or 'NULL') + ", "
                + q(col(r, 'DesignerIdtfCode')) + ", " + q(col(r, 'DesignerIdtfCode2')) + ", "
                + (col(r, 'Id') or 'NULL') + ") "
                "ON DUPLICATE KEY UPDATE "
                "real_name = VALUES(real_name), "
                "scm_vd_id = VALUES(scm_vd_id), "
                "scm_org_id = VALUES(scm_org_id), "
                "scm_designer_code = VALUES(scm_designer_code), "
                "scm_designer_code2 = VALUES(scm_designer_code2), "
                "scm_member_id = VALUES(scm_member_id);\n")
        f.write('COMMIT;\n')

    with open(sql_path, 'rb') as f:
        res = run(['mysql', '-u' + MYSQL_USER, *((['-p' + MYSQL_PWD]) if MYSQL_PWD else []), '--default-character-set=utf8mb4'], stdin=f)
    if res.returncode != 0:
        print('  成员映射失败：%s' % res.stderr.decode('utf-8', errors='replace')[:300])
        return
    chk = run(['mysql', '-u' + MYSQL_USER, *((['-p' + MYSQL_PWD]) if MYSQL_PWD else []), '-N', '-e',
               'SELECT COUNT(*) FROM maku_boot.sys_user WHERE scm_member_id IS NOT NULL'])
    print('  成员映射完成，已映射 %s 个原成员' % chk.stdout.decode().strip())


def main():
    global TARGET_DB
    only = None
    dry = '--dry-run' in sys.argv
    for i, a in enumerate(sys.argv):
        if a == '--only' and i + 1 < len(sys.argv):
            only = set(x.strip() for x in sys.argv[i + 1].split(','))
        if a == '--db' and i + 1 < len(sys.argv):
            TARGET_DB = sys.argv[i + 1]

    os.makedirs(CSV_DIR, exist_ok=True)
    print('迁移目录：%s' % CSV_DIR)
    print('模式：%s' % ('仅导出' if dry else '导出 + 导入'))

    total_rows = 0
    ok_tables = 0
    for table, pk in PLAN:
        if only and table not in only:
            continue
        ok, rows = migrate_table(table, pk)
        if not ok:
            continue
        total_rows += rows
        ok_tables += 1
        if not dry:
            cnt = import_table(table, pk)
            print('  导入后新库行数：%d' % cnt)

    print('\n完成：%d 张表，导出 %d 行' % (ok_tables, total_rows))
    if not dry:
        if not only or 'DS_Design' in only:
            backfill_design_styletype()
        if not only or 'SYS_Member' in only:
            migrate_members_to_platform_users()
        print('请运行 python verify.py 校验')


if __name__ == '__main__':
    main()
