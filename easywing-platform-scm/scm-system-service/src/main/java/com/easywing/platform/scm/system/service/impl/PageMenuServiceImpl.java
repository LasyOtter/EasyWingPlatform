package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.PageMenu;
import com.easywing.platform.scm.system.mapper.PageMenuMapper;
import com.easywing.platform.scm.system.service.PageMenuService;
import org.springframework.stereotype.Service;

/**
 * PageMenu 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PageMenuServiceImpl extends ServiceImpl<PageMenuMapper, PageMenu> implements PageMenuService {
}
