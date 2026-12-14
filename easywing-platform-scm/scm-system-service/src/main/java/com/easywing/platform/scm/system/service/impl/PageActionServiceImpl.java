package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.PageAction;
import com.easywing.platform.scm.system.mapper.PageActionMapper;
import com.easywing.platform.scm.system.service.PageActionService;
import org.springframework.stereotype.Service;

/**
 * PageAction 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PageActionServiceImpl extends ServiceImpl<PageActionMapper, PageAction> implements PageActionService {
}
