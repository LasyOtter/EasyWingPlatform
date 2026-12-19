package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.ComReqFieldCross;
import com.easywing.platform.scm.base.mapper.ComReqFieldCrossMapper;
import com.easywing.platform.scm.base.service.ComReqFieldCrossService;
import org.springframework.stereotype.Service;

/**
 * ComReqFieldCross 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ComReqFieldCrossServiceImpl extends ServiceImpl<ComReqFieldCrossMapper, ComReqFieldCross>
        implements ComReqFieldCrossService {}
