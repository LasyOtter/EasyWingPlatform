package com.easywing.platform.scm.system.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.service.HolidayService;
import com.easywing.platform.scm.system.service.PageMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 常用功能（原 Admin3/SysFun/ComUtils）
 * <p>原 id 取值：clearcache / updatemenuquerykeyword / ds-itemskc-oldimagepath / updateholiday。
 * 前两项与 Holiday 同步已在新系统有等价实现；旧图片路径回填依赖原 DS 业务，
 * 这里只保留可安全执行的三项，未知 id 不再静默成功，而是明确报错。
 */
@RestController
@RequestMapping("/api/v1/sys-fun")
@Tag(name = "常用功能")
public class SysFunController {

    private final PageMenuService pageMenuService;
    private final HolidayService holidayService;

    public SysFunController(PageMenuService pageMenuService, HolidayService holidayService) {
        this.pageMenuService = pageMenuService;
        this.holidayService = holidayService;
    }

    public record ComUtilsRequest(String id) {}

    @PostMapping("/com-utils")
    @Operation(summary = "常用功能（清理缓存/重建菜单搜索名/同步当年节假日）")
    public Result<Map<String, Object>> comUtils(@RequestBody ComUtilsRequest req) {
        String id = req == null || req.id() == null ? "" : req.id().trim().toLowerCase(Locale.ROOT);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", id);
        switch (id) {
            case "clearcache" -> {
                // 新系统无跨服务缓存清理接口；本地缓存由各服务自行维护，这里只确认请求并返回提示。
                out.put("message", "缓存清理请求已受理（新系统采用服务本地缓存，无集中缓存可清）");
            }
            case "updatemenuquerykeyword" -> {
                int updated = rebuildMenuQueryKeyword();
                out.put("updated", updated);
                out.put("message", "菜单搜索名称已重建");
            }
            case "updateholiday" -> {
                int year = java.time.LocalDate.now().getYear();
                int rows = holidayService.syncYear(year);
                out.put("year", year);
                out.put("rows", rows);
                out.put("message", "当年工作日数据已同步");
            }
            case "ds-itemskc-oldimagepath" -> throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    "旧SKC图片路径回填依赖原 DS/ItemSkc 业务模块，新系统暂未提供该维护工具");
            default -> throw new BizException(ErrorCode.MISSING_PARAMETER, "未知常用功能: " + id);
        }
        return Result.ok(out);
    }

    private int rebuildMenuQueryKeyword() {
        java.util.List<com.easywing.platform.scm.system.entity.PageMenu> all = pageMenuService.list();
        java.util.Map<Integer, com.easywing.platform.scm.system.entity.PageMenu> byId = new java.util.HashMap<>();
        for (com.easywing.platform.scm.system.entity.PageMenu menu : all) {
            byId.put(menu.getId(), menu);
        }
        int updated = 0;
        for (com.easywing.platform.scm.system.entity.PageMenu menu : all) {
            java.util.Deque<String> names = new java.util.ArrayDeque<>();
            com.easywing.platform.scm.system.entity.PageMenu cur = menu;
            int guard = 0;
            while (cur != null && guard++ < 10) {
                if (org.springframework.util.StringUtils.hasText(cur.getName())) {
                    names.addFirst(cur.getName().trim());
                }
                Integer pid = cur.getParentId();
                cur = (pid == null || pid == 0) ? null : byId.get(pid);
            }
            String keyword = String.join("/", names);
            if (!keyword.equals(menu.getQueryKeyword())) {
                menu.setQueryKeyword(keyword);
                pageMenuService.updateById(menu);
                updated++;
            }
        }
        return updated;
    }
}
