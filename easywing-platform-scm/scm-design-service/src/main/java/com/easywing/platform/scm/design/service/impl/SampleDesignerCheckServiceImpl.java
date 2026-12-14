package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.SampleDesignerCheck;
import com.easywing.platform.scm.design.mapper.SampleDesignerCheckMapper;
import com.easywing.platform.scm.design.service.SampleDesignerCheckService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 设计师评审 服务实现
 * <p>
 * 覆盖 save，植入样品订单必填与评审结论必填校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SampleDesignerCheckServiceImpl extends ServiceImpl<SampleDesignerCheckMapper, SampleDesignerCheck>
        implements SampleDesignerCheckService {

    @Override
    public boolean save(SampleDesignerCheck entity) {
        if (!StringUtils.hasText(entity.getSampleOrderId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "样品订单(SampleOrderId)必填");
        }
        if (!StringUtils.hasText(entity.getComleteStatus())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "评审结论(ComleteStatus)必填");
        }
        return super.save(entity);
    }
}
