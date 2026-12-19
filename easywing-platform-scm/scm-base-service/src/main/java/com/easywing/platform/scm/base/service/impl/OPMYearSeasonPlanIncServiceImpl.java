package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.base.entity.OPMYearSeasonPlan;
import com.easywing.platform.scm.base.entity.OPMYearSeasonPlanInc;
import com.easywing.platform.scm.base.mapper.OPMYearSeasonPlanIncMapper;
import com.easywing.platform.scm.base.mapper.OPMYearSeasonPlanMapper;
import com.easywing.platform.scm.base.service.OPMYearSeasonPlanIncService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 商品采购计划增量申请（按季节） 服务实现
 * <p>
 * 移植自原 {@code PLN/ItemPoLimitYearSeasonPlanIncController._Add}：
 * <ol>
 *   <li>**年月必填，且归一到当月 1 日**（原 {@code PlanMth.ToFirstDayOfMonth()}）</li>
 *   <li>**年月不得早于上个月**（原「年月不能小于上个月」）</li>
 *   <li>**必须存在对应的品牌月度计划**（原按 BrandName + PlanMth 查
 *       {@code BI_OPM_YearSeasonPlan}，缺失报「找不到计划数据」）</li>
 * </ol>
 * 增量申请是对已有计划的「加量」，因此主计划不存在时不允许凭空申请。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OPMYearSeasonPlanIncServiceImpl extends ServiceImpl<OPMYearSeasonPlanIncMapper, OPMYearSeasonPlanInc>
        implements OPMYearSeasonPlanIncService {

    private final OPMYearSeasonPlanMapper planMapper;

    public OPMYearSeasonPlanIncServiceImpl(OPMYearSeasonPlanMapper planMapper) {
        this.planMapper = planMapper;
    }

    /**
     * 主计划存在性校验（原 `findPlan` 查询）。
     * <p>原按 BrandName + PlanMth 精确匹配，这里保持一致。
     */
    private void validatePlanExists(OPMYearSeasonPlanInc e) {
        if (planMapper.selectCount(new LambdaQueryWrapper<OPMYearSeasonPlan>()
                        .eq(OPMYearSeasonPlan::getBrandName, e.getBrandName())
                        .eq(OPMYearSeasonPlan::getPlanMth, e.getPlanMth()))
                == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到计划数据");
        }
    }

    @Override
    public boolean save(OPMYearSeasonPlanInc entity) {
        // 1. 年月必填
        if (entity.getPlanMth() == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "年月不能为空");
        }
        // 2. 归一到当月 1 日
        entity.setPlanMth(entity.getPlanMth().toLocalDate().withDayOfMonth(1).atStartOfDay());

        // 3. 不得早于上个月
        LocalDateTime lastMonthStart =
                LocalDate.now().minusMonths(1).withDayOfMonth(1).atStartOfDay();
        if (entity.getPlanMth().isBefore(lastMonthStart)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "年月不能小于上个月");
        }

        if (!StringUtils.hasText(entity.getBrandName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "品牌(BrandName)必填");
        }
        // 4. 主计划必须存在
        validatePlanExists(entity);

        if (!StringUtils.hasText(entity.getRemark())) {
            entity.setRemark(null);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(OPMYearSeasonPlanInc entity) {
        if (entity.getPlanMth() != null) {
            entity.setPlanMth(
                    entity.getPlanMth().toLocalDate().withDayOfMonth(1).atStartOfDay());
            LocalDateTime lastMonthStart =
                    LocalDate.now().minusMonths(1).withDayOfMonth(1).atStartOfDay();
            if (entity.getPlanMth().isBefore(lastMonthStart)) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "年月不能小于上个月");
            }
        }
        OPMYearSeasonPlanInc old = getById(entity.getId());
        if (old != null) {
            String brand = StringUtils.hasText(entity.getBrandName()) ? entity.getBrandName() : old.getBrandName();
            LocalDateTime mth = entity.getPlanMth() != null ? entity.getPlanMth() : old.getPlanMth();
            if (planMapper.selectCount(new LambdaQueryWrapper<OPMYearSeasonPlan>()
                            .eq(OPMYearSeasonPlan::getBrandName, brand)
                            .eq(OPMYearSeasonPlan::getPlanMth, mth))
                    == 0) {
                throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到计划数据");
            }
        }
        return super.updateById(entity);
    }
}
