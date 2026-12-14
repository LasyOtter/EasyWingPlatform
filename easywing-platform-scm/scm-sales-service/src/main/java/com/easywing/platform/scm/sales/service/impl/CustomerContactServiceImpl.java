package com.easywing.platform.scm.sales.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.sales.entity.CustomerContact;
import com.easywing.platform.scm.sales.mapper.CustomerContactMapper;
import com.easywing.platform.scm.sales.service.CustomerContactService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 客户联系人 服务实现（扩展需求 2）
 * <p>
 * CustomerId/ContactName必填；邮箱含@格式校验；
 * 同一客户默认联系人唯一（新默认联系人自动取消其他默认）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class CustomerContactServiceImpl extends ServiceImpl<CustomerContactMapper, CustomerContact>
        implements CustomerContactService {

    @Override
    public boolean save(CustomerContact entity) {
        validate(entity);
        boolean ok = super.save(entity);
        clearOtherDefault(entity);
        return ok;
    }

    @Override
    public boolean updateById(CustomerContact entity) {
        validate(entity);
        boolean ok = super.updateById(entity);
        clearOtherDefault(entity);
        return ok;
    }

    private void validate(CustomerContact e) {
        if (!StringUtils.hasText(e.getCustomerId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "客户(CustomerId)必填");
        }
        if (!StringUtils.hasText(e.getContactName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "联系人姓名(ContactName)必填");
        }
        if (StringUtils.hasText(e.getEmail()) && !e.getEmail().contains("@")) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "邮箱格式不正确: " + e.getEmail());
        }
    }

    /** 默认联系人唯一：当前为默认时，取消该客户其他联系人的默认标记 */
    private void clearOtherDefault(CustomerContact e) {
        if (!Boolean.TRUE.equals(e.getIsDefault()) || !StringUtils.hasText(e.getCustomerId())) {
            return;
        }
        lambdaUpdate()
                .eq(CustomerContact::getCustomerId, e.getCustomerId())
                .eq(CustomerContact::getIsDefault, Boolean.TRUE)
                .ne(CustomerContact::getId, e.getId())
                .set(CustomerContact::getIsDefault, Boolean.FALSE)
                .update();
    }
}
