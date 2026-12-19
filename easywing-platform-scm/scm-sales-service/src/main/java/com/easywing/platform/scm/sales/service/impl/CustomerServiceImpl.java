package com.easywing.platform.scm.sales.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.sales.entity.Customer;
import com.easywing.platform.scm.sales.entity.SoHeader;
import com.easywing.platform.scm.sales.mapper.CustomerMapper;
import com.easywing.platform.scm.sales.mapper.SoHeaderMapper;
import com.easywing.platform.scm.sales.service.CustomerService;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 客户管理 服务实现（扩展需求 2）
 * <p>
 * 客户名称必填查重，编码自动生成（C+日期+随机流水）唯一；
 * 信用额度非负；存在关联订单的客户不可删除；停用后不可新建订单（订单侧校验）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {

    private static final DateTimeFormatter CODE_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final SoHeaderMapper soHeaderMapper;

    public CustomerServiceImpl(SoHeaderMapper soHeaderMapper) {
        this.soHeaderMapper = soHeaderMapper;
    }

    @Override
    public boolean save(Customer entity) {
        validateName(entity.getCustomerName(), null);
        if (!StringUtils.hasText(entity.getCustomerCode())) {
            entity.setCustomerCode(nextCustomerCode());
        } else if (lambdaQuery()
                .eq(Customer::getCustomerCode, entity.getCustomerCode())
                .exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "客户编码已存在: " + entity.getCustomerCode());
        }
        if (entity.getCreditLimit() != null && entity.getCreditLimit() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "信用额度不可为负");
        }
        if (entity.getIsEnabled() == null) {
            entity.setIsEnabled(Boolean.TRUE);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(Customer entity) {
        validateName(entity.getCustomerName(), entity.getId());
        if (entity.getCreditLimit() != null && entity.getCreditLimit() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "信用额度不可为负");
        }
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        Customer customer = getById(id);
        if (customer == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "客户不存在: " + id);
        }
        Long orderCount = soHeaderMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SoHeader>()
                        .eq(SoHeader::getCustomerId, customer.getId()));
        if (orderCount != null && orderCount > 0) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "客户存在关联订单，不可删除");
        }
        return super.removeById(id);
    }

    @Override
    public void setStatus(String id, boolean enabled) {
        Customer customer = getById(id);
        if (customer == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "客户不存在: " + id);
        }
        lambdaUpdate()
                .eq(Customer::getId, id)
                .set(Customer::getIsEnabled, enabled)
                .update();
    }

    /** 客户名称查重（排除自身） */
    private void validateName(String name, String selfId) {
        if (!StringUtils.hasText(name)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "客户名称(CustomerName)必填");
        }
        var q = lambdaQuery().eq(Customer::getCustomerName, name);
        if (StringUtils.hasText(selfId)) {
            q.ne(Customer::getId, selfId);
        }
        if (q.exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "客户名称已存在: " + name);
        }
    }

    /** 客户编码规则：C + yyyyMMddHHmmssSSS + 2位随机数 */
    private String nextCustomerCode() {
        return "C" + LocalDateTime.now().format(CODE_FMT)
                + String.format("%02d", ThreadLocalRandom.current().nextInt(100));
    }
}
