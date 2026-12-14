package com.easywing.platform.scm.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.inventory.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存管理 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {
}
