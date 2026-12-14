package com.easywing.platform.scm.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.purchase.entity.Vendor;
import org.apache.ibatis.annotations.Mapper;

/**
 * 供应商管理 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface VendorMapper extends BaseMapper<Vendor> {
}
