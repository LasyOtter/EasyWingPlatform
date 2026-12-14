package com.easywing.platform.scm.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.inventory.entity.MtrInfoView;
import org.apache.ibatis.annotations.Mapper;

/**
 * MtrInfoView Mapper（无主键/只读视图，仅查询）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface MtrInfoViewMapper extends BaseMapper<MtrInfoView> {
}
