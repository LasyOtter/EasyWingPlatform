#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
历史数据迁移 · 第 2 步：CSV → 分批 INSERT 脚本

为什么不用 LOAD DATA LOCAL INFILE：
  目标 MySQL 的 local_infile 默认关闭（实测 @@local_infile = 0），
  且改服务端配置需要 DBA 权限。生成标准 INSERT 更可控，也便于分批与幂等。

用法：
  python gen_insert.py design_utf8.csv design_insert.sql DS_Design <列名1,列名2,...>

生成的 SQL 使用 INSERT ... ON DUPLICATE KEY UPDATE，重复执行不会报错，
便于中断后重跑（幂等）。
"""
import csv
import sys

BATCH = 500


def esc(v):
    if v is None:
        return 'NULL'
    s = str(v).strip()
    if s == '' or s.upper() == 'NULL':
        return 'NULL'
    return "'" + s.replace('\\', '\\\\').replace("'", "''") + "'"


def main():
    csv_path, out_path, table, cols = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4]
    # 第 5 个参数为主键列（默认 Id）；用于幂等去重
    pk = sys.argv[5].strip() if len(sys.argv) > 5 else 'Id'
    columns = [c.strip() for c in cols.split(',')]
    rows = list(csv.reader(open(csv_path, encoding='utf-8')))
    ncol = len(columns)

    with open(out_path, 'w', encoding='utf-8', newline='\n') as f:
        f.write('-- 自动生成，请勿手改；来源 %s → %s\n' % (csv_path, table))
        f.write('SET NAMES utf8mb4;\n')
        f.write('START TRANSACTION;\n')
        for i in range(0, len(rows), BATCH):
            chunk = rows[i:i + BATCH]
            # 列名统一加反引号：Rank 等是 MySQL 保留字，裸写会报 1064
            f.write('INSERT INTO %s (%s) VALUES\n' % (table, ','.join('`%s`' % c for c in columns)))
            vals = []
            for r in chunk:
                if len(r) != ncol:
                    # 列数不符直接跳过并记录，避免整批失败
                    f.write('-- 跳过列数不符的行: %r\n' % (r[:3],))
                    continue
                vals.append('(' + ','.join(esc(x) for x in r) + ')')
            if not vals:
                continue
            f.write(',\n'.join(vals))
            # 幂等：主键冲突则忽略（重复执行不会报错，也不会覆盖已修正的数据）
            f.write('\nON DUPLICATE KEY UPDATE `%s` = `%s`;\n' % (pk, pk))
        f.write('COMMIT;\n')
    print('生成完成: %s（%d 行，每批 %d）' % (out_path, len(rows), BATCH))


if __name__ == '__main__':
    main()
