package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.system.entity.Config;
import com.easywing.platform.scm.system.mapper.ConfigMapper;
import com.easywing.platform.scm.system.service.ConfigService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 系统配置 服务实现（Task 97）
 * <p>
 * 配置键唯一、按 paraType 校验值类型（1=数值 2=布尔 3=字符串 4=枚举）、启用/停用。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ConfigServiceImpl extends ServiceImpl<ConfigMapper, Config> implements ConfigService {

    @Override
    public boolean save(Config e) {
        validate(e);
        if (e.getIsEnable() == null) {
            e.setIsEnable(true);
        }
        return super.save(e);
    }

    @Override
    public boolean updateById(Config e) {
        validate(e);
        return super.updateById(e);
    }

    @Override
    public void setEnabled(Integer id, boolean enabled) {
        Config exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "配置项不存在: " + id);
        }
        lambdaUpdate().eq(Config::getId, id).set(Config::getIsEnable, enabled).update();
    }

    private void validate(Config e) {
        if (!StringUtils.hasText(e.getParaCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "配置键必填");
        }
        if (lambdaQuery()
                .eq(Config::getParaCode, e.getParaCode())
                .ne(e.getId() != null, Config::getId, e.getId())
                .exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "配置键已存在: " + e.getParaCode());
        }
        if (!StringUtils.hasText(e.getParaValue())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "配置值必填");
        }
        Integer type = e.getParaType() == null ? 3 : e.getParaType();
        switch (type) {
            case 1 -> {
                try {
                    Double.parseDouble(e.getParaValue());
                } catch (NumberFormatException ex) {
                    throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "配置值必须是数值: " + e.getParaValue());
                }
            }
            case 2 -> {
                if (!"true".equalsIgnoreCase(e.getParaValue()) && !"false".equalsIgnoreCase(e.getParaValue())) {
                    throw new BizException(
                            ErrorCode.BUSINESS_RULE_VIOLATION, "配置值必须是布尔(true/false): " + e.getParaValue());
                }
            }
            case 3, 4 -> {
                if (!StringUtils.hasText(e.getParaValue())) {
                    throw new BizException(ErrorCode.MISSING_PARAMETER, "配置值必填");
                }
            }
            default -> throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "未知配置类型 paraType: " + type);
        }
    }
}
