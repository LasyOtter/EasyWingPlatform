package com.easywing.platform.scm.inventory.mapper;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * scm-inventory-service 端到端测试夹具 Mapper。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface InventoryTestFixtureMapper {

    // ===== BaseCapacityPlanE2ETest =====

    @Delete("DELETE FROM WARN_BaseCapacityPlan WHERE VdId LIKE CONCAT(#{prefix}, '%')")
    int deleteCapacityPlansByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM VD_Vendor WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteVendorsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM BASE_StyleType WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteStyleTypesByPrefix(@Param("prefix") String prefix);

    @Insert("INSERT INTO VD_Vendor (Id, VdShortName, IsEnabled) VALUES (#{id}, #{shortName}, 1)")
    int insertVendor(@Param("id") String id, @Param("shortName") String shortName);

    @Insert("INSERT INTO BASE_StyleType (Id, Name, IsEnabled) VALUES (#{id}, #{name}, 1)")
    int insertStyleType(@Param("id") String id, @Param("name") String name);

    @Update("UPDATE WARN_BaseCapacityPlan SET AuditStatus = #{status} WHERE Id = #{id}")
    int updateCapacityPlanAuditStatus(@Param("id") String id, @Param("status") int status);

    // ===== PdaOfflineResendE2ETest =====

    @Delete("DELETE FROM MTR_PdaSubmitLog WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deletePdaSubmitLogsByPrefix(@Param("prefix") String prefix);

    // ===== QualityCheckPrintDataE2ETest =====

    @Delete("DELETE FROM MTR_QualityCheckItemResult WHERE QualityCheckId LIKE CONCAT(#{prefix}, '%')")
    int deleteQualityCheckItemResultsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_QualityCheckItem WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteQualityCheckItemsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_QualityCheck WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteQualityChecksByPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO MTR_QualityCheckItemResult
              (Id, QualityCheckId, QualityCheckItemId, CheckVaule, CheckResult, Remark, CreateBy, CreateDate)
            VALUES (#{id}, #{qualityCheckId}, #{qualityCheckItemId}, #{checkValue}, #{checkResult},
                    #{remark}, #{createBy}, NOW())
            """)
    int insertQualityCheckItemResult(
            @Param("id") String id,
            @Param("qualityCheckId") String qualityCheckId,
            @Param("qualityCheckItemId") String qualityCheckItemId,
            @Param("checkValue") String checkValue,
            @Param("checkResult") String checkResult,
            @Param("remark") String remark,
            @Param("createBy") String createBy);

    @Insert(
            """
            INSERT INTO MTR_QualityCheckItem
              (Id, QualityCheckId, CheckItem, CheckMethod, CheckStandard, CheckCategory, RankNo, CreateDate)
            VALUES (#{id}, #{qualityCheckId}, #{checkItem}, #{checkMethod}, #{checkStandard},
                    #{checkCategory}, #{rankNo}, NOW())
            """)
    int insertQualityCheckItem(
            @Param("id") String id,
            @Param("qualityCheckId") String qualityCheckId,
            @Param("checkItem") String checkItem,
            @Param("checkMethod") String checkMethod,
            @Param("checkStandard") String checkStandard,
            @Param("checkCategory") String checkCategory,
            @Param("rankNo") Integer rankNo);

    @Insert(
            """
            INSERT INTO MTR_QualityCheck
              (Id, IsEnabled, VdMtrId, CheckCategory, ApplyDate, ResultDate,
               CheckEnt, MtrIngredient, KgPerMeter, MultipleJudge, CheckResult,
               CreateBy, CreateDate)
            VALUES (#{id}, 1, #{vdMtrId}, #{checkCategory}, NOW(), NULL, '测试实验室', '棉', 180.5,
                    '送检中', '待判定', 'tester', NOW())
            """)
    int insertQualityCheck(
            @Param("id") String id, @Param("vdMtrId") String vdMtrId, @Param("checkCategory") String checkCategory);

    // ===== ReportEngineE2ETest =====

    @Delete("DELETE FROM BASE_Color WHERE Code LIKE CONCAT(#{prefix}, '%')")
    int deleteColorsByPrefix(@Param("prefix") String prefix);

    @Insert("INSERT INTO BASE_Color (Id, Name, Code, IsEnabled) VALUES (#{id}, #{name}, #{code}, 1)")
    int insertColor(@Param("id") String id, @Param("name") String name, @Param("code") String code);

    /** 全部颜色数（原 SQL，改为 Wrapper 计数） */
    default long countAllColors() {
        return Db.count(Wrappers.<Map<String, Object>>query());
    }

    // ===== 兼容 MtrBiz/RptExtra 夹具（按需追加） =====

    @Delete(
            """
            DELETE FROM MTR_TakeMtrOutLine WHERE HeadId IN (
              SELECT HeadId FROM MTR_TakeMtrOutHeader WHERE TakeMtrId IN (
                SELECT HeadId FROM MTR_TakeMtrHeader WHERE TakeUser LIKE 'mb-%' OR TakeUser LIKE 'mtrb-%'
                  OR ItemSpu LIKE 'mb-%' OR ItemSpu LIKE 'mtrb-%'
                  OR OrderCatagory LIKE 'mb-%' OR OrderCatagory LIKE 'mtrb-%'))
            """)
    int deleteMtrBizOutLines();

    @Delete(
            """
            DELETE FROM MTR_TakeMtrOutHeader WHERE TakeMtrId IN (
              SELECT HeadId FROM MTR_TakeMtrHeader WHERE TakeUser LIKE 'mb-%' OR TakeUser LIKE 'mtrb-%'
                OR ItemSpu LIKE 'mb-%' OR ItemSpu LIKE 'mtrb-%'
                OR OrderCatagory LIKE 'mb-%' OR OrderCatagory LIKE 'mtrb-%')
            """)
    int deleteMtrBizOutHeaders();

    @Delete(
            """
            DELETE FROM MTR_TakeMtrLine WHERE HeadId IN (
              SELECT HeadId FROM MTR_TakeMtrHeader WHERE TakeUser LIKE 'mb-%' OR TakeUser LIKE 'mtrb-%'
                OR ItemSpu LIKE 'mb-%' OR ItemSpu LIKE 'mtrb-%'
                OR OrderCatagory LIKE 'mb-%' OR OrderCatagory LIKE 'mtrb-%')
            """)
    int deleteMtrBizLines();

    @Delete(
            """
            DELETE FROM MTR_TakeMtrHeader WHERE TakeUser LIKE 'mb-%' OR TakeUser LIKE 'mtrb-%'
              OR ItemSpu LIKE 'mb-%' OR ItemSpu LIKE 'mtrb-%'
              OR OrderCatagory LIKE 'mb-%' OR OrderCatagory LIKE 'mtrb-%'
            """)
    int deleteMtrBizHeaders();

    @Delete("DELETE FROM BASE_OrderNum WHERE Catagory IN ('H','K') AND CreateDate >= DATE_SUB(NOW(), INTERVAL 1 DAY)")
    int deleteRecentOrderNums();

    @Delete("DELETE FROM MTR_Transaction WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteTransactionsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_Inventory WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteInventoryByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_MaterielCode WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteMaterielCodesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_Warehouse WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteWarehousesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_QtyCheckHeader WHERE HeadId LIKE CONCAT(#{prefix}, '%')")
    int deleteQtyCheckHeadersByPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO MTR_TakeMtrHeader (HeadId, VdId, OrderNum, OrderCatagory, TakeUser, CreateDate)
            VALUES (#{headId}, ' ', #{orderNum}, '生产领用', #{takeUser}, NOW())
            """)
    int insertTakeMtrHeader(
            @Param("headId") String headId, @Param("orderNum") String orderNum, @Param("takeUser") String takeUser);

    @Insert(
            """
            INSERT INTO MTR_TakeMtrLine (LineId, HeadId, Status, ReqQty, CreateDate)
            VALUES (#{lineId}, #{headId}, '待出库', 10, NOW())
            """)
    int insertTakeMtrLinePending(@Param("lineId") String lineId, @Param("headId") String headId);

    @Update("UPDATE MTR_TakeMtrLine SET Status = '已出库' WHERE HeadId = #{headId}")
    int markTakeMtrLineOut(@Param("headId") String headId);

    @Insert(
            """
            INSERT INTO MTR_MaterielCode (Id, ItemCode, ItemName, IsEnabled, CreateDate)
            VALUES (#{id}, #{itemCode}, #{itemName}, 1, NOW())
            """)
    int insertMaterielCode(
            @Param("id") String id, @Param("itemCode") String itemCode, @Param("itemName") String itemName);

    @Insert(
            """
            INSERT INTO MTR_MaterielCode (Id, ItemCode, ItemName, ColorId, IsEnabled, CreateDate)
            VALUES (#{id}, #{itemCode}, #{itemName}, #{colorId}, 1, NOW())
            """)
    int insertMaterielCodeWithColor(
            @Param("id") String id,
            @Param("itemCode") String itemCode,
            @Param("itemName") String itemName,
            @Param("colorId") String colorId);

    @Insert(
            """
            INSERT INTO MTR_TakeMtrOutLine (LineId, HeadId, MtrCodeId, TakeOutQty, CreateDate)
            VALUES (#{lineId}, #{headId}, #{mtrCodeId}, 5, NOW())
            """)
    int insertTakeMtrOutLine(
            @Param("lineId") String lineId, @Param("headId") String headId, @Param("mtrCodeId") String mtrCodeId);

    @Insert("INSERT INTO MTR_Warehouse (Id, WarehouseName, IsEnabled, CreateDate) VALUES (#{id}, #{name}, 1, NOW())")
    int insertWarehouse(@Param("id") String id, @Param("name") String name);

    @Insert(
            """
            INSERT INTO MTR_Inventory (Id, WarehouseLocationId, MtrCodeId, Quantity, CreateDate)
            VALUES (#{id}, #{warehouseId}, #{mtrCodeId}, 100, NOW())
            """)
    int insertInventory(
            @Param("id") String id, @Param("warehouseId") String warehouseId, @Param("mtrCodeId") String mtrCodeId);

    @Insert(
            """
            INSERT INTO MTR_QtyCheckHeader (HeadId, OrderNum, Category, CreateDate)
            VALUES (#{headId}, #{orderNum}, #{category}, NOW())
            """)
    int insertQtyCheckHeader(
            @Param("headId") String headId, @Param("orderNum") String orderNum, @Param("category") String category);

    @Insert(
            """
            INSERT INTO MTR_Transaction (Id, TransactionType, MtrCodeId, TransactionQty, SourceHeadId, CreateDate)
            VALUES (#{id}, #{type}, #{mtrCodeId}, #{qty}, #{sourceHeadId}, NOW())
            """)
    int insertTransaction(
            @Param("id") String id,
            @Param("type") String type,
            @Param("mtrCodeId") String mtrCodeId,
            @Param("qty") double qty,
            @Param("sourceHeadId") String sourceHeadId);

    /** information_schema 表是否存在（原 SQL，改为 Wrapper 计数） */
    default long countTableExists(@Param("tableName") String tableName) {
        return Db.count(Wrappers.<Map<String, Object>>query()
                .apply("table_schema = DATABASE()")
                .eq("table_name", tableName));
    }

    default long countPdaSubmitLog(@Param("id") String id) {
        return Db.count(Wrappers.<Map<String, Object>>query().eq("Id", id));
    }

    default List<Map<String, Object>> selectPdaSubmitLogResult(@Param("id") String id) {
        return Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("ResultJson AS ResultJson")
                .eq("Id", id));
    }

    // ===== RptExtraDefinitionsE2ETest =====

    @Delete(
            """
            DELETE FROM PDC_MarkupApplyLine WHERE HeadId IN (
              SELECT HeadId FROM PDC_MarkupApplyHeader WHERE PoProductLineId LIKE CONCAT(#{prefix}, '%'))
            """)
    int deleteMarkupLinesByHeaderLinePrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PDC_MarkupApplyHeader WHERE PoProductLineId LIKE CONCAT(#{prefix}, '%')")
    int deleteMarkupHeadersByLinePrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PDC_StorageOrderLine WHERE HeadId LIKE CONCAT(#{prefix}, '%')")
    int deleteStorageOrderLinesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PDC_StorageOrderHeader WHERE HeadId LIKE CONCAT(#{prefix}, '%')")
    int deleteStorageOrderHeadersByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PDC_CutOrder WHERE PoProductLineId LIKE CONCAT(#{prefix}, '%')")
    int deleteCutOrdersByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PO_ProductLine WHERE HeadId LIKE CONCAT(#{prefix}, '%')")
    int deletePoProductLinesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PO_ProductHeader WHERE HeadId LIKE CONCAT(#{prefix}, '%')")
    int deletePoProductHeadersByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM FNC_CostAccountHeader WHERE HeadId LIKE CONCAT(#{prefix}, '%')")
    int deleteCostAccountHeadersByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PDC_OrderAllot WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteOrderAllotsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_ItemSkc WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteSkcsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_Design WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteDesignsByPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO DS_Design (Id, DesignCode, DesignSeason, OrganizationId, OrgId)
            VALUES (#{id}, #{designCode}, #{season}, #{organizationId}, #{orgId})
            """)
    int insertDesign(
            @Param("id") String id,
            @Param("designCode") String designCode,
            @Param("season") String season,
            @Param("organizationId") int organizationId,
            @Param("orgId") int orgId);

    @Insert(
            """
            INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, OrderCategory, AuditStatus,
                                          OrganizationId, OrgId, DsId, CreateDate)
            VALUES (#{headId}, #{orderNum}, 1, '首单', 3, 9, 7, #{dsId}, NOW())
            """)
    int insertPoProductHeader(
            @Param("headId") String headId, @Param("orderNum") String orderNum, @Param("dsId") String dsId);

    @Insert(
            """
            INSERT INTO PO_ProductLine (LineId, HeadId, ItemSkcId, PoStatus, Qty_Total, PoUnitPrice,
                                        ReqStorageDate, NewReqStorageDate)
            VALUES (#{lineId}, #{headId}, #{skcId}, '正常', 10, 50.00, NOW(), NOW())
            """)
    int insertPoProductLine(
            @Param("lineId") String lineId, @Param("headId") String headId, @Param("skcId") String skcId);

    @Insert(
            """
            INSERT INTO DS_ItemSkc (Id, ItemSkc, ItemName, ItemSpu, StandardPrice, DsId, IsEnabled)
            VALUES (#{id}, #{itemSkc}, '测试品', 'SPU-X', 100.00, #{dsId}, 1)
            """)
    int insertRptSkc(@Param("id") String id, @Param("itemSkc") String itemSkc, @Param("dsId") String dsId);

    @Insert(
            """
            INSERT INTO PDC_StorageOrderHeader (HeadId, OrderNum, StorageCategory, CreateDate)
            VALUES (#{headId}, #{orderNum}, '成品', NOW())
            """)
    int insertStorageOrderHeader(@Param("headId") String headId, @Param("orderNum") String orderNum);

    @Insert(
            """
            INSERT INTO PDC_StorageOrderLine (LineId, HeadId, PoProductLineId, Qty_Total)
            VALUES (#{lineId}, #{headId}, #{poLineId}, #{qty})
            """)
    int insertStorageOrderLine(
            @Param("lineId") String lineId,
            @Param("headId") String headId,
            @Param("poLineId") String poLineId,
            @Param("qty") int qty);

    @Insert(
            """
            INSERT INTO BASE_Week (BeginDate, EndDate, WeekIndex, WeekName, WeekName2,
                                   WeekMonth, WeekYear, DayNum)
            VALUES (#{beginDate}, #{endDate}, #{weekIndex}, #{weekName}, #{weekName2},
                    #{weekMonth}, #{weekYear}, #{dayNum})
            """)
    int insertWeek(
            @Param("beginDate") java.time.LocalDateTime beginDate,
            @Param("endDate") java.time.LocalDateTime endDate,
            @Param("weekIndex") int weekIndex,
            @Param("weekName") String weekName,
            @Param("weekName2") String weekName2,
            @Param("weekMonth") int weekMonth,
            @Param("weekYear") int weekYear,
            @Param("dayNum") int dayNum);

    default long countBaseWeekByYear(@Param("year") int year) {
        return Db.count(Wrappers.<Map<String, Object>>query().eq("WeekYear", year));
    }

    @Insert(
            """
            INSERT INTO PDC_MarkupApplyHeader (HeadId, PoProductLineId, AuditStatus)
            VALUES (#{headId}, #{poLineId}, 3)
            """)
    int insertMarkupApplyHeader(@Param("headId") String headId, @Param("poLineId") String poLineId);

    @Insert(
            """
            INSERT INTO PDC_MarkupApplyLine (LineId, HeadId, OrderCatagory, OldPrice, NewPrice, UnitQty, MarkupReason)
            VALUES (#{lineId}, #{headId}, '加工费', #{oldPrice}, #{newPrice}, #{unitQty}, '加工费')
            """)
    int insertMarkupApplyLine(
            @Param("lineId") String lineId,
            @Param("headId") String headId,
            @Param("oldPrice") int oldPrice,
            @Param("newPrice") int newPrice,
            @Param("unitQty") int unitQty);

    @Insert(
            """
            INSERT INTO PDC_MarkupApplyLine (LineId, HeadId, OldPrice, NewPrice, UnitQty, MarkupReason)
            VALUES (#{lineId}, #{headId}, #{oldPrice}, #{newPrice}, #{unitQty}, '加工费')
            """)
    int insertMarkupApplyLineNoCat(
            @Param("lineId") String lineId,
            @Param("headId") String headId,
            @Param("oldPrice") int oldPrice,
            @Param("newPrice") int newPrice,
            @Param("unitQty") int unitQty);

    @Insert(
            """
            INSERT INTO VD_Vendor (Id, VdShortName, VdName, VdCategory, VdType, IsEnabled)
            VALUES (#{id}, #{shortName}, #{name}, '成衣', '生产商', 1)
            """)
    int insertVendorFull(@Param("id") String id, @Param("shortName") String shortName, @Param("name") String name);

    @Insert("INSERT INTO PDC_OrderAllot (Id, OrderNum, VdId) VALUES (#{id}, #{orderNum}, #{vdId})")
    int insertOrderAllot(@Param("id") String id, @Param("orderNum") String orderNum, @Param("vdId") String vdId);
}
