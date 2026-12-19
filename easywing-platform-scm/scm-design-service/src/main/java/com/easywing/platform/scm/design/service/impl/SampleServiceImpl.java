package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.design.entity.Sample;
import com.easywing.platform.scm.design.mapper.DesignLookupMapper;
import com.easywing.platform.scm.design.mapper.SampleMapper;
import com.easywing.platform.scm.design.service.SampleService;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 样品管理 服务实现
 * <p>
 * 覆盖 CRUD，植入样品编号唯一、关联设计必填与制作状态机（待制作→制作中→待评审→已完成）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SampleServiceImpl extends ServiceImpl<SampleMapper, Sample> implements SampleService {

    private final DesignLookupMapper lookupMapper;

    public SampleServiceImpl(DesignLookupMapper lookupMapper) {
        this.lookupMapper = lookupMapper;
    }

    /** 待制作 */
    public static final int STATUS_TODO = 0;
    /** 制作中 */
    public static final int STATUS_MAKING = 1;
    /** 待评审 */
    public static final int STATUS_REVIEW = 2;
    /** 已完成 */
    public static final int STATUS_DONE = 3;

    /** 关联设计必填 */
    private void validateRequired(Sample e) {
        if (!StringUtils.hasText(e.getSampleNo())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "样品编号(SampleNo)必填");
        }
        if (!StringUtils.hasText(e.getDesignCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联设计(DesignCode)必填");
        }
    }

    /** 样品编号唯一（排除自身） */
    private void validateNo(Sample e) {
        if (!StringUtils.hasText(e.getSampleNo())) {
            return;
        }
        LambdaQueryWrapper<Sample> q = new LambdaQueryWrapper<>();
        q.eq(Sample::getSampleNo, e.getSampleNo());
        if (StringUtils.hasText(e.getId())) {
            q.ne(Sample::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "样品编号已存在: " + e.getSampleNo());
        }
    }

    @Override
    public boolean save(Sample entity) {
        validateRequired(entity);
        validateNo(entity);
        if (entity.getSampleStatus() == null) {
            entity.setSampleStatus(STATUS_TODO);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(Sample entity) {
        Sample old = getById(entity.getId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品不存在: " + entity.getId());
        }
        validateNo(entity);
        Integer oldStatus = old.getSampleStatus();
        if (oldStatus != null && oldStatus == STATUS_DONE) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已完成样品不可编辑");
        }
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        Sample old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品不存在: " + id);
        }
        return super.removeById(id);
    }

    @Override
    public void startProduce(String id) {
        Sample e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品不存在: " + id);
        }
        if (e.getSampleStatus() != null && e.getSampleStatus() != STATUS_TODO) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待制作样品可开始制作");
        }
        e.setSampleStatus(STATUS_MAKING);
        super.updateById(e);
    }

    @Override
    public void submitReview(String id) {
        Sample e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品不存在: " + id);
        }
        if (e.getSampleStatus() == null || e.getSampleStatus() != STATUS_MAKING) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅制作中的样品可提交评审");
        }
        e.setSampleStatus(STATUS_REVIEW);
        super.updateById(e);
    }

    @Override
    public Sample createSample(Sample entity) {
        validateRequired(entity);
        validateNo(entity);
        entity.setId(null);
        // 原 SampleInvIn._Add：新入库样衣状态为 0
        if (entity.getSampleStatus() == null) {
            entity.setSampleStatus(STATUS_TODO);
        }
        super.save(entity);
        return entity;
    }

    @Override
    public PageResult<Map<String, Object>> pageWithDetail(PageQuery query, String designCode, String sampleNo) {
        String designCodeKeyword = StringUtils.hasText(designCode) ? designCode.trim() : null;
        String sampleNoKeyword = StringUtils.hasText(sampleNo) ? sampleNo.trim() : null;
        String designCodePattern = designCodeKeyword == null ? null : "%" + designCodeKeyword + "%";
        String sampleNoPattern = sampleNoKeyword == null ? null : "%" + sampleNoKeyword + "%";
        // 原实现的 total 只按 DS_Sample 自身条件统计（不带 join，避免一对多重复计数）
        long total = count(new LambdaQueryWrapper<Sample>()
                .like(designCodeKeyword != null, Sample::getDesignCode, designCodeKeyword)
                .like(sampleNoKeyword != null, Sample::getSampleNo, sampleNoKeyword));
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> rows =
                lookupMapper.selectSamplePageWithDetail(designCodePattern, sampleNoPattern, pageSize, offset);
        return PageResult.of(rows, total);
    }

    @Override
    public void complete(String id) {
        Sample e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品不存在: " + id);
        }
        if (e.getSampleStatus() == null || e.getSampleStatus() != STATUS_REVIEW) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待评审的样品可完成");
        }
        e.setSampleStatus(STATUS_DONE);
        super.updateById(e);
    }
}
