package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.base.client.DesignClient;
import com.easywing.platform.scm.base.entity.StyleType;
import com.easywing.platform.scm.base.mapper.StyleTypeMapper;
import com.easywing.platform.scm.base.service.StyleTypeService;
import com.easywing.platform.scm.common.api.Result;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 款式类型 服务实现
 * <p>
 * 覆盖 CRUD，植入分类树业务规则：编码唯一、同父级重名校验、删除保护、
 * 启停状态机（停用校验存在关联设计档案则禁止，Task 22）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class StyleTypeServiceImpl extends ServiceImpl<StyleTypeMapper, StyleType> implements StyleTypeService {

    private final DesignClient designClient;

    public StyleTypeServiceImpl(DesignClient designClient) {
        this.designClient = designClient;
    }

    @Override
    public boolean save(StyleType entity) {
        validateCode(entity);
        validateNameUnique(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(StyleType entity) {
        validateCode(entity);
        validateNameUnique(entity);
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        // 删除保护：存在下级分类禁止删除
        if (count(new LambdaQueryWrapper<StyleType>().eq(StyleType::getParentId, id)) > 0) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "存在下级分类，禁止删除");
        }
        // 删除保护：存在关联设计档案（DS_Design.StyleType1）禁止删除
        if (hasReferencedDesign(String.valueOf(id))) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "款式类型下仍有关联设计档案，禁止删除");
        }
        return super.removeById(id);
    }

    @Override
    public List<StyleType> tree() {
        return list(new LambdaQueryWrapper<StyleType>().orderByAsc(StyleType::getRankNo));
    }

    @Override
    public void setStatus(String id, boolean enabled) {
        StyleType exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "款式类型不存在: " + id);
        }
        if (!enabled) {
            // 停用校验：存在关联设计档案禁止停用（DS_Design.StyleType1 跨服务 Feign）
            if (hasReferencedDesign(id)) {
                throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "款式类型下仍有关联设计档案，禁止停用: " + exist.getName());
            }
        }
        lambdaUpdate()
                .eq(StyleType::getId, id)
                .set(StyleType::getIsEnabled, enabled)
                .update();
    }

    /** 是否存在关联设计档案（Feign 查询设计服务；服务不可用时不拦截停用并降级放行） */
    private boolean hasReferencedDesign(String styleTypeId) {
        try {
            Result<Object> remote = designClient.listByStyleType(styleTypeId, 1, 1);
            if (remote != null
                    && remote.isSuccess()
                    && remote.getData() instanceof Map<?, ?> data
                    && data.get("total") instanceof Number total) {
                return total.longValue() > 0;
            }
        } catch (Exception ignored) {
            // 设计服务不可用时降级放行，避免基础资料停用被跨服务故障阻断
        }
        return false;
    }

    /** 编码唯一（排除自身） */
    private void validateCode(StyleType e) {
        if (!StringUtils.hasText(e.getCode())) {
            return;
        }
        LambdaQueryWrapper<StyleType> q = new LambdaQueryWrapper<>();
        q.eq(StyleType::getCode, e.getCode());
        if (StringUtils.hasText(e.getId())) {
            q.ne(StyleType::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "分类编码已存在: " + e.getCode());
        }
    }

    /** 同父级下名称唯一 */
    private void validateNameUnique(StyleType e) {
        if (!StringUtils.hasText(e.getName())) {
            return;
        }
        LambdaQueryWrapper<StyleType> q = new LambdaQueryWrapper<>();
        q.eq(StyleType::getName, e.getName());
        if (StringUtils.hasText(e.getParentId())) {
            q.eq(StyleType::getParentId, e.getParentId());
        } else {
            q.isNull(StyleType::getParentId);
        }
        if (StringUtils.hasText(e.getId())) {
            q.ne(StyleType::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "同父级下分类名称已存在: " + e.getName());
        }
    }
}
