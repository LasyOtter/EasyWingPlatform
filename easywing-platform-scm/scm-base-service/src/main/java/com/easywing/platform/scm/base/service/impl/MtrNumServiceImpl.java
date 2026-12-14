package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.MtrNum;
import com.easywing.platform.scm.base.mapper.MtrNumMapper;
import com.easywing.platform.scm.base.service.MtrNumService;
import org.springframework.stereotype.Service;

/**
 * MtrNum 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MtrNumServiceImpl extends ServiceImpl<MtrNumMapper, MtrNum> implements MtrNumService {
}
