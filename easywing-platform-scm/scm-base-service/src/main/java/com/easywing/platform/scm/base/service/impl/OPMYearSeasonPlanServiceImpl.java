package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.OPMYearSeasonPlan;
import com.easywing.platform.scm.base.mapper.OPMYearSeasonPlanMapper;
import com.easywing.platform.scm.base.service.OPMYearSeasonPlanService;
import org.springframework.stereotype.Service;

/**
 * OPMYearSeasonPlan 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OPMYearSeasonPlanServiceImpl extends ServiceImpl<OPMYearSeasonPlanMapper, OPMYearSeasonPlan>
        implements OPMYearSeasonPlanService {}
