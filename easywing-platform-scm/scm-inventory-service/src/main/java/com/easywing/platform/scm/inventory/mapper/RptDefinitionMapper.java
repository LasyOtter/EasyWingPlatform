package com.easywing.platform.scm.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.inventory.entity.RptDefinition;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报表定义 Mapper
 * <p>
 * 仅保留实体 CRUD。动态报表 SQL（{@code Rpt_Definition.SqlText}，受控配置，不来自前端）
 * 无法用 Wrapper 表达，由 {@code ReportEngineServiceImpl} 通过 MyBatis-Plus {@code SqlRunner}
 * 以「?」占位 + 参数绑定方式执行，不再通过本 Mapper 的注解/Provider 方法。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface RptDefinitionMapper extends BaseMapper<RptDefinition> {}
