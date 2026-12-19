package com.easywing.platform.scm.production.mapper;

import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 无实体的共享表单表查询入口（生产域 Mapper default 方法内部使用）。
 * <p>
 * 这些表（PO_ProductHeader / DS_ItemSkc / VD_Vendor / Warn_Developmentprs 等）在本服务无对应实体，
 * 走 MyBatis-Plus {@link SqlRunner}：单表 SQL 的表名/列名全部来自内部常量，
 * 条件值统一使用 {@code {n}} 序号占位（由 MyBatis-Plus 转义后填入），不拼接任何外部输入。
 * 跨表关联、聚合与分页均在 Java 侧内存合并。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
final class TableQuery {

    private TableQuery() {}

    /** 单表 WHERE 构造器：{@code ?} 为值占位，{@code args} 依次绑定 */
    static final class W {
        private final StringBuilder sb = new StringBuilder();
        private final List<Object> args = new ArrayList<>();

        static W of() {
            return new W();
        }

        private void op(String sql, Object[] values) {
            sb.append(sb.length() == 0 ? " WHERE " : " AND ");
            int idx = args.size();
            int vi = 0;
            for (int j = 0; j < sql.length(); j++) {
                char c = sql.charAt(j);
                if (c == '?') {
                    args.add(values[vi++]);
                    sb.append('{').append(idx++).append('}');
                } else {
                    sb.append(c);
                }
            }
        }

        /** AND col = value */
        W eq(String col, Object v) {
            op(col + " = ?", new Object[] {v});
            return this;
        }

        W eqIf(boolean cond, String col, Object v) {
            if (cond) {
                eq(col, v);
            }
            return this;
        }

        W ne(String col, Object v) {
            op(col + " <> ?", new Object[] {v});
            return this;
        }

        W in(String col, java.util.Collection<?> vals) {
            if (vals == null || vals.isEmpty()) {
                sb.append(sb.length() == 0 ? " WHERE 1 = 0" : " AND 1 = 0");
                return this;
            }
            List<Object> v = new ArrayList<>(vals);
            op(col + " IN (" + "?,".repeat(v.size() - 1) + "?)", v.toArray());
            return this;
        }

        W isNull(String col) {
            sb.append(sb.length() == 0 ? " WHERE " : " AND ").append(col).append(" IS NULL");
            return this;
        }

        W like(String col, String v) {
            op(col + " LIKE ?", new Object[] {"%" + v + "%"});
            return this;
        }

        /** OR 分支：(a LIKE x OR b LIKE x) */
        W orLike(String c1, String c2, String v) {
            boolean first = sb.length() == 0;
            sb.append(first ? " WHERE (" : " AND (");
            int idx = args.size();
            String val = "%" + v + "%";
            args.add(val);
            args.add(val);
            sb.append(c1)
                    .append(" LIKE {")
                    .append(idx)
                    .append("} OR ")
                    .append(c2)
                    .append(" LIKE {")
                    .append(idx + 1)
                    .append("})");
            return this;
        }

        W ge(String col, Object v) {
            op(col + " >= ?", new Object[] {v});
            return this;
        }

        W lt(String col, Object v) {
            op(col + " < ?", new Object[] {v});
            return this;
        }

        W rawAnd(String expr) {
            sb.append(sb.length() == 0 ? " WHERE " : " AND ").append(expr);
            return this;
        }

        String text() {
            return sb.toString();
        }

        Object[] args() {
            return args.toArray();
        }
    }

    static List<Map<String, Object>> select(String columns, String table, W w) {
        return SqlRunner.db().selectList("SELECT " + columns + " FROM " + table + w.text(), w.args());
    }

    static List<Map<String, Object>> select(String columns, String table) {
        return SqlRunner.db().selectList("SELECT " + columns + " FROM " + table);
    }

    static long count(String table, W w) {
        return SqlRunner.db().selectCount("SELECT COUNT(*) FROM " + table + w.text(), w.args());
    }

    /** 实体对象 → 列名 Map（按实体字段 TableField 列名），仅用于读取实体表非 lambda 列（如 AuditStatus） */
    static Map<String, Object> beanMap(Object bean) {
        Map<String, Object> m = new java.util.LinkedHashMap<>();
        if (bean == null) {
            return m;
        }
        for (java.lang.Class<?> c = bean.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                f.setAccessible(true);
                try {
                    com.baomidou.mybatisplus.annotation.TableField tf =
                            f.getAnnotation(com.baomidou.mybatisplus.annotation.TableField.class);
                    String col = tf != null && !tf.value().isEmpty() ? tf.value() : f.getName();
                    m.put(col, f.get(bean));
                } catch (IllegalAccessException ignored) {
                    // ignore
                }
            }
        }
        return m;
    }
}
