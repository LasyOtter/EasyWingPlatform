package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.base.entity.ComDataHeader;
import com.easywing.platform.scm.base.mapper.ComDataHeaderMapper;
import com.easywing.platform.scm.base.service.ComDataHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用数据字典 服务实现（Task 8，主从维护）
 * <p>
 * 单表结构，以 `HeadCode` 建立主从关系：头的 `Code` → 明细的 `HeadCode`。
 * 约束：类型编码唯一；类型下有明细时禁止删除；明细的 HeadCode 必须指向已存在类型。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ComDataHeaderServiceImpl extends ServiceImpl<ComDataHeaderMapper, ComDataHeader>
        implements ComDataHeaderService {

    @Override
    public List<Map<String, Object>> listTypes() {
        // 头：HeadCode 为空/空白（尚未归属任何类型）
        List<ComDataHeader> heads = lambdaQuery()
                .and(w -> w.isNull(ComDataHeader::getHeadCode).or().eq(ComDataHeader::getHeadCode, ""))
                .orderByAsc(ComDataHeader::getRankNo)
                .orderByDesc(ComDataHeader::getCreateDate)
                .list();
        List<Map<String, Object>> out = new ArrayList<>();
        for (ComDataHeader h : heads) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("headId", h.getHeadId());
            m.put("code", h.getCode());
            m.put("name", h.getName());
            m.put("category", h.getCategory());
            m.put("rankNo", h.getRankNo());
            m.put("isEnabled", h.getIsEnabled());
            m.put("queryKeyword", h.getQueryKeyword());
            m.put("remark", h.getRemark());
            m.put("itemCount", StringUtils.hasText(h.getCode()) ? countItems(h.getCode()) : 0L);
            out.add(m);
        }
        return out;
    }

    @Override
    public List<ComDataHeader> listItems(String headCode) {
        if (!StringUtils.hasText(headCode)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "字典类型编码(HeadCode)必填");
        }
        return lambdaQuery()
                .eq(ComDataHeader::getHeadCode, headCode)
                .orderByAsc(ComDataHeader::getRankNo)
                .orderByDesc(ComDataHeader::getCreateDate)
                .list();
    }

    @Override
    public ComDataHeader createType(ComDataHeader entity) {
        requireTypeCode(entity);
        if (codeExists(entity.getCode(), null)) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "字典类型编码已存在: " + entity.getCode());
        }
        entity.setHeadId(null);
        // 类型行不归属任何父类型
        entity.setHeadCode(null);
        entity.setLineId(null);
        if (entity.getIsEnabled() == null) {
            entity.setIsEnabled(true);
        }
        save(entity);
        return entity;
    }

    @Override
    public ComDataHeader updateType(String id, ComDataHeader entity) {
        ComDataHeader exist = getOrThrow(id);
        requireTypeCode(entity);
        if (codeExists(entity.getCode(), id)) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "字典类型编码已存在: " + entity.getCode());
        }
        String oldCode = exist.getCode();
        entity.setHeadId(id);
        entity.setHeadCode(null);
        updateById(entity);
        // 编码变更时同步明细的 HeadCode，避免主从断链
        if (StringUtils.hasText(oldCode) && !oldCode.equals(entity.getCode())) {
            lambdaUpdate().eq(ComDataHeader::getHeadCode, oldCode)
                    .set(ComDataHeader::getHeadCode, entity.getCode())
                    .update();
        }
        return getById(id);
    }

    @Override
    public void deleteType(String id) {
        ComDataHeader exist = getOrThrow(id);
        long items = StringUtils.hasText(exist.getCode()) ? countItems(exist.getCode()) : 0L;
        if (items > 0) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT,
                    "该字典类型下仍有 " + items + " 条明细，请先删除明细");
        }
        removeById(id);
    }

    @Override
    public ComDataHeader saveItem(String headCode, ComDataHeader entity) {
        if (!StringUtils.hasText(headCode)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "字典类型编码(HeadCode)必填");
        }
        if (!codeExists(headCode, null)) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "字典类型不存在: " + headCode);
        }
        if (!StringUtils.hasText(entity.getName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "明细名称(Name)必填");
        }
        if (entity.getIsEnabled() == null) {
            entity.setIsEnabled(true);
        }
        entity.setHeadCode(headCode);
        if (StringUtils.hasText(entity.getHeadId())) {
            ComDataHeader exist = getOrThrow(entity.getHeadId());
            if (StringUtils.hasText(exist.getHeadCode()) && !headCode.equals(exist.getHeadCode())) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                        "明细不属于该字典类型: " + exist.getHeadCode());
            }
            updateById(entity);
        } else {
            entity.setHeadId(null);
            save(entity);
        }
        return entity;
    }

    @Override
    public void deleteItem(String id) {
        ComDataHeader exist = getOrThrow(id);
        if (!StringUtils.hasText(exist.getHeadCode())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    "该记录是字典类型（头），请从类型列表删除");
        }
        removeById(id);
    }

    @Override
    public long countItems(String headCode) {
        if (!StringUtils.hasText(headCode)) {
            return 0L;
        }
        return lambdaQuery().eq(ComDataHeader::getHeadCode, headCode).count();
    }

    // ------------------------------------------------------------------ helpers

    private void requireTypeCode(ComDataHeader entity) {
        if (!StringUtils.hasText(entity.getCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "字典类型编码(Code)必填");
        }
        if (!StringUtils.hasText(entity.getName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "字典类型名称(Name)必填");
        }
    }

    /** 编码是否已被某个类型占用（排除指定 id） */
    private boolean codeExists(String code, String excludeId) {
        if (!StringUtils.hasText(code)) {
            return false;
        }
        LambdaQueryWrapper<ComDataHeader> w = new LambdaQueryWrapper<ComDataHeader>()
                .eq(ComDataHeader::getCode, code)
                .and(q -> q.isNull(ComDataHeader::getHeadCode).or().eq(ComDataHeader::getHeadCode, ""));
        if (StringUtils.hasText(excludeId)) {
            w.ne(ComDataHeader::getHeadId, excludeId);
        }
        return count(w) > 0;
    }

    private ComDataHeader getOrThrow(String id) {
        ComDataHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "字典记录不存在: " + id);
        }
        return e;
    }
}
