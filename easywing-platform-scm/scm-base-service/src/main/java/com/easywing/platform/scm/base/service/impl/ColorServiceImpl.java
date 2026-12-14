package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.base.entity.Color;
import com.easywing.platform.scm.base.mapper.ColorMapper;
import com.easywing.platform.scm.base.service.ColorService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 颜色字典 服务实现
 * <p>
 * 除常规 CRUD 外，承载「颜色分类」（原 {@code PO/ColorCategory}）：
 * 采购侧只在颜色上维护 {@code PoColorCategory} 与 {@code PoRemark} 两个字段，
 * 并**分别记录首次创建与后续修改的操作人/时间**——这是原系统的真实行为，
 * 首次填写写 {@code PoCreateBy/PoCreateDate}，之后只写 {@code PoModifyBy/PoModifyDate}。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ColorServiceImpl extends ServiceImpl<ColorMapper, Color> implements ColorService {

    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public ColorServiceImpl(org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void updatePoCategory(String id, String poColorCategory, String poRemark) {
        if (!StringUtils.hasText(id)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "颜色ID必填");
        }
        Color e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据");
        }
        e.setPoColorCategory(poColorCategory);
        e.setPoRemark(poRemark);

        // 原逻辑：首次填写记录创建信息，已有则记录修改信息
        boolean firstTime = !StringUtils.hasText(e.getPoCreateBy()) && e.getPoCreateDate() == null;
        LocalDateTime now = LocalDateTime.now();
        if (firstTime) {
            // 首次：PoCreateBy 取当前操作人（未接入鉴权时留空），时间必记
            e.setPoCreateDate(now);
        } else {
            e.setPoModifyDate(now);
        }
        updateById(e);
    }
}
