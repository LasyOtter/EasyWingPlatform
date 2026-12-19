#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
历史数据迁移 · 迁移后校验

对比原库（SQL Server sskscm）与新库（MySQL scm）的行数，
并做质量检查：主键完整性、中文抽检、关联孤儿数、账号映射完整性。

用法：
  python verify.py                 # 校验主库 scm
  SCM_DB=scm_migrate_test python verify.py   # 校验演练库
"""
import os
import subprocess
import sys

MYSQL_USER = os.environ.get('SCM_MYSQL_USER', 'root')
MYSQL_PWD = os.environ.get('SCM_MYSQL_PASSWORD', '')

# 表名: 主键列（与 run_migration.py 的 PLAN 对齐，含后续补入的地区表）
TABLES = {
    'sys_organization': 'OrganizationId',
    'sys_org': 'OrgId',
    'BASE_Region': 'Id',
    'BASE_StyleType': 'Id',
    'ds_banddata': 'Id',
    'VD_Vendor': 'Id',
    'MTR_Materiel': 'Id',
    'MTR_MaterielCode': 'Id',
    'MTR_VdMateriel': 'Id',
    'CST_VdMtrPrice': 'Id',
    'DS_Design': 'Id',
    'DS_ItemSkc': 'Id',
    'DS_DevBomHeader': 'HeadId',
    'DS_DevBomLine': 'LineId',
    'CST_ProcessCost': 'Id',
    'DS_ItemBomHeader': 'HeadId',
    'DS_ItemBomLine': 'LineId',
    'PO_ProductHeader': 'HeadId',
    'PO_ProductLine': 'LineId',
    'PDC_OrderAllot': 'Id',
    'PDC_CutOrder': 'Id',
    'PDC_StorageOrderHeader': 'HeadId',
    'PDC_StorageOrderLine': 'LineId',
    'MTR_Inventory': 'Id',
    'MTR_Transaction': 'Id',
    'FNC_CostAccountHeader': 'HeadId',
    'FNC_CostAccountLine': 'LineId',
    'FNC_AccountHeader': 'HeadId',
    'FNC_AccountLine': 'LineId',
}

# 账号体系已统一：原 SYS_Member 映射到平台 sys_user 的 scm_* 列
MEMBER_TABLE = 'SYS_Member'


def sqlserver_count(table):
    q = "SET NOCOUNT ON; SELECT COUNT(*) FROM [%s]" % table
    r = subprocess.run(
        ['sqlcmd', '-S', 'localhost', '-d', 'sskscm', '-E', '-h', '-1', '-W', '-Q', q],
        capture_output=True)
    out = r.stdout.decode('gbk', errors='replace').strip()
    for line in out.splitlines():
        line = line.strip()
        if line.isdigit():
            return int(line)
    return -1


def mysql_scalar(sql, db=None):
    r = subprocess.run(
        ['mysql', '-u' + MYSQL_USER, *((['-p' + MYSQL_PWD]) if MYSQL_PWD else []), '--default-character-set=utf8mb4',
         '-N', '-e', sql, db or os.environ.get('SCM_DB', 'scm')],
        capture_output=True)
    out = r.stdout.decode('utf-8', errors='replace').strip()
    return out.splitlines()[0].strip() if out else ''


def main():
    print('%-28s %10s %10s %8s' % ('表', '原库', '新库', '状态'))
    print('-' * 62)
    total_bad = 0
    for t, pk in TABLES.items():
        old = sqlserver_count(t)
        new_s = mysql_scalar('SELECT COUNT(*) FROM `%s`' % t)
        new = int(new_s) if new_s.isdigit() else -1
        # 新库可能有测试数据，故只要求「新库 >= 原库」
        ok = new >= old >= 0
        if not ok:
            total_bad += 1
        print('%-28s %10d %10d %8s' % (t, old, new, 'OK' if ok else '不足'))

    print('\n--- 账号映射（方案 A：SYS_Member → maku_boot.sys_user）---')
    old_members = sqlserver_count(MEMBER_TABLE)
    mapped = mysql_scalar(
        'SELECT COUNT(*) FROM maku_boot.sys_user WHERE scm_member_id IS NOT NULL')
    mapped = int(mapped) if mapped.isdigit() else 0
    ok_member = mapped >= old_members >= 0
    if not ok_member:
        total_bad += 1
    print('%-28s %10d %10d %8s' %
          ('SYS_Member→sys_user', old_members, mapped, 'OK' if ok_member else '不足'))

    print('\n--- 质量检查 ---')
    for t, pk in TABLES.items():
        bad_pk = mysql_scalar(
            "SELECT COUNT(*) FROM `%s` WHERE `%s` IS NULL OR `%s`=''" % (t, pk, pk))
        if bad_pk and bad_pk not in ('0', ''):
            print('%-28s 主键为空: %s' % (t, bad_pk))
            total_bad += 1
    print('主键完整性检查完成')

    # 中文抽检：设计档案里含中文的设计师数
    # 注意：MySQL 8 的 REGEXP 不支持 \uXXXX 写法，直接用汉字区间
    cn = mysql_scalar(
        "SELECT COUNT(*) FROM DS_Design WHERE Designer REGEXP '[一-龥]'")
    print('DS_Design 中文设计师数: %s' % cn)

    # 关联完整性：采购行指向不存在的 SKC
    orphan = mysql_scalar("""
        SELECT COUNT(*) FROM PO_ProductLine pl
        LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
        WHERE pl.ItemSkcId IS NOT NULL AND pl.ItemSkcId <> '' AND sk.Id IS NULL
    """)
    print('PO_ProductLine 孤儿 SKC 数: %s' % orphan)

    # 波段关联：BandId 有值但找不到波段档案
    orphan_band = mysql_scalar("""
        SELECT COUNT(*) FROM DS_Design d
        LEFT JOIN ds_banddata b ON b.Id = d.BandId
        WHERE d.BandId IS NOT NULL AND d.BandId <> '' AND b.Id IS NULL
    """)
    print('DS_Design 孤儿 BandId 数: %s' % orphan_band)

    # 供应商隔离字段：绑定的 VdId 必须能在供应商档案中找到
    orphan_vd = mysql_scalar("""
        SELECT COUNT(*) FROM maku_boot.sys_user u
        WHERE u.scm_vd_id IS NOT NULL AND u.scm_vd_id <> ''
          AND NOT EXISTS (SELECT 1 FROM scm.VD_Vendor v WHERE v.Id = u.scm_vd_id)
    """)
    print('sys_user 孤儿 scm_vd_id 数: %s' % orphan_vd)

    print('\n结论: %s' % ('全部通过' if total_bad == 0 else '有 %d 项未通过' % total_bad))
    return 0 if total_bad == 0 else 1


if __name__ == '__main__':
    sys.exit(main())
