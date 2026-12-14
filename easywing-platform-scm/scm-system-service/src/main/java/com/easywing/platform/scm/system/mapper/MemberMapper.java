package com.easywing.platform.scm.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.system.entity.Member;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户管理 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface MemberMapper extends BaseMapper<Member> {
}
