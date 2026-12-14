package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.item.entity.OutsideItem;
import com.easywing.platform.scm.item.mapper.OutsideItemMapper;
import com.easywing.platform.scm.item.service.OutsideItemService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * 外部款号 服务实现（原 {@code DS/OutsideItem}）
 * <p>
 * 原系统该页的「设计款号/颜色唯一」校验在源码中已整体注释（见 OutsideItemController
 * 第 64-147 行全部注释掉），因此这里**不擅自加唯一约束**，只做必要的完整性校验：
 * 有 DsId 时校验设计存在，避免脏引用。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OutsideItemServiceImpl
        extends ServiceImpl<OutsideItemMapper, OutsideItem>
        implements OutsideItemService {

    private final JdbcTemplate jdbc;

    public OutsideItemServiceImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean save(OutsideItem entity) {
        validate(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(OutsideItem entity) {
        validate(entity);
        return super.updateById(entity);
    }

    private void validate(OutsideItem e) {
        if (StringUtils.hasText(e.getDsId())) {
            Integer n = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM DS_Design WHERE Id = ?", Integer.class, e.getDsId());
            if (n == null || n == 0) {
                throw new BizException(ErrorCode.RESOURCE_NOT_FOUND,
                        String.format("找不到设计款号【%s】！", e.getDesignCode()));
            }
        }
    }

    /** 列表回填设计/品牌/分类名称（原 _Data 口径） */
    public List<Map<String, Object>> listWithDetail() {
        return jdbc.queryForList("""
                SELECT o.Id AS id, o.DesignCode AS designCode, o.DsId AS dsId, o.BrandName AS brandName,
                       o.ColorId AS colorId, COALESCE(c.Name, o.ColorName) AS colorName,
                       o.ItemSkc AS itemSkc, o.DesignYear AS designYear, o.DesignSeason AS designSeason,
                       o.StyleType1 AS styleType1, o.StyleType2 AS styleType2, o.StyleType3 AS styleType3,
                       o.StyleType1Name AS styleType1Name, o.StyleType2Name AS styleType2Name,
                       o.StyleType3Name AS styleType3Name,
                       o.ProcessCategory AS processCategory, o.DevCategory AS devCategory,
                       o.VdId AS vdId, o.VdShortName AS vdShortName,
                       o.StandardPrice AS standardPrice, o.TagPrice AS tagPrice,
                       o.Platform AS platform, o.DsRemark AS dsRemark, o.Remark AS remark,
                       o.CreateBy AS createBy, o.CreateDate AS createDate
                  FROM DS_OutsideItem o
                  LEFT JOIN BASE_Color c ON c.Id = o.ColorId
                 ORDER BY o.CreateDate DESC
                """);
    }
}
