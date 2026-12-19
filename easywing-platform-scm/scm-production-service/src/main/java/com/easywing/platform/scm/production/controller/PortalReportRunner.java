package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import java.util.List;
import java.util.Map;

/**
 * 门户报表查询执行器（原 Mapper 动态查询方法的替代）。
 * <p>
 * 报表 SQL 只来源于受控白名单 {@code Rpt_Definition.SqlText}（运维配置），
 * 其中 {@code :name} 命名参数先由 {@link VdPortalController} 改写为 MyBatis {@code #{p_name}} 绑定占位，
 * 参数值放入 Map；本类把 {@code #{p_name}} 改回 MyBatis-Plus {@link SqlRunner} 的 {@code {n}} 序号占位
 * （序号从 0 起，值经转义不拼接原始输入），分页通过 {@code LIMIT n OFFSET m} 整数常量追加。
 * <p>
 * 参数 Map 约定：{@code sql} — 已含 {@code #{p_xxx}} 占位的报表 SQL；{@code limit}/{@code offset} — 分页参数；
 * 其余 {@code p_xxx} 为绑定值。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public final class PortalReportRunner {

    private PortalReportRunner() {}

    /** 报表计数：SELECT COUNT(*) FROM (sql) t */
    public static long count(Map<String, Object> params) {
        String sql = "SELECT COUNT(*) FROM (" + String.valueOf(params.get("sql")) + ") t";
        Object[] po = toArgs(sql, params);
        return SqlRunner.db().selectCount(po[0].toString(), (Object[]) po[1]);
    }

    /** 报表分页：SELECT * FROM (sql) t LIMIT n OFFSET m */
    public static List<Map<String, Object>> page(Map<String, Object> params) {
        int limit = intOf(params.get("limit"), 50);
        int offset = intOf(params.get("offset"), 0);
        String sql = "SELECT * FROM (" + String.valueOf(params.get("sql")) + ") t LIMIT " + limit + " OFFSET " + offset;
        return run(sql, params);
    }

    /** 报表导出：SELECT * FROM (sql) t LIMIT n */
    public static List<Map<String, Object>> export(Map<String, Object> params) {
        int limit = intOf(params.get("limit"), 50000);
        String sql = "SELECT * FROM (" + String.valueOf(params.get("sql")) + ") t LIMIT " + limit;
        return run(sql, params);
    }

    private static List<Map<String, Object>> run(String sql, Map<String, Object> params) {
        Object[] po = toArgs(sql, params);
        return SqlRunner.db().selectList(po[0].toString(), (Object[]) po[1]);
    }

    /**
     * 把 SQL 里的 {@code #{p_xxx}} 替换为 {@code {n}}，并按出现顺序收集参数值。
     *
     * @return [改写后 SQL, Object[] 参数]
     */
    private static Object[] toArgs(String sql, Map<String, Object> params) {
        java.util.regex.Matcher m =
                java.util.regex.Pattern.compile("#\\{([A-Za-z_][A-Za-z0-9_]*)}").matcher(sql);
        StringBuilder sb = new StringBuilder(sql.length() + 32);
        java.util.List<Object> args = new java.util.ArrayList<>();
        int last = 0;
        while (m.find()) {
            sb.append(sql, last, m.start());
            sb.append('{').append(args.size()).append('}');
            args.add(params.get(m.group(1)));
            last = m.end();
        }
        sb.append(sql, last, sql.length());
        return new Object[] {sb.toString(), args.toArray()};
    }

    private static int intOf(Object v, int def) {
        if (v instanceof Number n) {
            return n.intValue();
        }
        if (v == null) {
            return def;
        }
        try {
            return Integer.parseInt(String.valueOf(v).trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
