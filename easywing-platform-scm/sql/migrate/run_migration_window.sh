#!/usr/bin/env bash
# 正式迁移执行窗口（原库已停写后运行）
#
# 用法：
#   bash run_migration_window.sh           # 全量迁移到主库 scm
#   bash run_migration_window.sh --dry-run # 只导出不导入（T-1 演练）
#
# 前置条件：
#   1. 原库 sskscm 已停写（本脚本不做增量捕获）
#   2. 已确认新库业务表无需要保留的测试数据，或已备份
#   3. maku_boot.sys_user.username 唯一索引已就位（uk_sys_user_username）

set -uo pipefail
cd "$(dirname "$0")"

DRY="${1:-}"
if [ "$DRY" = "--dry-run" ]; then
  echo "=== T-1 演练模式：只导出不导入 ==="
  python run_migration.py --dry-run
  echo "演练完成。演练库验证请用："
  echo "  python run_migration.py --db scm_migrate_test"
  echo "  SCM_DB=scm_migrate_test python verify.py"
  exit 0
fi

echo "=== 正式迁移开始 ==="
echo "提醒：请确认原库 sskscm 已停写、新库业务数据已备份。"
python run_migration.py
MIG_RC=$?
if [ "$MIG_RC" -ne 0 ]; then
  echo "迁移脚本异常退出（$MIG_RC），请检查上方日志。"
  exit "$MIG_RC"
fi

echo "=== 迁移后校验 ==="
python verify.py
VERIFY_RC=$?
if [ "$VERIFY_RC" -ne 0 ]; then
  echo "校验未通过，请检查差异表。常见原因："
  echo "  1. 原库未停写导致导出不一致 —— 停写后重跑"
  echo "  2. sys_user 用户名唯一索引缺失导致成员映射漏行 —— 补索引后重跑 --only SYS_Member"
  exit "$VERIFY_RC"
fi

echo "=== 迁移完成且校验通过 ==="
