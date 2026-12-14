package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.ComContent;
import com.easywing.platform.scm.system.mapper.ComContentMapper;
import com.easywing.platform.scm.system.service.ComContentService;
import org.springframework.stereotype.Service;

/**
 * ComContent 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ComContentServiceImpl extends ServiceImpl<ComContentMapper, ComContent> implements ComContentService {
}
