package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.MenuFavorite;
import com.easywing.platform.scm.system.mapper.MenuFavoriteMapper;
import com.easywing.platform.scm.system.service.MenuFavoriteService;
import org.springframework.stereotype.Service;

/**
 * MenuFavorite 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MenuFavoriteServiceImpl extends ServiceImpl<MenuFavoriteMapper, MenuFavorite>
        implements MenuFavoriteService {}
