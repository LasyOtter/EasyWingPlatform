package com.easywing.platform.scm.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.production.entity.StorageReturnHeader;
import org.apache.ibatis.annotations.Mapper;

/**
 * 退货入库 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface StorageReturnHeaderMapper extends BaseMapper<StorageReturnHeader> {
}
