package com.easywing.platform.scm.base.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.base.entity.Color;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;

/**
 * 颜色字典 Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ColorMapper extends BaseMapper<Color> {

    /**
     * 颜色分类列表（原 PO/ColorCategory/Index_Data）：仅启用颜色，按 RankNo 排序。
     * <p>使用 {@link QueryWrapper} + {@code selectMaps} 表达原 SQL 投影与计算列。
     */
    default List<Map<String, Object>> selectPoCategories(String keyword) {
        QueryWrapper<Color> qw = new QueryWrapper<>();
        qw.select(
                "Id AS id",
                "CONCAT(IFNULL(Code,''), IFNULL(Name,'')) AS nameCode",
                "Name AS name",
                "Code AS code",
                "IsEnabled AS isEnabled",
                "PoColorCategory AS poColorCategory",
                "PoRemark AS poRemark",
                "PoCreateBy AS poCreateBy",
                "PoCreateDate AS poCreateDate",
                "PoModifyBy AS poModifyBy",
                "PoModifyDate AS poModifyDate");
        qw.eq("IsEnabled", 1);
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like("Name", keyword).or().like("Code", keyword));
        }
        qw.orderByAsc("RankNo");
        return selectMaps(qw);
    }
}
