package com.easywing.platform.scm.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.production.entity.StorageOrderHeader;
import org.apache.ibatis.annotations.Mapper;

/**
 * 入库单 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface StorageOrderHeaderMapper extends BaseMapper<StorageOrderHeader> {
}
