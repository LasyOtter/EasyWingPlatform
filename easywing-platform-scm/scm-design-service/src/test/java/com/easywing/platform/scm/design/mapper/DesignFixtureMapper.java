package com.easywing.platform.scm.design.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easywing.platform.scm.design.entity.DesignMfgSizeLine;
import com.easywing.platform.scm.design.entity.DesignVersion;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 设计服务 E2E 测试夹具 Mapper
 * <p>
 * 原测试直接用 SQL 造数与清理，造数/清理保留注解写入；计数与读取走 MyBatis-Plus Wrapper，
 * 保留每条语句的表、条件、参数与顺序不变。仅测试使用，不进入生产代码。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface DesignFixtureMapper {

    // ==================== 通用设计/颜色/SKC 夹具 ====================

    @Delete("DELETE FROM DS_Design WHERE Id LIKE #{pattern}")
    int deleteDesignByIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_Design WHERE DesignCode LIKE #{pattern}")
    int deleteDesignByCodeLike(@Param("pattern") String pattern);

    @Insert("INSERT INTO DS_Design (Id, DesignCode) VALUES (#{id}, #{code})")
    int insertDesign(@Param("id") String id, @Param("code") String code);

    @Insert(
            """
            INSERT INTO DS_Design (Id, DesignCode, OrgId, OrganizationId)
            VALUES (#{id}, #{code}, #{orgId}, #{organizationId})
            """)
    int insertDesignWithOrg(
            @Param("id") String id,
            @Param("code") String code,
            @Param("orgId") int orgId,
            @Param("organizationId") int organizationId);

    @Insert(
            """
            INSERT INTO DS_Design (Id, DesignCode, Designer, StyleType1, CreateDate)
            VALUES (#{id}, #{code}, #{designer}, #{styleType1}, NOW())
            """)
    int insertDesignFull(
            @Param("id") String id,
            @Param("code") String code,
            @Param("designer") String designer,
            @Param("styleType1") String styleType1);

    @Delete("DELETE FROM BASE_Color WHERE Id LIKE #{pattern}")
    int deleteColorByIdLike(@Param("pattern") String pattern);

    @Insert("INSERT INTO BASE_Color (Id, Name, Code, IsEnabled) VALUES (#{id}, #{name}, #{code}, #{enabled})")
    int insertColor(
            @Param("id") String id,
            @Param("name") String name,
            @Param("code") String code,
            @Param("enabled") int enabled);

    @Delete("DELETE FROM DS_ItemSkc WHERE DsId LIKE #{pattern}")
    int deleteItemSkcByDsIdLike(@Param("pattern") String pattern);

    @Insert(
            """
            INSERT INTO DS_ItemSkc (Id, ItemSkc, DsId, ColorId, IsEnabled)
            VALUES (#{id}, #{itemSkc}, #{dsId}, #{colorId}, 1)
            """)
    int insertItemSkc(
            @Param("id") String id,
            @Param("itemSkc") String itemSkc,
            @Param("dsId") String dsId,
            @Param("colorId") String colorId);

    // ==================== 设计档案规则 ====================

    @Delete(
            """
            DELETE FROM DS_DesignVersion WHERE DsId IN
              (SELECT Id FROM DS_Design WHERE DesignCode LIKE #{pattern})
            """)
    int deleteDesignVersionByCodeLike(@Param("pattern") String pattern);

    default long countCurrentDesignVersion(@Param("dsId") String dsId) {
        return LookupQuerySupport.count(
                DesignVersion.class,
                new QueryWrapper<DesignVersion>().eq("DsId", dsId).eq("IsCurrent", 1));
    }

    default long countCurrentDesignVersionById(@Param("dsId") String dsId, @Param("versionId") String versionId) {
        return LookupQuerySupport.count(
                DesignVersion.class,
                new QueryWrapper<DesignVersion>()
                        .eq("DsId", dsId)
                        .eq("IsCurrent", 1)
                        .eq("Id", versionId));
    }

    // ==================== 款号工艺尺寸 / 尺寸模板 ====================

    @Delete(
            """
            DELETE FROM DS_DesignMfgSizeLine WHERE HeadId IN
              (SELECT HeadId FROM DS_DesignMfgSizeHeader WHERE DsId LIKE #{pattern})
            """)
    int deleteSizeLineByHeaderDsIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_DesignMfgSizeHeader WHERE DsId LIKE #{pattern}")
    int deleteSizeHeaderByDsIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_DesignMfgTplMeasureLine WHERE HeadId LIKE #{pattern}")
    int deleteTplMeasureLineByHeadIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_DesignMfgTplHeader WHERE HeadId LIKE #{pattern}")
    int deleteTplHeaderByHeadIdLike(@Param("pattern") String pattern);

    @Delete(
            """
            DELETE FROM DS_DesignMfgTplMeasureLine WHERE HeadId IN
              (SELECT HeadId FROM DS_DesignMfgTplHeader WHERE Code LIKE #{pattern})
            """)
    int deleteTplMeasureLineByTplCodeLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_DesignMfgTplHeader WHERE Code LIKE #{pattern}")
    int deleteTplHeaderByCodeLike(@Param("pattern") String pattern);

    @Insert("INSERT INTO DS_DesignMfgTplHeader (HeadId, Name, Code) VALUES (#{headId}, #{name}, #{code})")
    int insertTplHeader(@Param("headId") String headId, @Param("name") String name, @Param("code") String code);

    @Insert(
            """
            INSERT INTO DS_DesignMfgTplMeasureLine (LineId, HeadId, MeasurePart, MeasureMethod, RankNo)
            VALUES (#{lineId}, #{headId}, #{measurePart}, #{measureMethod}, #{rankNo})
            """)
    int insertTplMeasureLine(
            @Param("lineId") String lineId,
            @Param("headId") String headId,
            @Param("measurePart") String measurePart,
            @Param("measureMethod") String measureMethod,
            @Param("rankNo") int rankNo);

    default long countSizeLines(@Param("headId") String headId) {
        return LookupQuerySupport.count(
                DesignMfgSizeLine.class, new QueryWrapper<DesignMfgSizeLine>().eq("HeadId", headId));
    }

    default List<String> selectSizeLineMeasureParts(@Param("headId") String headId) {
        return LookupQuerySupport.list(
                        DesignMfgSizeLine.class,
                        new QueryWrapper<DesignMfgSizeLine>()
                                .select("MeasurePart AS MeasurePart")
                                .eq("HeadId", headId)
                                .orderByAsc("RankNo"))
                .stream()
                .map(DesignMfgSizeLine::getMeasurePart)
                .toList();
    }

    // ==================== BOM 业务规则 ====================

    @Delete(
            """
            DELETE FROM DS_DevBomLine WHERE HeadId IN
              (SELECT HeadId FROM DS_DevBomHeader WHERE DsId LIKE #{pattern})
            """)
    int deleteDevBomLineByHeaderDsIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_DevBomHeader WHERE DsId LIKE #{pattern}")
    int deleteDevBomHeaderByDsIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM PO_ProductLine WHERE ItemSkcId LIKE #{pattern}")
    int deleteProductLineBySkcIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM PO_AutoProduct1 WHERE ItemSkcId LIKE #{pattern}")
    int deleteAutoProductBySkcIdLike(@Param("pattern") String pattern);

    @Update("UPDATE DS_DevBomHeader SET AuditStatus = #{status} WHERE HeadId = #{headId}")
    int updateDevBomAuditStatus(@Param("headId") String headId, @Param("status") int status);

    @Update("UPDATE DS_DevBomHeader SET BomStatus = '大货' WHERE HeadId = #{headId}")
    int markDevBomAsBulk(@Param("headId") String headId);

    @Insert("INSERT INTO PO_ProductLine (LineId, HeadId, ItemSkcId) VALUES (#{lineId}, #{headId}, #{itemSkcId})")
    int insertProductLine(
            @Param("lineId") String lineId, @Param("headId") String headId, @Param("itemSkcId") String itemSkcId);

    @Insert("INSERT INTO PO_AutoProduct1 (Id, ItemSkcId, ChangeStatus) VALUES (#{id}, #{itemSkcId}, #{status})")
    int insertAutoProduct(@Param("id") String id, @Param("itemSkcId") String itemSkcId, @Param("status") String status);

    // ==================== EXT 域清理 ====================

    @Delete(
            """
            DELETE FROM EXT_ItemProcTplLine WHERE HeadId IN
              (SELECT HeadId FROM EXT_ItemProcTplHeader WHERE TplName LIKE #{pattern})
            """)
    int deleteProcTplLineByTplNameLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM EXT_ItemProcTplHeader WHERE TplName LIKE #{pattern}")
    int deleteProcTplHeaderByTplNameLike(@Param("pattern") String pattern);

    @Delete(
            """
            DELETE FROM EXT_ItemTechTplLine WHERE HeadId IN
              (SELECT HeadId FROM EXT_ItemTechTplHeader WHERE TplName LIKE #{pattern})
            """)
    int deleteTechTplLineByTplNameLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM EXT_ItemTechTplHeader WHERE TplName LIKE #{pattern}")
    int deleteTechTplHeaderByTplNameLike(@Param("pattern") String pattern);

    @Delete(
            """
            DELETE FROM EXT_ItemProcData
             WHERE ProcCode LIKE #{pattern} OR ProcName LIKE #{pattern} OR ProcDesc LIKE #{pattern}
            """)
    int deleteProcDataByFieldsLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM EXT_ItemProcGrade WHERE ProcGrade LIKE #{pattern}")
    int deleteProcGradeByGradeLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM EXT_ItemStyleTypeData WHERE StyleType LIKE #{pattern}")
    int deleteStyleTypeDataByTypeLike(@Param("pattern") String pattern);

    // ==================== 工艺成本规则 ====================

    @Delete("DELETE FROM CST_ProcessCost WHERE DsId LIKE #{pattern}")
    int deleteProcessCostByDsIdLike(@Param("pattern") String pattern);

    @Delete(
            """
            DELETE FROM DS_ItemBomHeader WHERE ItemSkcId IN
              (SELECT Id FROM DS_ItemSkc WHERE DsId LIKE #{pattern})
            """)
    int deleteItemBomHeaderBySkcDsIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM VD_Vendor WHERE Id LIKE #{pattern}")
    int deleteVendorByIdLike(@Param("pattern") String pattern);

    @Insert("INSERT INTO VD_Vendor (Id, VdName, IsEnabled) VALUES (#{id}, '加工厂', 1)")
    int insertVendor(@Param("id") String id);

    @Insert(
            """
            INSERT INTO DS_ItemBomHeader (HeadId, ItemSkcId, AuditStatus)
            VALUES (#{headId}, #{itemSkcId}, #{auditStatus})
            """)
    int insertItemBomHeader(
            @Param("headId") String headId,
            @Param("itemSkcId") String itemSkcId,
            @Param("auditStatus") int auditStatus);

    @Delete(
            """
            DELETE FROM SYS_Config
             WHERE ParaCode IN ('CST_PROCESSCOST2_FOR_ADD','CST_PROCESSCOST3_FOR_ADD')
            """)
    int deleteProcessCostConfig();

    @Insert("INSERT INTO SYS_Config (Id, ParaCode, ParaValue) VALUES (991001, 'CST_PROCESSCOST2_FOR_ADD', '1')")
    int insertProcessCostConfig();

    @Update("UPDATE CST_ProcessCost SET AuditStatus = #{status} WHERE Id = #{id}")
    int updateProcessCostAuditStatus(@Param("id") String id, @Param("status") int status);

    // ==================== 样衣 / 样衣外发 ====================

    @Delete("DELETE FROM DS_SampleOrder WHERE DsId LIKE #{pattern}")
    int deleteSampleOrderByDsIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_SampleOrder WHERE DsId LIKE #{pattern} OR Id LIKE #{pattern}")
    int deleteSampleOrderByDsIdOrIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_Sample WHERE SampleNo LIKE #{pattern} OR DesignCode LIKE #{pattern}")
    int deleteSampleByNoOrCodeLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_SamplePaper WHERE SampleOrderId LIKE #{pattern}")
    int deleteSamplePaperByOrderIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_SampleCut WHERE SampleOrderId LIKE #{pattern}")
    int deleteSampleCutByOrderIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_SampleLoan WHERE SampleId LIKE #{pattern}")
    int deleteSampleLoanBySampleIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_SampleReturn WHERE SampleId LIKE #{pattern}")
    int deleteSampleReturnBySampleIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_DesignMfgSizeLine WHERE HeadId LIKE #{pattern}")
    int deleteSizeLineByHeadIdLike(@Param("pattern") String pattern);

    @Delete("DELETE FROM DS_DesignMfgSizeHeader WHERE DsId LIKE #{pattern}")
    int deleteSizeHeaderByDsIdLikePattern(@Param("pattern") String pattern);

    @Insert(
            """
            INSERT INTO DS_SamplePaper (Id, SampleOrderId, PaperUser, CreateDate)
            VALUES (#{id}, #{sampleOrderId}, #{paperUser}, NOW())
            """)
    int insertSamplePaper(
            @Param("id") String id, @Param("sampleOrderId") String sampleOrderId, @Param("paperUser") String paperUser);

    @Delete("DELETE FROM DS_SamplePaper WHERE SampleOrderId = #{sampleOrderId}")
    int deleteSamplePaperByOrderId(@Param("sampleOrderId") String sampleOrderId);

    @Delete("DELETE FROM MTR_Warehouse WHERE Id LIKE #{pattern}")
    int deleteWarehouseByIdLike(@Param("pattern") String pattern);

    @Insert(
            """
            INSERT INTO MTR_Warehouse (Id, WarehouseName, IsEnabled, CreateDate)
            VALUES (#{id}, #{name}, 1, NOW())
            """)
    int insertWarehouse(@Param("id") String id, @Param("name") String name);

    @Insert(
            """
            INSERT INTO DS_SampleOrder (Id, DsId, OrderNum, CreateDate)
            VALUES (#{id}, #{dsId}, #{orderNum}, NOW())
            """)
    int insertSampleOrder(@Param("id") String id, @Param("dsId") String dsId, @Param("orderNum") String orderNum);

    @Insert(
            """
            INSERT INTO DS_DesignMfgSizeHeader (HeadId, DsId, CreateDate)
            VALUES (#{headId}, #{dsId}, NOW())
            """)
    int insertSizeHeader(@Param("headId") String headId, @Param("dsId") String dsId);

    // ==================== 技术属性 ====================

    @Delete("DELETE FROM DS_TechAttr WHERE DsId LIKE #{pattern}")
    int deleteTechAttrByDsIdLike(@Param("pattern") String pattern);
}
