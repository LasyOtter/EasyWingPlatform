package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.Materiel;
import com.easywing.platform.scm.purchase.mapper.MaterielMapper;
import com.easywing.platform.scm.purchase.service.MaterielService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 采购物料 服务实现
 * <p>
 * 必填：applyStyleType。
 * 数值非负：price/styleQty。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MaterielServiceImpl
        extends ServiceImpl<MaterielMapper, Materiel>
        implements MaterielService {

    @Override
    public boolean save(Materiel entity) {
        if (!StringUtils.hasText(entity.getApplyStyleType()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "applyStyleType必填");
        if (entity.getPrice() != null && entity.getPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "price不可为负");
        if (entity.getStyleQty() != null && entity.getStyleQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "styleQty不可为负");
        return super.save(entity);
    }
}
