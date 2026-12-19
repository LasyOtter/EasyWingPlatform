package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.item.entity.OutItemTechAttr;
import com.easywing.platform.scm.item.mapper.OutItemTechAttrMapper;
import com.easywing.platform.scm.item.service.OutItemTechAttrService;
import org.springframework.stereotype.Service;

/**
 * OutItemTechAttr 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OutItemTechAttrServiceImpl extends ServiceImpl<OutItemTechAttrMapper, OutItemTechAttr>
        implements OutItemTechAttrService {}
