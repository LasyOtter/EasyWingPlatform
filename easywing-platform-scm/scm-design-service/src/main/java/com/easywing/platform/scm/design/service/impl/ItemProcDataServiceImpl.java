package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemProcData;
import com.easywing.platform.scm.design.entity.ItemProcTplLine;
import com.easywing.platform.scm.design.mapper.ItemProcDataMapper;
import com.easywing.platform.scm.design.mapper.ItemProcTplLineMapper;
import com.easywing.platform.scm.design.service.ItemProcDataService;
import java.io.Serializable;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 工序档案 服务实现（原 {@code EXT/ItemProcData}）
 * <p>
 * 移植原系统规则：
 * <ol>
 *   <li>工序编码（ProcCode）全局唯一</li>
 *   <li>工序描述（ProcDesc）全局唯一</li>
 *   <li>工时非负；等级须存在（用于按 {@code 等级时薪 × 工时 / 3600} 算工价）</li>
 *   <li>删除保护：存在下级工序、或被工序模板明细引用时禁止删除</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemProcDataServiceImpl extends ServiceImpl<ItemProcDataMapper, ItemProcData>
        implements ItemProcDataService {

    private final ItemProcTplLineMapper procTplLineMapper;

    public ItemProcDataServiceImpl(ItemProcTplLineMapper procTplLineMapper) {
        this.procTplLineMapper = procTplLineMapper;
    }

    @Override
    public boolean save(ItemProcData entity) {
        validate(entity, null);
        validateParent(entity.getAtt5(), null);
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemProcData entity) {
        validate(entity, entity.getId());
        // 不可把自身设为父工序
        if (StringUtils.hasText(entity.getAtt5()) && entity.getAtt5().equals(entity.getId())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "不可将工序自身设为父工序");
        }
        validateParent(entity.getAtt5(), entity.getId());
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        if (count(new LambdaQueryWrapper<ItemProcData>().eq(ItemProcData::getAtt5, id)) > 0) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "存在下级工序，禁止删除");
        }
        Long tplRef = procTplLineMapper.selectCount(
                new LambdaQueryWrapper<ItemProcTplLine>().eq(ItemProcTplLine::getProcDataId, id.toString()));
        if (tplRef != null && tplRef > 0) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "工序已被工序模板引用，禁止删除");
        }
        return super.removeById(id);
    }

    @Override
    public List<ItemProcData> tree() {
        return list(new LambdaQueryWrapper<ItemProcData>().orderByAsc(ItemProcData::getCreateDate));
    }

    /** 原 _Add/_Edit 校验：编码唯一 + 描述唯一 + 名称必填 + 工时非负 */
    private void validate(ItemProcData e, String selfId) {
        if (!StringUtils.hasText(e.getProcName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "工序名称(ProcName)必填");
        }
        if (e.getTaskTime() != null && e.getTaskTime() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "标准工时不可为负");
        }
        if (StringUtils.hasText(e.getProcCode())) {
            boolean dup = lambdaQuery()
                    .eq(ItemProcData::getProcCode, e.getProcCode().trim())
                    .ne(selfId != null, ItemProcData::getId, selfId)
                    .exists();
            if (dup) {
                throw new BizException(
                        ErrorCode.RESOURCE_ALREADY_EXISTS,
                        String.format("工序编码【%s】已存在，请检查数据", e.getProcCode().trim()));
            }
        }
        if (StringUtils.hasText(e.getProcDesc())) {
            boolean dup = lambdaQuery()
                    .eq(ItemProcData::getProcDesc, e.getProcDesc().trim())
                    .ne(selfId != null, ItemProcData::getId, selfId)
                    .exists();
            if (dup) {
                throw new BizException(
                        ErrorCode.RESOURCE_ALREADY_EXISTS,
                        String.format("工序描述【%s】已存在，请检查数据", e.getProcDesc().trim()));
            }
        }
    }

    /** 父工序存在性校验（排除自身） */
    private void validateParent(String parentId, String selfId) {
        if (!StringUtils.hasText(parentId)) {
            return;
        }
        if (parentId.equals(selfId)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "不可将工序自身设为父工序");
        }
        if (getById(parentId) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "父工序不存在: " + parentId);
        }
    }
}
