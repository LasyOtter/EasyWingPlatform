package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.ExcelImportLog;
import com.easywing.platform.scm.system.mapper.ExcelImportLogMapper;
import com.easywing.platform.scm.system.service.ExcelImportLogService;
import org.springframework.stereotype.Service;

/**
 * ExcelImportLog 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ExcelImportLogServiceImpl extends ServiceImpl<ExcelImportLogMapper, ExcelImportLog>
        implements ExcelImportLogService {}
