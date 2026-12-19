package com.easywing.platform.scm.system.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.easywing.platform.scm.system.entity.HelpDoc;
import com.easywing.platform.scm.system.entity.HelpDocViewLog;
import com.easywing.platform.scm.system.entity.Member;
import com.easywing.platform.scm.system.entity.MenuVisitLog;
import com.easywing.platform.scm.system.entity.Notice;
import com.easywing.platform.scm.system.entity.NoticeViewLog;
import com.easywing.platform.scm.system.entity.PageMenu;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 系统日志复合查询 Mapper（文档查看日志 / 通知查看日志）。
 * <p>
 * 原 join / 聚合查询已全部拆为单表 Wrapper 查询，在 Java 内存中合并、筛选、
 * 汇总并截取分页。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface LogQueryMapper {

    /** 文档查看日志总数（等价原 SUM：dl JOIN SYS_HelpDoc ON d.Id = dl.DocId） */
    default long countDocViewLogs(@Param("pageCode") String pageCode) {
        return selectDocViewLogEntries(pageCode).size();
    }

    /** 文档查看日志分页（标题/页面名回填），按 CreateDate 倒序 */
    default List<Map<String, Object>> selectDocViewLogs(
            @Param("pageCode") String pageCode, @Param("size") int size, @Param("offset") int offset) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (DocViewEntry e : selectDocViewLogEntries(pageCode)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", e.log.getId());
            row.put("docId", e.log.getDocId());
            row.put("docTitle", e.doc.getDocTitle());
            row.put("pageCode", e.doc.getPageCode());
            row.put("pageName", e.pageName);
            row.put("createBy", e.log.getCreateBy());
            row.put("createDate", e.log.getCreateDate());
            rows.add(row);
        }
        return slice(rows, size, offset);
    }

    /** 通知查看日志总数（等价原 SUM：nl JOIN SYS_Notice ON n.Id = nl.NoticeId） */
    default long countNoticeViewLogs(@Param("noticeId") Integer noticeId) {
        return selectNoticeViewLogEntries(noticeId).size();
    }

    /** 通知查看日志分页（通知标题回填），按 CreateDate 倒序 */
    default List<Map<String, Object>> selectNoticeViewLogs(
            @Param("noticeId") Integer noticeId, @Param("size") int size, @Param("offset") int offset) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (NoticeViewEntry e : selectNoticeViewLogEntries(noticeId)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", e.log.getId());
            row.put("noticeId", e.log.getNoticeId());
            row.put("noticeTitle", e.notice.getNoticeTitle());
            row.put("createBy", e.log.getCreateBy());
            row.put("createDate", e.log.getCreateDate());
            rows.add(row);
        }
        return slice(rows, size, offset);
    }

    /** 菜单访问汇总；分组列由调用方白名单决定（MenuName / UserName / null） */
    default List<Map<String, Object>> selectMenuVisitSummary(
            @Param("groupCol") String groupCol,
            @Param("beginDate") String beginDate,
            @Param("endDate") String endDate) {
        LocalDateTime begin = parseDate(beginDate);
        LocalDateTime end = parseDate(endDate);
        List<MenuVisitLog> logs = Db.list(
                new QueryWrapper<MenuVisitLog>().select("MenuName", "UserName", "UserId", "MenuId", "CreatedOn"));
        List<MenuVisitLog> filtered = new ArrayList<>();
        for (MenuVisitLog log : logs) {
            LocalDateTime created = log.getCreatedOn();
            if (begin != null && (created == null || created.isBefore(begin))) {
                continue;
            }
            if (end != null && (created == null || !created.isBefore(end))) {
                continue;
            }
            filtered.add(log);
        }
        if (groupCol == null) {
            Map<String, Object> row = summarize(filtered);
            row.put("groupKey", "");
            return List.of(row);
        }
        Map<String, List<MenuVisitLog>> grouped = new LinkedHashMap<>();
        for (MenuVisitLog log : filtered) {
            String key;
            if ("MenuName".equals(groupCol)) {
                key = log.getMenuName() == null ? "" : log.getMenuName();
            } else if ("UserName".equals(groupCol)) {
                key = log.getUserName() == null ? "" : log.getUserName();
            } else {
                throw new IllegalArgumentException("非法分组列: " + groupCol);
            }
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(log);
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map.Entry<String, List<MenuVisitLog>> entry : grouped.entrySet()) {
            Map<String, Object> row = summarize(entry.getValue());
            row.put("MenuName".equals(groupCol) ? "menuName" : "userName", entry.getKey());
            out.add(row);
        }
        out.sort(Comparator.comparingLong((Map<String, Object> r) -> ((Number) r.get("recCount")).longValue())
                .reversed());
        return out;
    }

    /** SYS_Member 两个设计师代号字段的全局最大值（原 UNION ALL + MAX），Java 侧取最大值 */
    default String selectMaxDesignerCode() {
        List<Member> members = Db.list(new QueryWrapper<Member>().select("DesignerIdtfCode", "DesignerIdtfCode2"));
        String max = null;
        for (Member m : members) {
            for (String c : new String[] {m.getDesignerIdtfCode(), m.getDesignerIdtfCode2()}) {
                if (c == null) {
                    continue;
                }
                if (max == null || c.compareTo(max) > 0) {
                    max = c;
                }
            }
        }
        return max;
    }

    private static List<Map<String, Object>> slice(List<Map<String, Object>> rows, int size, int offset) {
        int from = Math.max(offset, 0);
        if (from >= rows.size()) {
            return List.of();
        }
        int to = size <= 0 ? rows.size() : Math.min(rows.size(), from + size);
        return rows.subList(from, to);
    }

    private static LocalDateTime parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String v = value.trim();
        try {
            return LocalDateTime.parse(v);
        } catch (RuntimeException ignored) {
            // 尝试 yyyy-MM-dd
        }
        try {
            return LocalDate.parse(v).atStartOfDay();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static Map<String, Object> summarize(List<MenuVisitLog> logs) {
        long recCount = logs.size();
        Set<Integer> users = new HashSet<>();
        Set<Integer> menus = new HashSet<>();
        Set<LocalDate> days = new HashSet<>();
        for (MenuVisitLog log : logs) {
            if (log.getUserId() != null) {
                users.add(log.getUserId());
            }
            if (log.getMenuId() != null) {
                menus.add(log.getMenuId());
            }
            if (log.getCreatedOn() != null) {
                days.add(log.getCreatedOn().toLocalDate());
            }
        }
        int userCount = users.size();
        BigDecimal countAvg = userCount == 0
                ? null
                : BigDecimal.valueOf(recCount).divide(BigDecimal.valueOf(userCount), 2, RoundingMode.HALF_UP);
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("recCount", recCount);
        row.put("userCount", (long) userCount);
        row.put("menuCount", (long) menus.size());
        row.put("countAvg", countAvg);
        row.put("visitDay", (long) days.size());
        return row;
    }

    final class DocViewEntry {
        final HelpDocViewLog log;
        final HelpDoc doc;
        final String pageName;

        DocViewEntry(HelpDocViewLog log, HelpDoc doc, String pageName) {
            this.log = log;
            this.doc = doc;
            this.pageName = pageName;
        }
    }

    private static List<DocViewEntry> selectDocViewLogEntries(String pageCode) {
        List<HelpDocViewLog> logs =
                Db.list(new QueryWrapper<HelpDocViewLog>().select("Id", "DocId", "CreateBy", "CreateDate"));
        if (logs.isEmpty()) {
            return List.of();
        }
        Set<String> docIds = logs.stream()
                .map(HelpDocViewLog::getDocId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (docIds.isEmpty()) {
            return List.of();
        }
        QueryWrapper<HelpDoc> docQw =
                new QueryWrapper<HelpDoc>().select("Id", "PageCode", "DocTitle").in("Id", docIds);
        if (pageCode != null && !pageCode.isEmpty()) {
            docQw.eq("PageCode", pageCode);
        }
        Map<String, HelpDoc> docById =
                Db.list(docQw).stream().collect(Collectors.toMap(HelpDoc::getId, d -> d, (a, b) -> a));
        if (docById.isEmpty()) {
            return List.of();
        }
        Set<String> pageCodes = docById.values().stream()
                .map(HelpDoc::getPageCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<String, PageMenu> menuByCode = new HashMap<>();
        if (!pageCodes.isEmpty()) {
            for (PageMenu pm :
                    Db.list(new QueryWrapper<PageMenu>().select("Code", "Name").in("Code", pageCodes))) {
                menuByCode.putIfAbsent(pm.getCode(), pm);
            }
        }
        List<DocViewEntry> entries = new ArrayList<>();
        for (HelpDocViewLog log : logs) {
            HelpDoc doc = docById.get(log.getDocId());
            if (doc == null) {
                continue;
            }
            PageMenu pm = doc.getPageCode() == null ? null : menuByCode.get(doc.getPageCode());
            entries.add(new DocViewEntry(log, doc, pm == null ? null : pm.getName()));
        }
        entries.sort(Comparator.comparing(
                (DocViewEntry e) -> e.log.getCreateDate(), Comparator.nullsLast(Comparator.reverseOrder())));
        return entries;
    }

    final class NoticeViewEntry {
        final NoticeViewLog log;
        final Notice notice;

        NoticeViewEntry(NoticeViewLog log, Notice notice) {
            this.log = log;
            this.notice = notice;
        }
    }

    private static List<NoticeViewEntry> selectNoticeViewLogEntries(Integer noticeId) {
        QueryWrapper<NoticeViewLog> logQw =
                new QueryWrapper<NoticeViewLog>().select("Id", "NoticeId", "CreateBy", "CreateDate");
        if (noticeId != null) {
            logQw.eq("NoticeId", noticeId);
        }
        List<NoticeViewLog> logs = Db.list(logQw);
        if (logs.isEmpty()) {
            return List.of();
        }
        Set<Integer> noticeIds = logs.stream()
                .map(NoticeViewLog::getNoticeId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (noticeIds.isEmpty()) {
            return List.of();
        }
        Map<Integer, Notice> noticeById =
                Db.list(new QueryWrapper<Notice>().select("Id", "NoticeTitle").in("Id", noticeIds)).stream()
                        .collect(Collectors.toMap(Notice::getId, n -> n, (a, b) -> a));
        List<NoticeViewEntry> entries = new ArrayList<>();
        for (NoticeViewLog log : logs) {
            Notice notice = noticeById.get(log.getNoticeId());
            if (notice == null) {
                continue;
            }
            entries.add(new NoticeViewEntry(log, notice));
        }
        entries.sort(Comparator.comparing(
                (NoticeViewEntry e) -> e.log.getCreateDate(), Comparator.nullsLast(Comparator.reverseOrder())));
        return entries;
    }
}
