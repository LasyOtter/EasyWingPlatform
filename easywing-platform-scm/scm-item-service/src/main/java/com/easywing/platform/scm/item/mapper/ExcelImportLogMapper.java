package com.easywing.platform.scm.item.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.item.entity.ExcelImportLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 导入日志 Mapper（共享表 SYS_ExcelImportLog）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ExcelImportLogMapper extends BaseMapper<ExcelImportLog> {
}
