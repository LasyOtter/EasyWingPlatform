package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.MtrItem;
import com.easywing.platform.scm.base.mapper.MtrItemMapper;
import com.easywing.platform.scm.base.service.MtrItemService;
import org.springframework.stereotype.Service;

/**
 * MtrItem 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MtrItemServiceImpl extends ServiceImpl<MtrItemMapper, MtrItem> implements MtrItemService {
}
