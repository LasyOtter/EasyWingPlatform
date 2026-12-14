package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.constant.ScmStatus;
import com.easywing.platform.scm.purchase.entity.MtrVdReview;
import com.easywing.platform.scm.purchase.entity.Vendor;
import com.easywing.platform.scm.purchase.mapper.MtrVdReviewMapper;
import com.easywing.platform.scm.purchase.service.MtrVdReviewService;
import com.easywing.platform.scm.purchase.service.VendorService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 供应商评级 服务实现
 * <p>
 * 覆盖 save，植入供应商必填、评级有效期校验（结束晚于开始、同供应商不重叠）与评审通过回写供应商等级。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MtrVdReviewServiceImpl extends ServiceImpl<MtrVdReviewMapper, MtrVdReview> implements MtrVdReviewService {

    private final VendorService vendorService;

    public MtrVdReviewServiceImpl(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    @Override
    public boolean save(MtrVdReview entity) {
        if (!StringUtils.hasText(entity.getVdId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "供应商(VdId)必填");
        }
        validateValidity(entity);
        if (!StringUtils.hasText(entity.getCurRevStatus())) {
            entity.setCurRevStatus(ScmStatus.PENDING);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(MtrVdReview entity) {
        validateValidity(entity);
        return super.updateById(entity);
    }

    /** 有效期校验：结束晚于开始，且与同供应商既有评级不重叠 */
    private void validateValidity(MtrVdReview e) {
        LocalDateTime start = pickStart(e);
        LocalDateTime end = pickEnd(e);
        if (start == null || end == null) {
            return;
        }
        if (!end.isAfter(start)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "评级有效期结束必须晚于开始");
        }
        LambdaQueryWrapper<MtrVdReview> q = new LambdaQueryWrapper<>();
        q.eq(MtrVdReview::getVdId, e.getVdId());
        if (StringUtils.hasText(e.getId())) {
            q.ne(MtrVdReview::getId, e.getId());
        }
        for (MtrVdReview r : list(q)) {
            LocalDateTime rs = pickStart(r);
            LocalDateTime re = pickEnd(r);
            if (rs == null || re == null) {
                continue;
            }
            if (start.isBefore(re) && end.isAfter(rs)) {
                throw new BizException(ErrorCode.RESOURCE_CONFLICT, "评级有效期与既有周期重叠");
            }
        }
    }

    private LocalDateTime pickStart(MtrVdReview e) {
        return e.getNewValidityStart() != null ? e.getNewValidityStart() : e.getCurValidityStart();
    }

    private LocalDateTime pickEnd(MtrVdReview e) {
        return e.getNewValidityEnd() != null ? e.getNewValidityEnd() : e.getCurValidityEnd();
    }

    @Override
    public void approve(String id, String grade) {
        MtrVdReview e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "评级记录不存在: " + id);
        }
        if (ScmStatus.APPROVED.equals(e.getCurRevStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "评级已通过");
        }
        e.setCurRevStatus(ScmStatus.APPROVED);
        super.updateById(e);
        // 回写供应商等级
        Vendor vendor = vendorService.getById(e.getVdId());
        if (vendor != null && StringUtils.hasText(grade)) {
            vendor.setVdGrade(grade);
            vendor.setMtrVdLevel(grade);
            vendorService.updateById(vendor);
        }
    }
}
