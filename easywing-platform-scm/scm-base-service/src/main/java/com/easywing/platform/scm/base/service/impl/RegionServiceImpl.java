package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.Region;
import com.easywing.platform.scm.base.mapper.RegionMapper;
import com.easywing.platform.scm.base.service.RegionService;
import org.springframework.stereotype.Service;

/**
 * 地区字典 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class RegionServiceImpl extends ServiceImpl<RegionMapper, Region> implements RegionService {
}
