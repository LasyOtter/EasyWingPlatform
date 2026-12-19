package com.easywing.platform.scm.base.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easywing.platform.scm.base.entity.Week;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * scm-base-service 端到端测试的 SQL 辅助 Mapper。
 * <p>
 * 仅承载原测试中直写的造数与断言 SQL；业务代码请使用各实体 Mapper。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface BaseTestDataMapper {

    @Delete("DELETE FROM BASE_ComReqFieldCross WHERE SourceId LIKE CONCAT(#{prefix}, '%')")
    int deleteCrossByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM BASE_ComReqField WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteFieldByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM BASE_StyleType WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteStyleTypeByPrefix(@Param("prefix") String prefix);

    @Insert("INSERT INTO BASE_StyleType (Id, Name) VALUES (#{id}, #{name})")
    int insertStyleType(@Param("id") String id, @Param("name") String name);

    @Insert(
            """
            INSERT INTO BASE_ComReqField (Id, FieldName, FieldDesc, RankNo)
            VALUES (#{id}, #{fieldName}, #{fieldDesc}, #{rankNo})
            """)
    int insertComReqField(
            @Param("id") String id,
            @Param("fieldName") String fieldName,
            @Param("fieldDesc") String fieldDesc,
            @Param("rankNo") int rankNo);

    /** 交叉表勾选的字段ID（原 SQL，改为 Wrapper） */
    default List<String> selectCrossFieldIds(String styleTypeId) {
        return com.baomidou.mybatisplus.extension.toolkit.Db.lambdaQuery(
                        com.easywing.platform.scm.base.entity.ComReqFieldCross.class)
                .select(com.easywing.platform.scm.base.entity.ComReqFieldCross::getReqFieldId)
                .eq(com.easywing.platform.scm.base.entity.ComReqFieldCross::getSourceId, styleTypeId)
                .list()
                .stream()
                .map(com.easywing.platform.scm.base.entity.ComReqFieldCross::getReqFieldId)
                .toList();
    }

    @Delete("DELETE FROM BI_OPM_YearSeasonPlan_Inc WHERE BrandName LIKE CONCAT(#{prefix}, '%')")
    int deletePlanIncByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM BI_OPM_YearSeasonPlan WHERE BrandName LIKE CONCAT(#{prefix}, '%')")
    int deletePlanByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM BASE_Color WHERE Code LIKE CONCAT(#{prefix}, '%')")
    int deleteColorByPrefix(@Param("prefix") String prefix);

    @Insert("INSERT INTO BI_OPM_YearSeasonPlan (BrandName, PlanMth, Season) VALUES (#{brand}, #{mth}, '春夏')")
    int insertMainPlan(@Param("brand") String brand, @Param("mth") LocalDateTime mth);

    @Insert(
            """
            INSERT INTO BASE_Color (Id, Name, Code, IsEnabled)
            VALUES (#{id}, #{name}, #{code}, #{enabled})
            """)
    int insertColor(
            @Param("id") String id,
            @Param("name") String name,
            @Param("code") String code,
            @Param("enabled") boolean enabled);

    @Insert(
            """
            INSERT INTO BASE_Color (Id, Name, Code, IsEnabled, PoColorCategory)
            VALUES (#{id}, #{name}, #{code}, 1, #{category})
            """)
    int insertColorWithCategory(
            @Param("id") String id,
            @Param("name") String name,
            @Param("code") String code,
            @Param("category") String category);

    /** 颜色分类三字段（原 SQL，改为 Wrapper + selectMaps，保留原列别名大小写） */
    default Map<String, Object> selectColorCategory(String id) {
        QueryWrapper<com.easywing.platform.scm.base.entity.Color> qw = new QueryWrapper<>();
        qw.select("PoColorCategory AS PoColorCategory", "PoRemark AS PoRemark", "PoCreateDate AS PoCreateDate");
        qw.eq("Id", id);
        return com.baomidou.mybatisplus.extension.toolkit.Db.getMap(qw);
    }

    @Delete("DELETE FROM BASE_Week")
    int deleteAllWeeks();

    /** 周表全部行（原 SQL，改为 Wrapper） */
    default List<Week> selectWeeks() {
        return com.baomidou.mybatisplus.extension.toolkit.Db.lambdaQuery(Week.class)
                .select(Week::getBeginDate, Week::getEndDate, Week::getWeekIndex, Week::getWeekMonth, Week::getWeekYear)
                .orderByAsc(Week::getBeginDate)
                .list();
    }

    /** 周表范围 MIN(BeginDate)/MAX(EndDate)（原 SQL，改为 Wrapper + 内存聚合） */
    default Map<String, Object> selectWeekRange() {
        List<Week> list = com.baomidou.mybatisplus.extension.toolkit.Db.lambdaQuery(Week.class)
                .select(Week::getBeginDate, Week::getEndDate)
                .list();
        LocalDateTime minBegin = null;
        LocalDateTime maxEnd = null;
        for (Week w : list) {
            if (w.getBeginDate() != null
                    && (minBegin == null || w.getBeginDate().isBefore(minBegin))) {
                minBegin = w.getBeginDate();
            }
            if (w.getEndDate() != null && (maxEnd == null || w.getEndDate().isAfter(maxEnd))) {
                maxEnd = w.getEndDate();
            }
        }
        Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("b", minBegin);
        out.put("e", maxEnd);
        return out;
    }
}
