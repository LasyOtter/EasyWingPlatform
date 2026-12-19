package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.item.entity.ItemBomHeader;
import com.easywing.platform.scm.item.mapper.ItemBomHeaderMapper;
import com.easywing.platform.scm.item.service.ItemBomHeaderService;
import org.springframework.stereotype.Service;

/**
 * ItemBomHeader 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemBomHeaderServiceImpl extends ServiceImpl<ItemBomHeaderMapper, ItemBomHeader>
        implements ItemBomHeaderService {}
