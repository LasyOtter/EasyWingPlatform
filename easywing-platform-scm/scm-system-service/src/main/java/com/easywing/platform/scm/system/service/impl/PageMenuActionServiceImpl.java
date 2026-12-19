package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.PageMenuAction;
import com.easywing.platform.scm.system.mapper.PageMenuActionMapper;
import com.easywing.platform.scm.system.service.PageMenuActionService;
import org.springframework.stereotype.Service;

/**
 * PageMenuAction 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PageMenuActionServiceImpl extends ServiceImpl<PageMenuActionMapper, PageMenuAction>
        implements PageMenuActionService {}
