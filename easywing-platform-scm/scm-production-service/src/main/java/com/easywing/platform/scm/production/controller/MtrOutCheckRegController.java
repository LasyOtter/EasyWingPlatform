package com.easywing.platform.scm.production.controller;

import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.mapper.MtrOutCheckRegMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 需检测物料-送检清单 控制器（原系统 `PDC/MtrOutCheck/Reg`）
 * <p>
 * 从采购制单 + 成本核算 / 开发 BOM 推导应送检物料，并左连已登记的外检记录，
 * 用于「待新建 / 已新建」判断与发起送检。SQL 逻辑见 {@link MtrOutCheckRegMapper}。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/mtr-out-check-regs")
@Tag(name = "需检测物料清单")
public class MtrOutCheckRegController {

    private final MtrOutCheckRegMapper mapper;

    public MtrOutCheckRegController(MtrOutCheckRegMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "待送检清单（按采购制单+BOM/成本推导，含是否已登记）")
    public Result<PageResult<Map<String, Object>>> list(
            PageQuery query,
            @RequestParam(required = false) String poBeginDate,
            @RequestParam(required = false) String poEndDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "false") boolean onlyUnchecked) {
        String begin = blankToNull(poBeginDate);
        String end = blankToNull(poEndDate);
        String kw = blankToNull(keyword);
        long total = mapper.countReg(begin, end, kw, onlyUnchecked);
        int limit = (int) query.getSize();
        int offset = (int) ((query.getPage() - 1) * query.getSize());
        List<Map<String, Object>> records = total == 0
                ? List.of()
                : mapper.selectRegList(begin, end, kw, onlyUnchecked, limit, offset);
        return Result.ok(PageResult.of(records, total));
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
