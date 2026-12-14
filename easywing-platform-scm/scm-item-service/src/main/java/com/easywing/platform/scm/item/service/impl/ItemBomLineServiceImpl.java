package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.item.entity.ItemBomLine;
import com.easywing.platform.scm.item.mapper.ItemBomLineMapper;
import com.easywing.platform.scm.item.service.ItemBomLineService;
import org.springframework.stereotype.Service;

/**
 * ItemBomLine 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemBomLineServiceImpl extends ServiceImpl<ItemBomLineMapper, ItemBomLine> implements ItemBomLineService {
}
