package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.constant.ScmStatus;
import com.easywing.platform.scm.design.entity.Design;
import com.easywing.platform.scm.design.entity.DesignVersion;
import com.easywing.platform.scm.design.entity.DevBomHeader;
import com.easywing.platform.scm.design.mapper.DesignMapper;
import com.easywing.platform.scm.design.mapper.DevBomHeaderMapper;
import com.easywing.platform.scm.design.service.DesignService;
import com.easywing.platform.scm.design.service.DesignVersionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.Serializable;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 设计管理 服务实现
 * <p>
 * 覆盖 CRUD，植入设计编号唯一、必填校验、删除保护、发布状态机与版本管理
 * （Task 23：修改已发布设计自动生成新版本、版本快照回溯与主管回滚）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DesignServiceImpl extends ServiceImpl<DesignMapper, Design> implements DesignService {

    private static final String PUBLISHED = "PUBLISHED";
    private static final String ARCHIVED = "ARCHIVED";

    private final DesignVersionService versionService;
    private final DevBomHeaderMapper devBomHeaderMapper;
    private final ObjectMapper objectMapper;

    public DesignServiceImpl(
            DesignVersionService versionService, DevBomHeaderMapper devBomHeaderMapper, ObjectMapper objectMapper) {
        this.versionService = versionService;
        this.devBomHeaderMapper = devBomHeaderMapper;
        this.objectMapper = objectMapper;
    }

    /** 主档必填：设计编号、设计师、款式 */
    private void validateRequired(Design e) {
        if (!StringUtils.hasText(e.getDesignCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "设计编号(DesignCode)必填");
        }
        if (!StringUtils.hasText(e.getDesigner())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "设计师(Designer)必填");
        }
        if (!StringUtils.hasText(e.getStyleType1())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "款式(StyleType1)必填");
        }
    }

    /** 设计编号唯一（排除自身） */
    private void validateCode(Design e) {
        if (!StringUtils.hasText(e.getDesignCode())) {
            return;
        }
        LambdaQueryWrapper<Design> q = new LambdaQueryWrapper<>();
        q.eq(Design::getDesignCode, e.getDesignCode());
        if (StringUtils.hasText(e.getId())) {
            q.ne(Design::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "设计编号已存在: " + e.getDesignCode());
        }
    }

    /** 版本号递增：V1.9 -> V2.0，其余末位 +1 */
    private String nextVersionNo(String current) {
        if (!StringUtils.hasText(current)) {
            return "V1.0";
        }
        String[] parts = current.replace("V", "").split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = Integer.parseInt(parts[1]);
        if (minor >= 9) {
            return "V" + (major + 1) + ".0";
        }
        return "V" + major + "." + (minor + 1);
    }

    /** 设计对象 → JSON 快照 */
    private String snapshot(Design e) {
        try {
            return objectMapper.writeValueAsString(e);
        } catch (JsonProcessingException ex) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "设计快照序列化失败: " + ex.getMessage());
        }
    }

    /** JSON 快照 → 设计对象 */
    private Design restoreSnapshot(String json) {
        try {
            return objectMapper.readValue(json, Design.class);
        } catch (JsonProcessingException ex) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "设计快照还原失败: " + ex.getMessage());
        }
    }

    @Override
    public boolean save(Design entity) {
        validateRequired(entity);
        validateCode(entity);
        if (!StringUtils.hasText(entity.getDesignStatus())) {
            entity.setDesignStatus(ScmStatus.DRAFT);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(Design entity) {
        Design old = getById(entity.getId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计不存在: " + entity.getId());
        }
        if (ARCHIVED.equals(old.getDesignStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已归档设计不可编辑");
        }
        validateCode(entity);
        // 已发布设计被编辑：要求变更说明并自动生成新版本快照，然后回退草稿
        if (PUBLISHED.equals(old.getDesignStatus())) {
            if (!StringUtils.hasText(entity.getRemark())) {
                throw new BizException(ErrorCode.MISSING_PARAMETER, "修改已发布设计需填写变更说明(Remark)");
            }
            createVersion(old.getId(), entity.getRemark(), entity.getModifyBy());
            entity.setDesignStatus(ScmStatus.DRAFT);
        }
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        Design old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计不存在: " + id);
        }
        if (PUBLISHED.equals(old.getDesignStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已发布设计不可删除");
        }
        if (ARCHIVED.equals(old.getDesignStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已归档设计不可删除");
        }
        // 删除保护：存在关联 BOM(DS_DevBomHeader.DsId)时禁止删除
        if (devBomHeaderMapper.selectCount(
                        new LambdaQueryWrapper<DevBomHeader>().eq(DevBomHeader::getDsId, old.getId()))
                > 0) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "存在关联开发BOM，禁止删除设计档案");
        }
        // 级联清理版本记录
        versionService.remove(new LambdaQueryWrapper<DesignVersion>().eq(DesignVersion::getDsId, old.getId()));
        return super.removeById(id);
    }

    @Override
    public void publish(String id) {
        Design e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计不存在: " + id);
        }
        if (PUBLISHED.equals(e.getDesignStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "设计已发布");
        }
        validateRequired(e);
        e.setDesignStatus(PUBLISHED);
        super.updateById(e);
    }

    @Override
    public void unpublish(String id) {
        Design e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计不存在: " + id);
        }
        if (!PUBLISHED.equals(e.getDesignStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "设计未发布");
        }
        e.setDesignStatus(ScmStatus.DRAFT);
        super.updateById(e);
    }

    @Override
    public void archive(String id, String reason) {
        Design e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计不存在: " + id);
        }
        if (!StringUtils.hasText(reason)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "归档原因必填");
        }
        if (ARCHIVED.equals(e.getDesignStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "设计已归档");
        }
        e.setDesignStatus(ARCHIVED);
        e.setRemark(reason);
        super.updateById(e);
    }

    @Override
    public void restore(String id) {
        Design e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计不存在: " + id);
        }
        if (!ARCHIVED.equals(e.getDesignStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "设计未归档");
        }
        e.setDesignStatus(ScmStatus.DRAFT);
        super.updateById(e);
    }

    @Override
    public DesignVersion createVersion(String id, String changeDesc, String changeBy) {
        Design e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计不存在: " + id);
        }
        if (!StringUtils.hasText(changeDesc)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "变更说明(changeDesc)必填");
        }
        // 上一版本失效，新版本成为当前生效版本
        DesignVersion current = versionService.getCurrent(id);
        versionService
                .lambdaUpdate()
                .eq(DesignVersion::getDsId, id)
                .eq(DesignVersion::getIsCurrent, true)
                .set(DesignVersion::getIsCurrent, false)
                .update();

        DesignVersion v = new DesignVersion();
        v.setDsId(id);
        v.setVersionNo(nextVersionNo(current == null ? null : current.getVersionNo()));
        v.setChangeDesc(changeDesc);
        v.setChangeBy(changeBy);
        v.setChangeDate(LocalDateTime.now());
        v.setSnapshot(snapshot(e));
        v.setIsCurrent(true);
        versionService.save(v);
        return v;
    }

    @Override
    public Design getVersionSnapshot(String versionId) {
        DesignVersion v = versionService.getById(versionId);
        if (v == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计版本不存在: " + versionId);
        }
        return restoreSnapshot(v.getSnapshot());
    }

    @Override
    public void rollback(String id, String versionId) {
        Design e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计不存在: " + id);
        }
        if (ARCHIVED.equals(e.getDesignStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已归档设计不可回滚");
        }
        DesignVersion v = versionService.getById(versionId);
        if (v == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计版本不存在: " + versionId);
        }
        if (!id.equals(v.getDsId())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "版本不属于该设计档案");
        }
        // 快照还原，原历史版本成为当前生效版本
        Design restored = restoreSnapshot(v.getSnapshot());
        // restore
        restored.setId(id);
        super.updateById(restored);
        versionService
                .lambdaUpdate()
                .eq(DesignVersion::getDsId, id)
                .set(DesignVersion::getIsCurrent, false)
                .update();
        versionService
                .lambdaUpdate()
                .eq(DesignVersion::getId, versionId)
                .set(DesignVersion::getIsCurrent, true)
                .update();
    }

    @Override
    public void editLevel(String id, String styleType2, String styleType3, String sELevel, String bandId) {
        Design e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计不存在: " + id);
        }
        if (ARCHIVED.equals(e.getDesignStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已归档设计不可编辑");
        }
        // 原 DesignSELevelEdit._Edit 只更新这四个字段，不改主档其余内容
        e.setStyleType2(styleType2);
        e.setStyleType3(styleType3);
        e.setSELevel(sELevel);
        e.setBandId(bandId);
        super.updateById(e);
    }
}
