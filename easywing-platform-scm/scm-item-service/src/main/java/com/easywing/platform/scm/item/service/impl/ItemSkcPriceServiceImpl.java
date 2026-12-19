package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.item.entity.ItemSkcPrice;
import com.easywing.platform.scm.item.mapper.ItemSkcPriceMapper;
import com.easywing.platform.scm.item.service.ItemSkcPriceService;
import org.springframework.stereotype.Service;

/**
 * 商品价格历史 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemSkcPriceServiceImpl extends ServiceImpl<ItemSkcPriceMapper, ItemSkcPrice>
        implements ItemSkcPriceService {}
