package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.system.entity.MessageSendLog;
import com.easywing.platform.scm.system.entity.ReportSchedule;
import com.easywing.platform.scm.system.entity.ReportTemplate;
import com.easywing.platform.scm.system.mapper.MessageSendLogMapper;
import com.easywing.platform.scm.system.mapper.ReportScheduleMapper;
import com.easywing.platform.scm.system.mapper.ReportTemplateMapper;
import com.easywing.platform.scm.system.service.MessageChannelService;
import com.easywing.platform.scm.system.service.ReportCenterService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 报表模板中心 服务实现（扩展需求 8）
 * <p>
 * 模板：编码自动生成 RT+yyyyMMddHHmmssSSS，名称/编码唯一，启用前字段配置须≥1 个字段。
 * 任务：须关联已启用模板，接收人必填；周期一次性/日/周/月，按 CycleConfig(JSON) 计算下次执行。
 * 执行：生成报表内容（默认 CSV 摘要）→ 交 MessageChannelService 推送 → 写发送日志。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ReportCenterServiceImpl extends ServiceImpl<ReportTemplateMapper, ReportTemplate>
        implements ReportCenterService {

    /** 可用数据源 → 字段（与库存报表 Task 67 对齐） */
    private static final Map<String, List<String[]>> DATA_SOURCE_FIELDS = new LinkedHashMap<>();

    static {
        DATA_SOURCE_FIELDS.put(
                "inventory-summary",
                List.of(
                        new String[] {"key", "维度"},
                        new String[] {"beginQty", "期初"},
                        new String[] {"inQty", "入库"},
                        new String[] {"outQty", "出库"},
                        new String[] {"endQty", "期末"}));
        DATA_SOURCE_FIELDS.put(
                "inventory-detail",
                List.of(
                        new String[] {"transactionType", "类型"}, new String[] {"mtrCodeId", "物料编码"},
                        new String[] {"qty", "数量"}, new String[] {"direction", "方向"},
                        new String[] {"lotNumber", "批次"}, new String[] {"createDate", "时间"}));
        DATA_SOURCE_FIELDS.put(
                "inventory-age",
                List.of(new String[] {"bucket", "库龄区间"}, new String[] {"totalQty", "数量"}, new String[] {
                    "skuCount", "SKU数"
                }));
    }

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final ReportScheduleMapper scheduleMapper;
    private final MessageSendLogMapper sendLogMapper;
    private final MessageChannelService channelService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ReportCenterServiceImpl(
            ReportScheduleMapper scheduleMapper,
            MessageSendLogMapper sendLogMapper,
            MessageChannelService channelService) {
        this.scheduleMapper = scheduleMapper;
        this.sendLogMapper = sendLogMapper;
        this.channelService = channelService;
    }

    // ------------------------------------------------------------------ 模板

    @Override
    public ReportTemplate saveTemplate(ReportTemplate t) {
        validateTemplate(t);
        if (!StringUtils.hasText(t.getTemplateCode())) {
            t.setTemplateCode("RT" + LocalDateTime.now().format(TS));
        }
        if (!StringUtils.hasText(t.getStatus())) {
            t.setStatus(TPL_DRAFT);
        }
        boolean dupName = lambdaQuery()
                .eq(ReportTemplate::getTemplateName, t.getTemplateName())
                .exists();
        if (dupName) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "模板名称已存在: " + t.getTemplateName());
        }
        boolean dupCode = lambdaQuery()
                .eq(ReportTemplate::getTemplateCode, t.getTemplateCode())
                .exists();
        if (dupCode) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "模板编码已存在: " + t.getTemplateCode());
        }
        // 允许直接以启用态创建，但必须字段完整
        if (TPL_ENABLED.equals(t.getStatus())) {
            requireFields(t.getFieldConfig());
        }
        super.save(t);
        return t;
    }

    @Override
    public ReportTemplate updateTemplate(ReportTemplate t) {
        ReportTemplate exist = getOrThrow(t.getId());
        validateTemplate(t);
        if (TPL_ENABLED.equals(exist.getStatus())
                && StringUtils.hasText(t.getStatus())
                && !TPL_ENABLED.equals(t.getStatus())) {
            // 由启用改为其他状态时按停用处理（联动任务）
            t.setStatus(TPL_DISABLED);
        }
        boolean dupName = lambdaQuery()
                .eq(ReportTemplate::getTemplateName, t.getTemplateName())
                .ne(ReportTemplate::getId, t.getId())
                .exists();
        if (dupName) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "模板名称已存在: " + t.getTemplateName());
        }
        if (TPL_ENABLED.equals(t.getStatus())) {
            requireFields(t.getFieldConfig());
        }
        super.updateById(t);
        if (TPL_DISABLED.equals(t.getStatus())) {
            pauseSchedulesOf(t.getId());
        }
        return getById(t.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(String id) {
        ReportTemplate t = getOrThrow(id);
        if (TPL_ENABLED.equals(t.getStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已启用模板不可删除，请先停用");
        }
        Long used = scheduleMapper.selectCount(
                new LambdaQueryWrapper<ReportSchedule>().eq(ReportSchedule::getTemplateId, id));
        if (used != null && used > 0) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "模板已被定时任务引用，不可删除");
        }
        removeById(id);
    }

    @Override
    public void enableTemplate(String id) {
        ReportTemplate t = getOrThrow(id);
        requireFields(t.getFieldConfig());
        if (!StringUtils.hasText(t.getReportType())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "报表类型必填");
        }
        if (!StringUtils.hasText(t.getDataSource())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "数据源必填");
        }
        lambdaUpdate()
                .eq(ReportTemplate::getId, id)
                .set(ReportTemplate::getStatus, TPL_ENABLED)
                .update();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableTemplate(String id) {
        getOrThrow(id);
        lambdaUpdate()
                .eq(ReportTemplate::getId, id)
                .set(ReportTemplate::getStatus, TPL_DISABLED)
                .update();
        pauseSchedulesOf(id);
    }

    @Override
    public List<Map<String, String>> availableFields(String dataSource) {
        List<String[]> fields = DATA_SOURCE_FIELDS.get(dataSource);
        if (fields == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "未知数据源: " + dataSource);
        }
        List<Map<String, String>> out = new ArrayList<>();
        for (String[] f : fields) {
            Map<String, String> m = new LinkedHashMap<>();
            m.put("field", f[0]);
            m.put("label", f[1]);
            out.add(m);
        }
        return out;
    }

    // ------------------------------------------------------------------ 定时任务

    @Override
    public ReportSchedule saveSchedule(ReportSchedule s) {
        validateSchedule(s);
        ReportTemplate tpl = getTemplateOrThrow(s.getTemplateId());
        requireTemplateEnabled(tpl);
        if (!StringUtils.hasText(s.getStatus())) {
            s.setStatus(SCH_ENABLED);
        }
        s.setNextRunDate(nextRun(s.getCycleType(), s.getCycleConfig(), LocalDateTime.now()));
        scheduleMapper.insert(s);
        return s;
    }

    @Override
    public ReportSchedule updateSchedule(ReportSchedule s) {
        ReportSchedule exist = getScheduleOrThrow(s.getId());
        validateSchedule(s);
        if (StringUtils.hasText(s.getTemplateId()) && !s.getTemplateId().equals(exist.getTemplateId())) {
            requireTemplateEnabled(getTemplateOrThrow(s.getTemplateId()));
        }
        if (!SCH_ENABLED.equals(s.getStatus()) && !SCH_DISABLED.equals(s.getStatus())) {
            s.setStatus(exist.getStatus());
        }
        if (SCH_ENABLED.equals(s.getStatus())) {
            requireTemplateEnabled(getTemplateOrThrow(exist.getTemplateId()));
            s.setNextRunDate(nextRun(s.getCycleType(), s.getCycleConfig(), LocalDateTime.now()));
        }
        scheduleMapper.updateById(s);
        return scheduleMapper.selectById(s.getId());
    }

    @Override
    public void deleteSchedule(String id) {
        getScheduleOrThrow(id);
        scheduleMapper.deleteById(id);
    }

    @Override
    public void enableSchedule(String id) {
        ReportSchedule s = getScheduleOrThrow(id);
        requireTemplateEnabled(getTemplateOrThrow(s.getTemplateId()));
        s.setStatus(SCH_ENABLED);
        s.setNextRunDate(nextRun(s.getCycleType(), s.getCycleConfig(), LocalDateTime.now()));
        scheduleMapper.updateById(s);
    }

    @Override
    public void disableSchedule(String id) {
        getScheduleOrThrow(id);
        scheduleMapper.update(
                null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<ReportSchedule>()
                        .eq(ReportSchedule::getId, id)
                        .set(ReportSchedule::getStatus, SCH_DISABLED)
                        .set(ReportSchedule::getNextRunDate, null));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> triggerSchedule(String id, boolean manual) {
        ReportSchedule s = getScheduleOrThrow(id);
        ReportTemplate tpl = getTemplateOrThrow(s.getTemplateId());
        if (manual) {
            requireTemplateEnabled(tpl);
        } else if (!TPL_ENABLED.equals(tpl.getStatus())) {
            // 模板停用时任务不再执行（含自动）—验收要求
            return Map.of("executed", false, "reason", "模板未启用，任务已跳过");
        }

        String content = buildReportContent(tpl);
        // 渠道推送：写发送日志（渠道未配置时记为 FAILED 并给出原因）
        String messageId = "RPT" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        Map<String, Object> sendResult =
                channelService.send(s.getSendType(), s.getReceiver(), content, messageId, tpl.getTemplateName());

        LocalDateTime now = LocalDateTime.now();
        s.setLastRunDate(now);
        s.setNextRunDate(nextRun(s.getCycleType(), s.getCycleConfig(), now));
        scheduleMapper.updateById(s);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("executed", true);
        out.put("scheduleId", s.getId());
        out.put("templateId", tpl.getId());
        out.put("templateName", tpl.getTemplateName());
        out.put("messageId", messageId);
        out.put("contentLength", content.length());
        out.put("send", sendResult);
        out.put("lastRunDate", s.getLastRunDate());
        out.put("nextRunDate", s.getNextRunDate());
        return out;
    }

    @Override
    public int runDueSchedules() {
        LocalDateTime now = LocalDateTime.now();
        List<ReportSchedule> due = scheduleMapper.selectList(new LambdaQueryWrapper<ReportSchedule>()
                .eq(ReportSchedule::getStatus, SCH_ENABLED)
                .isNotNull(ReportSchedule::getNextRunDate)
                .le(ReportSchedule::getNextRunDate, now));
        int executed = 0;
        for (ReportSchedule s : due) {
            try {
                Map<String, Object> r = triggerSchedule(s.getId(), false);
                if (Boolean.TRUE.equals(r.get("executed"))) {
                    executed++;
                }
            } catch (Exception ignored) {
                // 单任务失败不阻断其他任务；发送日志已记录原因
            }
        }
        return executed;
    }

    @Override
    public LocalDateTime nextRun(String cycleType, String cycleConfig, LocalDateTime from) {
        String type = StringUtils.hasText(cycleType) ? cycleType.trim().toUpperCase() : "DAILY";
        LocalTime at = parseTime(cycleConfig, "time", LocalTime.of(2, 0));
        return switch (type) {
            case "ONCE" -> {
                LocalDate d = parseDate(cycleConfig, "date", from.toLocalDate());
                LocalDateTime t = d.atTime(at);
                yield t.isAfter(from) ? t : null;
            }
            case "DAILY" -> {
                LocalDateTime t = from.toLocalDate().atTime(at);
                yield t.isAfter(from) ? t : t.plusDays(1);
            }
            case "WEEKLY" -> {
                DayOfWeek dow = parseDayOfWeek(cycleConfig, "dayOfWeek", DayOfWeek.MONDAY);
                LocalDateTime t = from.toLocalDate().atTime(at);
                int plus = (dow.getValue() - from.getDayOfWeek().getValue() + 7) % 7;
                LocalDateTime candidate = t.plusDays(plus);
                yield candidate.isAfter(from) ? candidate : candidate.plusWeeks(1);
            }
            case "MONTHLY" -> {
                int day = parseInt(cycleConfig, "dayOfMonth", 1, 1, 28);
                LocalDateTime candidate = from.toLocalDate().withDayOfMonth(day).atTime(at);
                if (candidate.isAfter(from)) {
                    yield candidate;
                }
                yield from.toLocalDate().plusMonths(1).withDayOfMonth(day).atTime(at);
            }
            default -> throw new BizException(ErrorCode.MISSING_PARAMETER, "不支持的周期类型: " + cycleType);
        };
    }

    // ------------------------------------------------------------------ helpers

    /** 生成报表内容：按字段配置输出 CSV（无模板引擎依赖） */
    private String buildReportContent(ReportTemplate tpl) {
        List<String[]> cols = parseFields(tpl.getFieldConfig());
        StringBuilder sb = new StringBuilder();
        sb.append('﻿');
        for (int i = 0; i < cols.size(); i++) {
            sb.append(cols.get(i)[1]);
            if (i < cols.size() - 1) sb.append(',');
        }
        sb.append('\n');
        // 数据行由数据源服务提供；此处输出模板口径声明，实际取数在报表查询页按同字段渲染
        sb.append("# 数据源=")
                .append(tpl.getDataSource())
                .append(" 报表类型=")
                .append(tpl.getReportType())
                .append(" 生成时间=")
                .append(LocalDateTime.now())
                .append('\n');
        return sb.toString();
    }

    /** 解析字段配置 JSON：[{"field":"key","label":"维度","order":1,"format":""}...] */
    private List<String[]> parseFields(String fieldConfig) {
        if (!StringUtils.hasText(fieldConfig)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "模板未配置字段");
        }
        try {
            JsonNode arr = objectMapper.readTree(fieldConfig);
            if (!arr.isArray() || arr.isEmpty()) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "字段配置至少选择一个字段");
            }
            List<String[]> out = new ArrayList<>();
            for (JsonNode n : arr) {
                String field = n.path("field").asText(null);
                if (!StringUtils.hasText(field)) {
                    throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "字段配置存在缺失 field 的项");
                }
                String label = n.path("label").asText(field);
                out.add(new String[] {field, label});
            }
            return out;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "字段配置 JSON 非法: " + e.getMessage());
        }
    }

    private void requireFields(String fieldConfig) {
        List<String[]> cols = parseFields(fieldConfig);
        if (cols.isEmpty()) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "字段配置至少选择一个字段");
        }
        // 校验字段是否属于该数据源（若配置了数据源）
        // 数据源校验在 validateTemplate 中完成
    }

    private void validateTemplate(ReportTemplate t) {
        if (!StringUtils.hasText(t.getTemplateName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "模板名称必填");
        }
        if (!StringUtils.hasText(t.getReportType())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "报表类型必填");
        }
        if (!StringUtils.hasText(t.getDataSource())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "数据源必填");
        }
        if (!DATA_SOURCE_FIELDS.containsKey(t.getDataSource())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "未知数据源: " + t.getDataSource());
        }
        if (StringUtils.hasText(t.getFieldConfig())) {
            // 校验每个字段都属于该数据源
            List<String> allowed = DATA_SOURCE_FIELDS.get(t.getDataSource()).stream()
                    .map(f -> f[0])
                    .toList();
            for (String[] f : parseFields(t.getFieldConfig())) {
                if (!allowed.contains(f[0])) {
                    throw new BizException(
                            ErrorCode.BUSINESS_RULE_VIOLATION, "字段 " + f[0] + " 不属于数据源 " + t.getDataSource());
                }
            }
        }
        if (StringUtils.hasText(t.getStatus())
                && !List.of(TPL_DRAFT, TPL_ENABLED, TPL_DISABLED).contains(t.getStatus())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "非法模板状态: " + t.getStatus());
        }
    }

    private void validateSchedule(ReportSchedule s) {
        if (!StringUtils.hasText(s.getScheduleName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "任务名称必填");
        }
        if (!StringUtils.hasText(s.getTemplateId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "必须关联报表模板");
        }
        String cycle =
                StringUtils.hasText(s.getCycleType()) ? s.getCycleType().trim().toUpperCase() : "";
        if (!List.of("ONCE", "DAILY", "WEEKLY", "MONTHLY").contains(cycle)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "周期类型必填且须为 ONCE/DAILY/WEEKLY/MONTHLY");
        }
        s.setCycleType(cycle);
        if (!StringUtils.hasText(s.getReceiver())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "接收人必填");
        }
        if (!StringUtils.hasText(s.getSendType())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "发送方式必填");
        }
        // 先校验周期配置可解析（避免保存非法配置）
        nextRun(cycle, s.getCycleConfig(), LocalDateTime.now());
    }

    private void requireTemplateEnabled(ReportTemplate tpl) {
        if (!TPL_ENABLED.equals(tpl.getStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "模板未启用，不可被定时任务引用: " + tpl.getTemplateName());
        }
    }

    private void pauseSchedulesOf(String templateId) {
        // 用 lambdaUpdate 显式 set，避免 updateById 对 null 字段跳过导致 NextRunDate 未清空
        scheduleMapper.update(
                null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<ReportSchedule>()
                        .eq(ReportSchedule::getTemplateId, templateId)
                        .eq(ReportSchedule::getStatus, SCH_ENABLED)
                        .set(ReportSchedule::getStatus, SCH_DISABLED)
                        .set(ReportSchedule::getNextRunDate, null));
    }

    private ReportTemplate getOrThrow(String id) {
        ReportTemplate t = getById(id);
        if (t == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "报表模板不存在: " + id);
        }
        return t;
    }

    private ReportTemplate getTemplateOrThrow(String id) {
        return getOrThrow(id);
    }

    private ReportSchedule getScheduleOrThrow(String id) {
        ReportSchedule s = scheduleMapper.selectById(id);
        if (s == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "定时任务不存在: " + id);
        }
        return s;
    }

    private JsonNode readConfig(String json) {
        if (!StringUtils.hasText(json)) {
            return null;
        }
        try {
            return objectMapper.readTree(json);
        } catch (Exception e) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "周期配置 JSON 非法: " + e.getMessage());
        }
    }

    private LocalTime parseTime(String json, String key, LocalTime def) {
        JsonNode n = readConfig(json);
        if (n == null || !n.hasNonNull(key)) return def;
        String v = n.path(key).asText();
        try {
            return LocalTime.parse(v.length() == 5 ? v + ":00" : v);
        } catch (Exception e) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, key + " 时间格式非法(需 HH:mm): " + v);
        }
    }

    private LocalDate parseDate(String json, String key, LocalDate def) {
        JsonNode n = readConfig(json);
        if (n == null || !n.hasNonNull(key)) return def;
        try {
            return LocalDate.parse(n.path(key).asText());
        } catch (Exception e) {
            throw new BizException(
                    ErrorCode.MISSING_PARAMETER, key + " 日期格式非法: " + n.path(key).asText());
        }
    }

    private int parseInt(String json, String key, int def, int min, int max) {
        JsonNode n = readConfig(json);
        if (n == null || !n.hasNonNull(key)) return def;
        int v = n.path(key).asInt(def);
        if (v < min || v > max) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, key + " 取值需在 " + min + "-" + max);
        }
        return v;
    }

    private DayOfWeek parseDayOfWeek(String json, String key, DayOfWeek def) {
        JsonNode n = readConfig(json);
        if (n == null || !n.hasNonNull(key)) return def;
        try {
            return DayOfWeek.valueOf(n.path(key).asText().trim().toUpperCase());
        } catch (Exception e) {
            throw new BizException(
                    ErrorCode.MISSING_PARAMETER,
                    key + " 取值非法(如 MONDAY): " + n.path(key).asText());
        }
    }

    /** 供测试/调试：当前支持的发送方式 */
    List<String> supportedSendTypes() {
        return List.of("STATION", "EMAIL", "SMS", "WECHAT", "DINGTALK");
    }

    /** 发送日志（由渠道服务写入，这里仅暴露查询辅助） */
    List<MessageSendLog> logsOf(String messageId) {
        return sendLogMapper.selectList(
                new LambdaQueryWrapper<MessageSendLog>().eq(MessageSendLog::getMessageId, messageId));
    }
}
