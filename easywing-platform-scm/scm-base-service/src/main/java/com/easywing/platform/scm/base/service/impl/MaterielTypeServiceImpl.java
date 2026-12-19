package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.MaterielType;
import com.easywing.platform.scm.base.mapper.MaterielTypeMapper;
import com.easywing.platform.scm.base.service.MaterielTypeService;
import org.springframework.stereotype.Service;

/**
 * 物料分类 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MaterielTypeServiceImpl extends ServiceImpl<MaterielTypeMapper, MaterielType>
        implements MaterielTypeService {}
