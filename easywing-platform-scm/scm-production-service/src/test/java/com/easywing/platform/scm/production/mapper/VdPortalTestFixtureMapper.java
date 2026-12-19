package com.easywing.platform.scm.production.mapper;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import com.easywing.platform.scm.production.entity.DelayApplyHeader;
import com.easywing.platform.scm.production.entity.OrderAllot;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 供应商协同门户端到端测试夹具 Mapper（{@code VdPortalScopeE2ETest}）。
 * <p>
 * 所有 DELETE 都按 {@code vdp-} 前缀精确清理，避免影响真实库；
 * 其余为造数与断言查询。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface VdPortalTestFixtureMapper {

    // ========== 清理 ==========

    @Delete(
            "DELETE FROM DS_SampleCut WHERE SampleOrderId IN (SELECT Id FROM DS_SampleOrder WHERE Id LIKE CONCAT(#{p}, '%'))")
    int deleteSampleCutsByPrefix(@Param("p") String prefix);

    @Delete(
            "DELETE FROM MTR_OddMtrInLine WHERE HeadId IN (SELECT HeadId FROM MTR_OddMtrInHeader WHERE VdId LIKE CONCAT(#{p}, '%'))")
    int deleteOddMtrInLinesByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM MTR_OddMtrInHeader WHERE VdId LIKE CONCAT(#{p}, '%')")
    int deleteOddMtrInHeadersByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM PDC_Exception WHERE PoProductLineId LIKE CONCAT(#{p}, '%')")
    int deleteExceptionsByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM PDC_ApplyStorageDate WHERE PoProductLineId LIKE CONCAT(#{p}, '%')")
    int deleteApplyStorageDatesByPrefix(@Param("p") String prefix);

    @Delete(
            "DELETE FROM PDC_ApplyPoCloseDate WHERE PoProductHeadId IN (SELECT HeadId FROM PO_ProductHeader WHERE OrderNum LIKE CONCAT(#{p}, '%'))")
    int deleteApplyPoCloseDatesByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM VD_InvoiceInfo WHERE VdId LIKE CONCAT(#{p}, '%')")
    int deleteInvoiceInfosByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM VD_MtrVdReview WHERE VdId LIKE CONCAT(#{p}, '%')")
    int deleteMtrVdReviewsByPrefix(@Param("p") String prefix);

    @Delete(
            "DELETE FROM DS_SamplePaper WHERE SampleOrderId IN (SELECT Id FROM DS_SampleOrder WHERE Id LIKE CONCAT(#{p}, '%'))")
    int deleteSamplePapersByPrefix(@Param("p") String prefix);

    @Delete(
            "DELETE FROM DS_SampleSecProcess WHERE SampleOrderId IN (SELECT Id FROM DS_SampleOrder WHERE Id LIKE CONCAT(#{p}, '%'))")
    int deleteSampleSecProcessesByPrefix(@Param("p") String prefix);

    @Delete(
            "DELETE FROM DS_SampleTailor WHERE SampleOrderId IN (SELECT Id FROM DS_SampleOrder WHERE Id LIKE CONCAT(#{p}, '%'))")
    int deleteSampleTailorsByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM DS_SampleOrder WHERE Id LIKE CONCAT(#{p}, '%')")
    int deleteSampleOrdersByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM DS_Design WHERE Id LIKE CONCAT(#{p}, '%')")
    int deleteDesignsByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM MTR_TakeMtrHeader WHERE VdId LIKE CONCAT(#{p}, '%')")
    int deleteTakeMtrHeadersByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM PDC_StorageOrderLine WHERE PoProductLineId LIKE CONCAT(#{p}, '%')")
    int deleteStorageOrderLinesByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM PDC_StorageOrderHeader WHERE OrderNum LIKE CONCAT(#{p}, '%')")
    int deleteStorageOrderHeadersByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM PDC_MarkupApplyHeader WHERE PoProductLineId LIKE CONCAT(#{p}, '%')")
    int deleteMarkupApplyHeadersByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM PDC_DelayApplyHeader WHERE RelOrderNum LIKE CONCAT(#{p}, '%')")
    int deleteDelayApplyHeadersByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM PDC_ReserveStorageHeader WHERE RelOrderNum LIKE CONCAT(#{p}, '%')")
    int deleteReserveStorageHeadersByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM MTR_Warehouse WHERE Id LIKE CONCAT(#{p}, '%')")
    int deleteWarehousesByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM PDC_OrderAllot WHERE Id LIKE CONCAT(#{p}, '%')")
    int deleteOrderAllotsByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM PO_ProductLine WHERE LineId LIKE CONCAT(#{p}, '%')")
    int deletePoLinesByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM PO_ProductHeader WHERE HeadId LIKE CONCAT(#{p}, '%')")
    int deletePoHeadersByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM VD_Vendor WHERE Id LIKE CONCAT(#{p}, '%')")
    int deleteVendorsByPrefix(@Param("p") String prefix);

    @Delete("DELETE FROM maku_boot.sys_user WHERE username LIKE CONCAT(#{p}, '%')")
    int deleteUsersByPrefix(@Param("p") String prefix);

    // ========== 造数 ==========

    @Insert("INSERT INTO VD_Vendor (Id, VdShortName, IsEnabled) VALUES (#{id}, #{shortName}, 1)")
    int insertVendor(@Param("id") String id, @Param("shortName") String shortName);

    @Insert(
            """
            INSERT INTO VD_Vendor (Id, VdShortName, VdCategory, IsEnabled)
            VALUES (#{id}, #{shortName}, #{category}, 1)
            """)
    int insertVendorWithCategory(
            @Param("id") String id, @Param("shortName") String shortName, @Param("category") String category);

    @Insert(
            """
            INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, AuditStatus, PoQtyTotal, CreateDate)
            VALUES (#{headId}, #{orderNum}, #{orderStatus}, 3, 100, NOW())
            """)
    int insertPoHeader(
            @Param("headId") String headId, @Param("orderNum") String orderNum, @Param("orderStatus") int orderStatus);

    @Insert(
            """
            INSERT INTO PDC_OrderAllot (Id, OrderNum, VdId, IsVdConfirm, AuditStatus)
            VALUES (#{allotId}, #{orderNum}, #{vdId}, #{confirmed}, 3)
            """)
    int insertOrderAllot(
            @Param("allotId") String allotId,
            @Param("orderNum") String orderNum,
            @Param("vdId") String vdId,
            @Param("confirmed") int confirmed);

    @Insert(
            """
            INSERT INTO maku_boot.sys_user (username, password, real_name, status, deleted, scm_vd_id)
            VALUES (#{userName}, 'x', #{userName}, 1, 0, #{vdId})
            """)
    int insertUser(@Param("userName") String userName, @Param("vdId") String vdId);

    default Long selectUserIdByUserName(@Param("userName") String userName) {
        List<Map<String, Object>> rows =
                SqlRunner.db().selectList("SELECT id FROM maku_boot.sys_user WHERE username = {0}", userName);
        if (rows.isEmpty() || rows.get(0).get("id") == null) {
            return null;
        }
        Object id = rows.get(0).get("id");
        return id instanceof Number n ? n.longValue() : Long.valueOf(String.valueOf(id));
    }

    @Insert("INSERT INTO MTR_Warehouse (Id, WarehouseName, IsEnabled) VALUES (#{id}, #{name}, #{enabled})")
    int insertWarehouse(@Param("id") String id, @Param("name") String name, @Param("enabled") int enabled);

    @Insert("INSERT INTO PDC_StorageOrderHeader (HeadId, OrderNum) VALUES (#{headId}, #{orderNum})")
    int insertStorageOrderHeader(@Param("headId") String headId, @Param("orderNum") String orderNum);

    @Insert(
            "INSERT INTO PDC_StorageOrderLine (LineId, HeadId, PoProductLineId, Qty_Total) VALUES (#{lineId}, #{headId}, #{poLineId}, #{qty})")
    int insertStorageOrderLine(
            @Param("lineId") String lineId,
            @Param("headId") String headId,
            @Param("poLineId") String poLineId,
            @Param("qty") int qty);

    @Insert(
            "INSERT INTO PDC_StorageOrderLine (LineId, HeadId, PoProductLineId) VALUES (#{lineId}, #{headId}, #{poLineId})")
    int insertStorageOrderLineOnly(
            @Param("lineId") String lineId, @Param("headId") String headId, @Param("poLineId") String poLineId);

    default String selectPoHeadIdByOrderNum(@Param("orderNum") String orderNum) {
        List<Map<String, Object>> rows =
                SqlRunner.db().selectList("SELECT HeadId FROM PO_ProductHeader WHERE OrderNum = {0}", orderNum);
        return rows.isEmpty() ? null : (String) rows.get(0).get("HeadId");
    }

    @Insert("INSERT INTO PO_ProductLine (LineId, HeadId) VALUES (#{lineId}, #{headId})")
    int insertPoLine(@Param("lineId") String lineId, @Param("headId") String headId);

    default List<String> selectRptDefinitionCodes(@Param("defCode") String defCode) {
        return SqlRunner.db().selectList("SELECT DefCode FROM Rpt_Definition WHERE DefCode = {0}", defCode).stream()
                .map(r -> (String) r.get("DefCode"))
                .toList();
    }

    @Insert("INSERT INTO DS_Design (Id, DesignCode) VALUES (#{id}, #{designCode})")
    int insertDesign(@Param("id") String id, @Param("designCode") String designCode);

    @Insert(
            """
            INSERT INTO DS_SampleOrder (Id, OrderNum, DsId, Status, DevelopType, DevelopVdId)
            VALUES (#{id}, #{orderNum}, #{dsId}, '进行中', '外部开发', #{vdId})
            """)
    int insertSampleOrder(
            @Param("id") String id,
            @Param("orderNum") String orderNum,
            @Param("dsId") String dsId,
            @Param("vdId") String vdId);

    @Insert("INSERT INTO MTR_Warehouse (Id, WarehouseName, IsEnabled) VALUES (#{id}, '余料仓', 1)")
    int insertOddWarehouse(@Param("id") String id);

    @Insert("INSERT INTO MTR_Materiel (Id, MtrCode, MtrName) VALUES (#{id}, 'ODDMTR1', 'ODD-CLOTH')")
    int insertOddMateriel(@Param("id") String id);

    @Insert(
            "INSERT INTO MTR_MaterielCode (Id, MtrId, ItemCode, ItemName) VALUES (#{id}, #{mtrId}, 'ODDITEM1', 'ODD-CODE')")
    int insertOddMaterielCode(@Param("id") String id, @Param("mtrId") String mtrId);

    @Delete("DELETE FROM MTR_MaterielCode WHERE ItemCode = 'ODDITEM1'")
    int deleteOddMaterielCodes();

    @Delete("DELETE FROM MTR_Materiel WHERE MtrCode = 'ODDMTR1'")
    int deleteOddMateriels();

    @Delete("DELETE FROM MTR_Warehouse WHERE Id = #{id}")
    int deleteWarehouseById(@Param("id") String id);

    @Insert(
            """
            INSERT INTO VD_MtrVdReview (Id, VdId, CurRevCycle, CurValidityEnd, AuditStatus)
            VALUES (#{id}, #{vdId}, '年度', '2030-01-01', 3)
            """)
    int insertMtrVdReview(@Param("id") String id, @Param("vdId") String vdId);

    // ========== 断言查询 ==========

    default Map<String, Object> selectOrderAllotConfirmFirst(@Param("id") String id) {
        List<OrderAllot> l = SqlHelper.execute(
                OrderAllot.class,
                b -> b.selectList(Wrappers.<OrderAllot>lambdaQuery().eq(OrderAllot::getId, id)));
        if (l.isEmpty()) {
            return null;
        }
        java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
        m.put("IsVdConfirmFirst", l.get(0).getIsVdConfirmFirst());
        m.put("VdConfirmDateFirst", l.get(0).getVdConfirmDateFirst());
        return m;
    }

    default Map<String, Object> selectOrderAllotConfirmUser(@Param("id") String id) {
        List<OrderAllot> l = SqlHelper.execute(
                OrderAllot.class,
                b -> b.selectList(Wrappers.<OrderAllot>lambdaQuery().eq(OrderAllot::getId, id)));
        if (l.isEmpty()) {
            return null;
        }
        java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
        m.put("VdConfirmUser", l.get(0).getVdConfirmUser());
        m.put("VdConfirmDate", l.get(0).getVdConfirmDate());
        return m;
    }

    default Map<String, Object> selectDelayApplyHeader(@Param("headId") String headId) {
        List<DelayApplyHeader> l = SqlHelper.execute(
                DelayApplyHeader.class,
                b -> b.selectList(Wrappers.<DelayApplyHeader>lambdaQuery().eq(DelayApplyHeader::getHeadId, headId)));
        if (l.isEmpty()) {
            return null;
        }
        java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
        m.put("AuditStatus", l.get(0).getAuditStatus());
        m.put("Category", l.get(0).getCategory());
        return m;
    }

    default String selectTakeMtrHeaderVdId(@Param("headId") String headId) {
        List<java.util.Map<String, Object>> rows =
                SqlRunner.db().selectList("SELECT VdId FROM MTR_TakeMtrHeader WHERE HeadId = {0}", headId);
        return rows.isEmpty() ? null : (String) rows.get(0).get("VdId");
    }

    default String selectSecProcessVendorId(@Param("id") String id) {
        List<java.util.Map<String, Object>> rows =
                SqlRunner.db().selectList("SELECT ProcessVdId FROM DS_SampleSecProcess WHERE Id = {0}", id);
        return rows.isEmpty() ? null : (String) rows.get(0).get("ProcessVdId");
    }

    default Map<String, Object> selectSecProcessCompleteState(@Param("id") String id) {
        List<java.util.Map<String, Object>> rows = SqlRunner.db()
                .selectList(
                        "SELECT ComleteStatus, CompleteDate, SetCompleteBy FROM DS_SampleSecProcess WHERE Id = {0}",
                        id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Update("UPDATE MTR_OddMtrInHeader SET AuditStatus = 1 WHERE HeadId = #{headId}")
    int markOddMtrInAudited(@Param("headId") String headId);

    default Integer selectMtrVdReviewAuditStatus(@Param("id") String id) {
        List<java.util.Map<String, Object>> rows =
                SqlRunner.db().selectList("SELECT AuditStatus FROM VD_MtrVdReview WHERE Id = {0}", id);
        if (rows.isEmpty() || rows.get(0).get("AuditStatus") == null) {
            return null;
        }
        Object v = rows.get(0).get("AuditStatus");
        return v instanceof Number n ? n.intValue() : Integer.valueOf(String.valueOf(v));
    }
}
