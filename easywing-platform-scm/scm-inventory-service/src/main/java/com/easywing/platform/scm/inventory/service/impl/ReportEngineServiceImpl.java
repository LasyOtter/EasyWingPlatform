package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.RptDefinition;
import com.easywing.platform.scm.inventory.mapper.RptDefinitionMapper;
import com.easywing.platform.scm.inventory.service.ReportEngineService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 报表引擎 服务实现
 * <p>
 * 安全要点：
 * <ol>
 *   <li>SQL 只从 {@code Rpt_Definition.SqlText} 读取，不接受前端传入 SQL</li>
 *   <li>参数以 {@code :name} 命名占位，在 {@link #toNumbered} 中经正则展开为 MyBatis-Plus
 *       {@code SqlRunner} 的 {@code {n}} 序号占位，参数值交由 {@code SqlRunner} 做转义替换（不拼接用户输入）</li>
 *   <li>排序字段走 {@link #COLUMN_NAME} 白名单校验，不合法则忽略（不回退拼接）</li>
 *   <li>未声明的参数直接丢弃，避免 SQL 出现多余占位</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ReportEngineServiceImpl implements ReportEngineService {

    /** 合法列名/别名：字母数字下划线，长度 1~64，防止排序注入 */
    private static final Pattern COLUMN_NAME = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]{0,63}$");

    /** SQL 中的命名参数 :name（排除 :: 与字符串内的冒号由占位规范规避） */
    private static final Pattern NAMED_PARAM = Pattern.compile(":([A-Za-z_][A-Za-z0-9_]*)");

    private static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    private final RptDefinitionMapper definitionMapper;
    private final ObjectMapper objectMapper;

    public ReportEngineServiceImpl(RptDefinitionMapper definitionMapper, ObjectMapper objectMapper) {
        this.definitionMapper = definitionMapper;
        this.objectMapper = objectMapper;
    }

    // ==================== 定义读取 ====================

    private RptDefinition requireDefinition(String defCode) {
        if (!StringUtils.hasText(defCode)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "报表编码(DefCode)必填");
        }
        RptDefinition def = definitionMapper.selectOne(
                new LambdaQueryWrapper<RptDefinition>().eq(RptDefinition::getDefCode, defCode));
        if (def == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "报表不存在: " + defCode);
        }
        if (Boolean.FALSE.equals(def.getEnabled())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "报表已停用: " + defCode);
        }
        return def;
    }

    private List<Map<String, Object>> parseArray(String json) {
        if (!StringUtils.hasText(json)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception ex) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "报表配置 JSON 解析失败: " + ex.getMessage());
        }
    }

    // ==================== 参数装配 ====================

    /**
     * 把外部参数按 ParamSchema 过滤并做类型规整。
     * <p>只保留 SQL 中真实出现过的参数名，避免「声明了但 SQL 没用」导致的多余绑定。
     * 值为空字符串视为未传（便于前端清空条件）。
     * <p>返回 Map 中键为 {@code p_xxx}（对应 SQL 中改写后的 {@code #{p_xxx}}）。
     */
    private Map<String, Object> buildParams(RptDefinition def, Map<String, Object> raw) {
        Set<String> declared = new LinkedHashSet<>();
        Matcher m = NAMED_PARAM.matcher(def.getSqlText());
        while (m.find()) {
            declared.add(m.group(1));
        }
        Map<String, Object> params = new LinkedHashMap<>();
        for (String name : declared) {
            Object v = raw == null ? null : raw.get(name);
            if (v instanceof String s && s.isBlank()) {
                v = null;
            }
            // 显式给 null，使 `:name IS NULL` 与可选条件写法都能成立
            params.put("p_" + name, v);
        }
        return params;
    }

    /** 校验必填参数：ParamSchema 标记 required 且无默认值的必须有值 */
    private void validateRequired(RptDefinition def, Map<String, Object> raw) {
        for (Map<String, Object> p : parseArray(def.getParamSchema())) {
            Object required = p.get("required");
            if (!Boolean.TRUE.equals(required) && !"true".equals(String.valueOf(required))) {
                continue;
            }
            String name = String.valueOf(p.get("name"));
            Object v = raw == null ? null : raw.get(name);
            boolean empty = v == null || (v instanceof String s && s.isBlank());
            if (empty) {
                Object dv = p.get("defaultValue");
                if (dv == null || String.valueOf(dv).isBlank()) {
                    throw new BizException(
                            ErrorCode.MISSING_PARAMETER, "查询条件必填: " + (p.get("label") == null ? name : p.get("label")));
                }
            }
        }
    }

    /** 把默认值补进参数（未传时使用 defaultValue） */
    private void applyDefaults(RptDefinition def, Map<String, Object> raw) {
        for (Map<String, Object> p : parseArray(def.getParamSchema())) {
            String name = String.valueOf(p.get("name"));
            Object dv = p.get("defaultValue");
            if (dv == null || String.valueOf(dv).isBlank()) {
                continue;
            }
            Object cur = raw.get(name);
            if (cur == null || (cur instanceof String s && s.isBlank())) {
                raw.put(name, dv);
            }
        }
    }

    // ==================== 查询 ====================

    @Override
    public Map<String, Object> query(
            String defCode, Map<String, Object> params, int page, int size, String sortField, String sortOrder) {
        RptDefinition def = requireDefinition(defCode);
        Map<String, Object> raw = new LinkedHashMap<>(params == null ? Map.of() : params);
        applyDefaults(def, raw);
        validateRequired(def, raw);

        int safePage = Math.max(page, 1);
        int safeSize = size <= 0 ? 20 : Math.min(size, 500);
        List<Map<String, Object>> columns = parseArray(def.getColumnSchema());

        String orderBy = buildOrderBy(def, columns, sortField, sortOrder);
        String baseSql = stripTrailingSemicolon(def.getSqlText());
        Map<String, Object> bindParams = buildParams(def, raw);

        String countSql = "SELECT COUNT(*) FROM (" + baseSql + ") t";
        long total = executeCount(countSql, bindParams);

        String pageSql = "SELECT * FROM (" + baseSql + ") t " + (orderBy == null ? "" : orderBy)
                + " LIMIT :limit OFFSET :offset";
        Map<String, Object> pageParams = new LinkedHashMap<>(bindParams);
        pageParams.put("limit", safeSize);
        pageParams.put("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = executeList(pageSql, pageParams);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("defCode", def.getDefCode());
        out.put("defName", def.getDefName());
        out.put("columns", columns);
        out.put("records", normalizeKeys(records));
        out.put("total", total);
        out.put("page", safePage);
        out.put("size", safeSize);
        out.put("summary", summarize(columns, records));
        return out;
    }

    /**
     * 组装 ORDER BY。
     * <p>排序字段必须在 ColumnSchema 的 prop 里出现（或等于 DefaultSort 的字段部分），
     * 否则一律回退默认排序——绝不把前端字符串直接拼进 SQL。
     */
    private String buildOrderBy(
            RptDefinition def, List<Map<String, Object>> columns, String sortField, String sortOrder) {
        Set<String> allowed = new LinkedHashSet<>();
        for (Map<String, Object> c : columns) {
            Object p = c.get("prop");
            if (p != null && COLUMN_NAME.matcher(String.valueOf(p)).matches()) {
                allowed.add(String.valueOf(p));
            }
        }
        if (StringUtils.hasText(sortField) && allowed.contains(sortField)) {
            String dir = "desc".equalsIgnoreCase(sortOrder) ? "DESC" : "ASC";
            return "ORDER BY `" + sortField + "` " + dir;
        }
        String d = def.getDefaultSort();
        if (StringUtils.hasText(d)) {
            // 默认排序来自受控配置，但仍限制字符集，避免配置被篡改后引入注入
            if (d.matches(
                    "^[A-Za-z_][A-Za-z0-9_]*(\\s+(ASC|DESC))?(\\s*,\\s*[A-Za-z_][A-Za-z0-9_]*(\\s+(ASC|DESC))?)*$")) {
                return "ORDER BY " + d;
            }
        }
        return "";
    }

    private static String stripTrailingSemicolon(String sql) {
        String s = sql == null ? "" : sql.trim();
        while (s.endsWith(";")) {
            s = s.substring(0, s.length() - 1).trim();
        }
        return s;
    }

    /**
     * MySQL 驱动对未加别名的列返回原样大小写，而前端列配置用 camelCase；
     * 这里统一把结果键转成首字母小写，与 ColumnSchema 的 prop 对齐。
     */
    private List<Map<String, Object>> normalizeKeys(List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<Map<String, Object>> out = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            for (Map.Entry<String, Object> en : row.entrySet()) {
                m.put(decap(en.getKey()), en.getValue());
            }
            out.add(m);
        }
        return out;
    }

    private static String decap(String k) {
        if (k == null || k.isEmpty()) {
            return k;
        }
        if (k.length() > 1 && Character.isUpperCase(k.charAt(0)) && Character.isUpperCase(k.charAt(1))) {
            // 全大写列名（如 SKC_COUNT）整体转小写更符合预期
            return k.toLowerCase();
        }
        return Character.toLowerCase(k.charAt(0)) + k.substring(1);
    }

    /**
     * 合计行：对 ColumnSchema 中 {@code summable=true} 的数值列求和。
     * 原系统报表多数带「总计」行，这里统一由引擎产出，避免每个报表各写一遍。
     */
    private Map<String, Object> summarize(List<Map<String, Object>> columns, List<Map<String, Object>> records) {
        Set<String> sumCols = new LinkedHashSet<>();
        for (Map<String, Object> c : columns) {
            Object s = c.get("summable");
            if (Boolean.TRUE.equals(s) || "true".equals(String.valueOf(s))) {
                sumCols.add(String.valueOf(c.get("prop")));
            }
        }
        if (sumCols.isEmpty() || records.isEmpty()) {
            return Map.of();
        }
        Map<String, Object> sum = new LinkedHashMap<>();
        for (String col : sumCols) {
            double total = 0d;
            for (Map<String, Object> r : records) {
                Object v = r.get(col);
                if (v instanceof Number n) {
                    total += n.doubleValue();
                }
            }
            sum.put(col, total);
        }
        return sum;
    }

    // ==================== 导出 ====================

    /** 导出用的公共查询：统一取数、上限保护与列配置解析 */
    private List<Map<String, Object>> exportRows(RptDefinition def, Map<String, Object> params, int maxRows) {
        if (Boolean.FALSE.equals(def.getSupportExport())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "该报表不支持导出: " + def.getDefCode());
        }
        Map<String, Object> raw = new LinkedHashMap<>(params == null ? Map.of() : params);
        applyDefaults(def, raw);
        validateRequired(def, raw);

        int cap = maxRows <= 0 ? 50000 : Math.min(maxRows, 200000);
        List<Map<String, Object>> columns = parseArray(def.getColumnSchema());
        String orderBy = buildOrderBy(def, columns, null, null);
        String baseSql = stripTrailingSemicolon(def.getSqlText());
        Map<String, Object> bindParams = buildParams(def, raw);
        String exportSql = "SELECT * FROM (" + baseSql + ") t " + (orderBy == null ? "" : orderBy) + " LIMIT :limit";
        Map<String, Object> exportParams = new LinkedHashMap<>(bindParams);
        exportParams.put("limit", cap);
        List<Map<String, Object>> rows = executeList(exportSql, exportParams);
        return normalizeKeys(rows);
    }

    // ==================== 动态 SQL 执行（SqlRunner，{n} 序号占位 + 参数转义） ====================

    /** 把 :name 命名占位替换为 SqlRunner 的 {n} 序号占位，并按顺序收集绑定参数值 */
    private static String toNumbered(String sql, Map<String, Object> boundParams, List<Object> orderedValues) {
        Matcher m = NAMED_PARAM.matcher(sql);
        StringBuilder sb = new StringBuilder(sql.length() + 16);
        int last = 0;
        while (m.find()) {
            sb.append(sql, last, m.start());
            String name = "p_" + m.group(1);
            sb.append('{').append(orderedValues.size()).append('}');
            orderedValues.add(boundParams.get(name));
            last = m.end();
        }
        sb.append(sql, last, sql.length());
        return sb.toString();
    }

    /** 执行动态计数 SQL（{n} 占位 + SqlRunner 参数转义） */
    private long executeCount(String sql, Map<String, Object> boundParams) {
        List<Object> ordered = new ArrayList<>();
        String numbered = toNumbered(sql, boundParams, ordered);
        try {
            Object one = SqlRunner.db().selectObj(numbered, ordered.toArray());
            if (one == null) {
                return 0L;
            }
            return one instanceof Number n ? n.longValue() : Long.parseLong(String.valueOf(one));
        } catch (Exception ex) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "报表查询失败: " + ex.getMessage());
        }
    }

    /** 执行动态列表 SQL（分页/导出，{n} 占位 + SqlRunner 参数转义） */
    private List<Map<String, Object>> executeList(String sql, Map<String, Object> boundParams) {
        List<Object> ordered = new ArrayList<>();
        String numbered = toNumbered(sql, boundParams, ordered);
        try {
            return SqlRunner.db().selectList(numbered, ordered.toArray());
        } catch (Exception ex) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "报表查询失败: " + ex.getMessage());
        }
    }

    @Override
    public byte[] exportCsv(String defCode, Map<String, Object> params, int maxRows) {
        RptDefinition def = requireDefinition(defCode);
        List<Map<String, Object>> columns = parseArray(def.getColumnSchema());
        List<Map<String, Object>> rows = exportRows(def, params, maxRows);

        StringBuilder sb = new StringBuilder();
        // 表头：优先用列配置的中文 label
        if (columns.isEmpty()) {
            if (!rows.isEmpty()) {
                sb.append(String.join(",", rows.get(0).keySet())).append('\n');
            }
        } else {
            List<String> labels = new ArrayList<>();
            for (Map<String, Object> c : columns) {
                labels.add(csvCell(String.valueOf(c.getOrDefault("label", c.get("prop")))));
            }
            sb.append(String.join(",", labels)).append('\n');
        }
        for (Map<String, Object> r : rows) {
            List<String> cells = new ArrayList<>();
            if (columns.isEmpty()) {
                for (Object v : r.values()) {
                    cells.add(csvCell(v));
                }
            } else {
                for (Map<String, Object> c : columns) {
                    cells.add(csvCell(r.get(String.valueOf(c.get("prop")))));
                }
            }
            sb.append(String.join(",", cells)).append('\n');
        }
        byte[] body = sb.toString().getBytes(StandardCharsets.UTF_8);
        byte[] out = new byte[UTF8_BOM.length + body.length];
        System.arraycopy(UTF8_BOM, 0, out, 0, UTF8_BOM.length);
        System.arraycopy(body, 0, out, UTF8_BOM.length, body.length);
        return out;
    }

    @Override
    public byte[] exportExcel(String defCode, Map<String, Object> params, int maxRows) {
        RptDefinition def = requireDefinition(defCode);
        List<Map<String, Object>> columns = parseArray(def.getColumnSchema());
        List<Map<String, Object>> rows = exportRows(def, params, maxRows);

        List<String> props = new ArrayList<>();
        List<List<String>> head = new ArrayList<>();
        if (columns.isEmpty()) {
            if (!rows.isEmpty()) {
                for (String k : rows.get(0).keySet()) {
                    props.add(k);
                    head.add(List.of(k));
                }
            }
        } else {
            for (Map<String, Object> c : columns) {
                props.add(String.valueOf(c.get("prop")));
                head.add(List.of(String.valueOf(c.getOrDefault("label", c.get("prop")))));
            }
        }

        List<List<Object>> data = new ArrayList<>(rows.size());
        for (Map<String, Object> r : rows) {
            List<Object> line = new ArrayList<>(props.size());
            for (String p : props) {
                line.add(excelCell(r.get(p)));
            }
            data.add(line);
        }

        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        com.alibaba.excel.EasyExcel.write(out)
                .head(head)
                .sheet(def.getDefName() == null ? defCode : def.getDefName())
                .doWrite(data);
        return out.toByteArray();
    }

    /**
     * Excel 单元格取值：EasyExcel 对 LocalDateTime 等类型的默认写出不可控，
     * 这里只保留 Number（便于求和），其余统一转字符串。
     */
    private static Object excelCell(Object v) {
        if (v == null) {
            return "";
        }
        if (v instanceof Number || v instanceof Boolean) {
            return v;
        }
        return String.valueOf(v);
    }

    /** CSV 单元格转义：含逗号/引号/换行时加引号，内部引号翻倍 */
    private static String csvCell(Object v) {
        if (v == null) {
            return "";
        }
        String s = String.valueOf(v);
        boolean needQuote = s.indexOf(',') >= 0 || s.indexOf('"') >= 0 || s.indexOf('\n') >= 0 || s.indexOf('\r') >= 0;
        if (!needQuote) {
            return s;
        }
        return '"' + s.replace("\"", "\"\"") + '"';
    }

    // ==================== 定义查询 ====================

    @Override
    public List<Map<String, Object>> listDefinitions(String domainCode) {
        LambdaQueryWrapper<RptDefinition> q = new LambdaQueryWrapper<>();
        q.eq(RptDefinition::getEnabled, true);
        if (StringUtils.hasText(domainCode)) {
            q.eq(RptDefinition::getDomainCode, domainCode);
        }
        q.orderByAsc(RptDefinition::getDomainCode).orderByAsc(RptDefinition::getDefCode);
        List<Map<String, Object>> out = new ArrayList<>();
        for (RptDefinition d : definitionMapper.selectList(q)) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("defCode", d.getDefCode());
            m.put("defName", d.getDefName());
            m.put("domainCode", d.getDomainCode());
            m.put("sourceMenuUrl", d.getSourceMenuUrl());
            m.put("supportExport", d.getSupportExport());
            out.add(m);
        }
        return out;
    }

    @Override
    public Map<String, Object> getDefinition(String defCode) {
        RptDefinition d = requireDefinition(defCode);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("defCode", d.getDefCode());
        m.put("defName", d.getDefName());
        m.put("domainCode", d.getDomainCode());
        m.put("sourceMenuUrl", d.getSourceMenuUrl());
        m.put("params", parseArray(d.getParamSchema()));
        m.put("columns", parseArray(d.getColumnSchema()));
        m.put("defaultSort", d.getDefaultSort());
        m.put("supportExport", d.getSupportExport());
        m.put("remark", d.getRemark());
        return m;
    }
}
