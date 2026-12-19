package com.easywing.platform.scm.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.base.entity.ComReqField;
import com.easywing.platform.scm.base.entity.ComReqFieldCross;
import com.easywing.platform.scm.base.entity.StyleType;
import com.easywing.platform.scm.base.mapper.ComReqFieldCrossMapper;
import com.easywing.platform.scm.base.mapper.ComReqFieldMapper;
import com.easywing.platform.scm.base.mapper.StyleTypeMapper;
import com.easywing.platform.scm.base.service.ComReqFieldCrossService;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * ComReqFieldCross 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/com-req-field-crosses")
@Tag(name = "ComReqFieldCross")
public class ComReqFieldCrossController {

    private final ComReqFieldCrossService service;
    private final ComReqFieldMapper comReqFieldMapper;
    private final StyleTypeMapper styleTypeMapper;
    private final ComReqFieldCrossMapper comReqFieldCrossMapper;

    public ComReqFieldCrossController(
            ComReqFieldCrossService service,
            ComReqFieldMapper comReqFieldMapper,
            StyleTypeMapper styleTypeMapper,
            ComReqFieldCrossMapper comReqFieldCrossMapper) {
        this.service = service;
        this.comReqFieldMapper = comReqFieldMapper;
        this.styleTypeMapper = styleTypeMapper;
        this.comReqFieldCrossMapper = comReqFieldCrossMapper;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<ComReqFieldCross>> list(PageQuery query) {
        LambdaQueryWrapper<ComReqFieldCross> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ComReqFieldCross::getId);
        Page<ComReqFieldCross> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    /**
     * 某品类下的必填字段勾选状态（原 {@code DS/DesignReq/Req_Data}）。
     * <p>原 SQL 以 LEFT JOIN 交叉表的方式，为每个字段返回 {@code isCheck}：
     * 交叉表里有记录 = 已勾选。这里原样保留该语义。
     */
    @GetMapping("/req-fields")
    @Operation(summary = "品类下的必填字段勾选状态（isCheck=true 为已勾选）")
    public Result<List<Map<String, Object>>> reqFields(@RequestParam(required = false) String styleTypeId) {
        if (!StringUtils.hasText(styleTypeId)) {
            return Result.ok(List.of());
        }
        // 原 SQL：字段定义 LEFT JOIN 交叉表，交叉表有记录 = 已勾选。
        // 改为「字段定义 + 勾选集合」两次 Wrapper 查询后在内存合并。
        List<ComReqFieldCross> crosses = comReqFieldCrossMapper.selectList(new LambdaQueryWrapper<ComReqFieldCross>()
                .select(ComReqFieldCross::getReqFieldId)
                .eq(ComReqFieldCross::getSourceId, styleTypeId));
        java.util.Set<String> checked = new java.util.HashSet<>();
        for (ComReqFieldCross c : crosses) {
            if (c.getReqFieldId() != null) {
                checked.add(c.getReqFieldId());
            }
        }
        List<ComReqField> fields =
                comReqFieldMapper.selectList(new LambdaQueryWrapper<ComReqField>().orderByAsc(ComReqField::getRankNo));
        List<Map<String, Object>> rows = new java.util.ArrayList<>(fields.size());
        for (ComReqField bc : fields) {
            Map<String, Object> row = new java.util.LinkedHashMap<>();
            row.put("isCheck", checked.contains(bc.getId()) ? "true" : "false");
            row.put("id", bc.getId());
            row.put("fieldName", bc.getFieldName());
            row.put("fieldDesc", bc.getFieldDesc());
            row.put("remark", bc.getRemark());
            row.put("rankNo", bc.getRankNo());
            rows.add(row);
        }
        return Result.ok(rows);
    }

    /**
     * 保存某品类的必填字段配置（原 {@code DS/DesignReq/Save}）。
     * <p>原逻辑是「先删该品类的全部交叉记录，再按逗号串逐条插入」，
     * 这里保留同样的「全量覆盖」语义：前端传完整勾选集合即可。
     *
     * @param body {@code styleTypeId} 品类ID；{@code reqFieldIds} 勾选的必填字段ID（可为空数组表示清空）
     */
    @PostMapping("/req-fields")
    @Operation(summary = "保存品类必填字段配置（全量覆盖）")
    public Result<Map<String, Object>> saveReqFields(@RequestBody Map<String, Object> body) {
        String styleTypeId = body.get("styleTypeId") == null ? null : String.valueOf(body.get("styleTypeId"));
        if (!StringUtils.hasText(styleTypeId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "品类(StyleTypeId)必填");
        }
        if (styleTypeMapper.selectCount(new LambdaQueryWrapper<StyleType>().eq(StyleType::getId, styleTypeId)) == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "品类不存在: " + styleTypeId);
        }

        Object raw = body.get("reqFieldIds");
        List<String> ids = new java.util.ArrayList<>();
        if (raw instanceof java.util.Collection<?> c) {
            for (Object o : c) {
                if (o != null && StringUtils.hasText(String.valueOf(o))) {
                    ids.add(String.valueOf(o));
                }
            }
        } else if (raw instanceof String s && StringUtils.hasText(s)) {
            for (String part : s.split(",")) {
                if (StringUtils.hasText(part)) {
                    ids.add(part.trim());
                }
            }
        }

        // 全量覆盖：先清空该品类的配置
        comReqFieldCrossMapper.delete(
                new LambdaQueryWrapper<ComReqFieldCross>().eq(ComReqFieldCross::getSourceId, styleTypeId));
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        for (String reqFieldId : ids) {
            if (comReqFieldMapper.selectCount(new LambdaQueryWrapper<ComReqField>().eq(ComReqField::getId, reqFieldId))
                    == 0) {
                throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "必填字段不存在: " + reqFieldId);
            }
            ComReqFieldCross cross = new ComReqFieldCross();
            cross.setId(java.util.UUID.randomUUID().toString());
            cross.setSourceId(styleTypeId);
            cross.setReqFieldId(reqFieldId);
            cross.setCreateDate(now);
            comReqFieldCrossMapper.insert(cross);
        }
        Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("styleTypeId", styleTypeId);
        out.put("count", ids.size());
        return Result.ok(out);
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ComReqFieldCross> detail(@PathVariable String id) {
        ComReqFieldCross entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ComReqFieldCross不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<ComReqFieldCross> create(@RequestBody ComReqFieldCross entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<ComReqFieldCross> update(@PathVariable String id, @RequestBody ComReqFieldCross entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ComReqFieldCross不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ComReqFieldCross不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
