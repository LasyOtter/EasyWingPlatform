package com.easywing.platform.scm.production.mapper;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import com.easywing.platform.scm.production.entity.ApplyPoCloseDate;
import com.easywing.platform.scm.production.entity.ApplyStorageDate;
import com.easywing.platform.scm.production.entity.DelayApplyHeader;
import com.easywing.platform.scm.production.entity.Exception;
import com.easywing.platform.scm.production.entity.MarkupApplyHeader;
import com.easywing.platform.scm.production.entity.OrderAllot;
import com.easywing.platform.scm.production.entity.ReserveStorageHeader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * scm-production-service 端到端测试夹具 Mapper。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ProductionTestFixtureMapper {

    // ===== OrderAllotOrderNumRuleE2ETest =====

    @Delete("DELETE FROM PDC_OrderAllot WHERE OrderNum LIKE CONCAT(#{prefix}, '%')")
    int deleteOrderAllotsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PO_ProductHeader WHERE OrderNum LIKE CONCAT(#{prefix}, '%')")
    int deletePoHeadersByPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, CreateDate)
            VALUES (#{headId}, #{orderNum}, #{orderStatus}, NOW())
            """)
    int insertPoHeader(
            @Param("headId") String headId, @Param("orderNum") String orderNum, @Param("orderStatus") int orderStatus);

    default long countOrderAllotsByOrderNum(@Param("orderNum") String orderNum) {
        Long c = SqlHelper.execute(
                OrderAllot.class,
                b -> b.selectCount(Wrappers.<OrderAllot>lambdaQuery().eq(OrderAllot::getOrderNum, orderNum)));
        return c == null ? 0L : c;
    }

    // ===== MerchandiserAndDelayRuleE2ETest =====

    @Delete("DELETE FROM PDC_MerchandiserInfo WHERE PoProductLineId LIKE CONCAT(#{prefix}, '%')")
    int deleteMerchandisersByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PDC_DelayApplyLine WHERE PoProductLineId LIKE CONCAT(#{prefix}, '%')")
    int deleteDelayApplyLinesByPrefix(@Param("prefix") String prefix);

    @Delete(
            """
            DELETE FROM PDC_DelayApplyHeader
             WHERE OrderNum LIKE CONCAT(#{prefix}, '%') OR RelOrderNum LIKE CONCAT(#{prefix}, '%')
            """)
    int deleteDelayApplyHeadersByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PO_ProductLine WHERE LineId LIKE CONCAT(#{prefix}, '%')")
    int deletePoLinesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PO_ProductHeader WHERE HeadId LIKE CONCAT(#{prefix}, '%')")
    int deletePoHeadersByHeadIdPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, CreateDate)
            VALUES (#{headId}, #{orderNum}, #{orderStatus}, #{createDate})
            """)
    int insertPoHeaderWithDate(
            @Param("headId") String headId,
            @Param("orderNum") String orderNum,
            @Param("orderStatus") int orderStatus,
            @Param("createDate") LocalDateTime createDate);

    @Insert("INSERT INTO PO_ProductLine (LineId, HeadId) VALUES (#{lineId}, #{headId})")
    int insertPoLine(@Param("lineId") String lineId, @Param("headId") String headId);

    @Insert("INSERT INTO PDC_OrderAllot (Id, OrderNum) VALUES (#{id}, #{orderNum})")
    int insertOrderAllot(@Param("id") String id, @Param("orderNum") String orderNum);

    default String selectAllotMerchandiser(@Param("orderNum") String orderNum) {
        List<OrderAllot> l = SqlHelper.execute(
                OrderAllot.class,
                b -> b.selectList(Wrappers.<OrderAllot>lambdaQuery().eq(OrderAllot::getOrderNum, orderNum)));
        return l.isEmpty() ? null : l.get(0).getMerchandiser();
    }

    @Insert(
            """
            INSERT INTO PDC_DelayApplyLine (LineId, HeadId, PoProductLineId)
            VALUES (#{lineId}, #{headId}, #{poProductLineId})
            """)
    int insertDelayApplyLine(
            @Param("lineId") String lineId,
            @Param("headId") String headId,
            @Param("poProductLineId") String poProductLineId);

    // ===== HqRtDoubleCapacityE2ETest =====

    @Delete(
            "DELETE FROM PLN_ItemPoVd WHERE VdId IN (SELECT Id FROM VD_Vendor WHERE VdShortName LIKE CONCAT(#{prefix}, '%'))")
    int deleteCapacityPlansByVendorPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM Warn_Developmentprs WHERE Id LIKE CONCAT(#{prefix}, '%') OR DsId LIKE CONCAT(#{prefix}, '%')")
    int deleteDevelopmentprsByPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO VD_Vendor (Id, VdShortName, DayCapacityAvg, DayCapacityAvgUpRatio, IsEnabled, CreateDate)
            VALUES (#{id}, #{shortName}, #{dayAvg}, #{upRatio}, 1, NOW())
            """)
    int insertCapacityVendor(
            @Param("id") String id,
            @Param("shortName") String shortName,
            @Param("dayAvg") double dayAvg,
            @Param("upRatio") double upRatio);

    @Insert(
            """
            INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, AuditStatus, CreateDate, ReqStorageDateMax)
            VALUES (#{headId}, #{orderNum}, 1, 3, #{createDate}, #{reqStorageDate})
            """)
    int insertHqRtPoHeader(
            @Param("headId") String headId,
            @Param("orderNum") String orderNum,
            @Param("createDate") LocalDateTime createDate,
            @Param("reqStorageDate") LocalDateTime reqStorageDate);

    @Insert(
            """
            INSERT INTO PO_ProductLine (LineId, HeadId, PoStatus, Qty_Total, StorageQty, ReqStorageDate, NewReqStorageDate, CreateDate)
            VALUES (#{lineId}, #{headId}, '正常', #{qtyTotal}, #{storageQty}, #{reqStorageDate}, #{reqStorageDate}, NOW())
            """)
    int insertHqRtPoLine(
            @Param("lineId") String lineId,
            @Param("headId") String headId,
            @Param("qtyTotal") double qtyTotal,
            @Param("storageQty") double storageQty,
            @Param("reqStorageDate") LocalDateTime reqStorageDate);

    default Map<String, Object> selectHqRtStatus(@Param("lineId") String lineId) {
        List<Map<String, Object>> rows = SqlRunner.db()
                .selectList(
                        "SELECT HqRtScheduleStatus, HqRtExceptionBeginDate FROM PO_ProductLine WHERE LineId = {0}",
                        lineId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Insert("INSERT INTO Warn_Developmentprs (Id, DsId, CreateDate) VALUES (#{id}, #{dsId}, NOW())")
    int insertDevelopmentprs(@Param("id") String id, @Param("dsId") String dsId);

    default Map<String, Object> selectDevelopmentprs(@Param("id") String id) {
        List<Map<String, Object>> rows = SqlRunner.db()
                .selectList("SELECT DoubleSampleDubVdId, AllotUser FROM Warn_Developmentprs WHERE Id = {0}", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    default long countDevelopmentprs(@Param("id") String id) {
        return SqlRunner.db().selectCount("SELECT COUNT(*) FROM Warn_Developmentprs WHERE Id = {0}", id);
    }

    @Insert("INSERT INTO PDC_OrderAllot (Id, OrderNum, VdId, CreateDate) VALUES (#{id}, #{orderNum}, #{vdId}, NOW())")
    int insertOrderAllotWithVd(@Param("id") String id, @Param("orderNum") String orderNum, @Param("vdId") String vdId);

    @Insert(
            "INSERT INTO PLN_ItemPoVd (Id, VdId, PlanDate, MthCapacityQty, CreateDate) VALUES (#{id}, #{vdId}, #{planDate}, #{qty}, NOW())")
    int insertItemPoVd(
            @Param("id") String id,
            @Param("vdId") String vdId,
            @Param("planDate") LocalDate planDate,
            @Param("qty") int qty);

    @Delete("DELETE FROM PDC_OrderAllot WHERE OrderNum LIKE CONCAT(#{prefix}, '%')")
    int deleteOrderAllotsByOrderNumPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PO_ProductLine WHERE HeadId LIKE CONCAT(#{prefix}, '%')")
    int deletePoLinesByHeadIdPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM VD_Vendor WHERE VdShortName LIKE CONCAT(#{prefix}, '%')")
    int deleteVendorsByShortNamePrefix(@Param("prefix") String prefix);

    // ===== VdPortalScopeE2ETest =====

    @Delete(
            "DELETE FROM PDC_ReserveStorageHeader WHERE OrderNum LIKE CONCAT(#{prefix}, '%') OR RelOrderNum LIKE CONCAT(#{prefix}, '%')")
    int deleteReserveStoragesByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM PDC_DelayApplyHeader WHERE OrderNum LIKE CONCAT(#{prefix}, '%') OR RelOrderNum LIKE CONCAT(#{prefix}, '%')")
    int deleteDelayHeadersByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM PDC_MarkupApplyLine WHERE HeadId IN (SELECT HeadId FROM PDC_MarkupApplyHeader WHERE PoProductLineId LIKE CONCAT(#{prefix}, '%') OR PoProductLineId IN (SELECT LineId FROM PO_ProductLine WHERE HeadId LIKE CONCAT(#{prefix}, '%')))")
    int deleteMarkupLinesByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM PDC_MarkupApplyHeader WHERE PoProductLineId LIKE CONCAT(#{prefix}, '%') OR PoProductLineId IN (SELECT LineId FROM PO_ProductLine WHERE HeadId LIKE CONCAT(#{prefix}, '%'))")
    int deleteMarkupHeadersByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM MTR_TakeMtrLine WHERE HeadId IN (SELECT HeadId FROM MTR_TakeMtrHeader WHERE VdId LIKE CONCAT(#{prefix}, '%') OR ItemSpu LIKE CONCAT(#{prefix}, '%'))")
    int deleteTakeMtrLinesByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM MTR_TakeMtrHeader WHERE VdId LIKE CONCAT(#{prefix}, '%') OR ItemSpu LIKE CONCAT(#{prefix}, '%')")
    int deleteTakeMtrHeadersByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM MTR_OddMtrInLine WHERE HeadId IN (SELECT HeadId FROM MTR_OddMtrInHeader WHERE VdId LIKE CONCAT(#{prefix}, '%') OR OrderNum LIKE CONCAT(#{prefix}, '%'))")
    int deleteOddMtrInLinesByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM MTR_OddMtrInHeader WHERE VdId LIKE CONCAT(#{prefix}, '%') OR OrderNum LIKE CONCAT(#{prefix}, '%')")
    int deleteOddMtrInHeadersByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM PDC_Exception WHERE PoProductLineId LIKE CONCAT(#{prefix}, '%') OR PoProductLineId IN (SELECT LineId FROM PO_ProductLine WHERE HeadId LIKE CONCAT(#{prefix}, '%'))")
    int deleteExceptionsByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM PDC_ApplyStorageDate WHERE PoProductLineId LIKE CONCAT(#{prefix}, '%') OR PoProductLineId IN (SELECT LineId FROM PO_ProductLine WHERE HeadId LIKE CONCAT(#{prefix}, '%'))")
    int deleteApplyStorageDatesByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM PDC_ApplyPoCloseDate WHERE PoProductHeadId LIKE CONCAT(#{prefix}, '%') OR PoProductHeadId IN (SELECT HeadId FROM PO_ProductHeader WHERE OrderNum LIKE CONCAT(#{prefix}, '%'))")
    int deleteApplyPoCloseDatesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM VD_InvoiceInfo WHERE Id LIKE CONCAT(#{prefix}, '%') OR VdId LIKE CONCAT(#{prefix}, '%')")
    int deleteInvoiceInfosByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM VD_MtrVdReview WHERE Id LIKE CONCAT(#{prefix}, '%') OR VdId LIKE CONCAT(#{prefix}, '%')")
    int deleteMtrVdReviewsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM FNC_AccountLine WHERE OrderNum LIKE CONCAT(#{prefix}, '%')")
    int deleteAccountLinesByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM PDC_DelayApplyLine WHERE HeadId LIKE CONCAT(#{prefix}, '%') OR PoProductLineId LIKE CONCAT(#{prefix}, '%')")
    int deleteDelayLinesByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM DS_SampleCut WHERE SampleOrderId LIKE CONCAT(#{prefix}, '%') OR Id LIKE CONCAT(#{prefix}, '%')")
    int deleteSampleCutsByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM DS_SamplePaper WHERE SampleOrderId LIKE CONCAT(#{prefix}, '%') OR Id LIKE CONCAT(#{prefix}, '%')")
    int deleteSamplePapersByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM DS_SampleSecProcess WHERE SampleOrderId LIKE CONCAT(#{prefix}, '%') OR Id LIKE CONCAT(#{prefix}, '%')")
    int deleteSampleSecProcessesByPrefix(@Param("prefix") String prefix);

    @Delete(
            "DELETE FROM DS_SampleTailor WHERE SampleOrderId LIKE CONCAT(#{prefix}, '%') OR Id LIKE CONCAT(#{prefix}, '%')")
    int deleteSampleTailorsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_SampleOrder WHERE Id LIKE CONCAT(#{prefix}, '%') OR OrderNum LIKE CONCAT(#{prefix}, '%')")
    int deleteSampleOrdersByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_Design WHERE Id LIKE CONCAT(#{prefix}, '%') OR DesignCode LIKE CONCAT(#{prefix}, '%')")
    int deleteDesignsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_ItemSkc WHERE Id LIKE CONCAT(#{prefix}, '%') OR ItemSkc LIKE CONCAT(#{prefix}, '%')")
    int deleteItemSkcsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM BASE_Color WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteColorsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM VD_Vendor WHERE Id LIKE CONCAT(#{prefix}, '%') OR VdShortName LIKE CONCAT(#{prefix}, '%')")
    int deleteVendorsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_Warehouse WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteWarehousesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_MaterielCode WHERE Id LIKE CONCAT(#{prefix}, '%') OR ItemCode LIKE CONCAT(#{prefix}, '%')")
    int deleteMaterielCodesByPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO VD_Vendor (Id, VdShortName, VdName, VdCategory, IsEnabled)
            VALUES (#{id}, #{shortName}, #{name}, #{category}, 1)
            """)
    int insertVendor(
            @Param("id") String id,
            @Param("shortName") String shortName,
            @Param("name") String name,
            @Param("category") String category);

    // ===== 供 VdPortalScopeE2ETest 直接断言用的查询 =====

    default long countReserveStorageByRelOrderNum(@Param("orderNum") String orderNum) {
        Long c = SqlHelper.execute(
                ReserveStorageHeader.class,
                b -> b.selectCount(Wrappers.<ReserveStorageHeader>lambdaQuery()
                        .eq(ReserveStorageHeader::getRelOrderNum, orderNum)));
        return c == null ? 0L : c;
    }

    default long countDelayByRelOrderNum(@Param("orderNum") String orderNum) {
        Long c = SqlHelper.execute(
                DelayApplyHeader.class,
                b -> b.selectCount(
                        Wrappers.<DelayApplyHeader>lambdaQuery().eq(DelayApplyHeader::getRelOrderNum, orderNum)));
        return c == null ? 0L : c;
    }

    default long countMarkupByLineId(@Param("lineId") String lineId) {
        Long c = SqlHelper.execute(
                MarkupApplyHeader.class,
                b -> b.selectCount(
                        Wrappers.<MarkupApplyHeader>lambdaQuery().eq(MarkupApplyHeader::getPoProductLineId, lineId)));
        return c == null ? 0L : c;
    }

    default long countTakeMtrByVd(@Param("vdId") String vdId) {
        return SqlRunner.db().selectCount("SELECT COUNT(*) FROM MTR_TakeMtrHeader WHERE VdId = {0}", vdId);
    }

    default long countOddMtrInByVd(@Param("vdId") String vdId) {
        return SqlRunner.db().selectCount("SELECT COUNT(*) FROM MTR_OddMtrInHeader WHERE VdId = {0}", vdId);
    }

    default long countExceptionByLineId(@Param("lineId") String lineId) {
        Long c = SqlHelper.execute(
                Exception.class,
                b -> b.selectCount(Wrappers.<Exception>lambdaQuery().eq(Exception::getPoProductLineId, lineId)));
        return c == null ? 0L : c;
    }

    default long countApplyStorageDateByLineId(@Param("lineId") String lineId) {
        Long c = SqlHelper.execute(
                ApplyStorageDate.class,
                b -> b.selectCount(
                        Wrappers.<ApplyStorageDate>lambdaQuery().eq(ApplyStorageDate::getPoProductLineId, lineId)));
        return c == null ? 0L : c;
    }

    default long countApplyPoCloseDateByHead(@Param("headId") String headId) {
        Long c = SqlHelper.execute(
                ApplyPoCloseDate.class,
                b -> b.selectCount(
                        Wrappers.<ApplyPoCloseDate>lambdaQuery().eq(ApplyPoCloseDate::getPoProductHeadId, headId)));
        return c == null ? 0L : c;
    }

    default long countInvoiceInfoByVd(@Param("vdId") String vdId) {
        return SqlRunner.db().selectCount("SELECT COUNT(*) FROM VD_InvoiceInfo WHERE VdId = {0}", vdId);
    }

    default Integer selectMtrVdReviewAuditStatus(@Param("id") String id) {
        List<Map<String, Object>> rows =
                SqlRunner.db().selectList("SELECT AuditStatus FROM VD_MtrVdReview WHERE Id = {0}", id);
        if (rows.isEmpty() || rows.get(0).get("AuditStatus") == null) {
            return null;
        }
        Object v = rows.get(0).get("AuditStatus");
        return v instanceof Number n ? n.intValue() : Integer.valueOf(String.valueOf(v));
    }

    default String selectReserveStorageVdId(@Param("headId") String headId) {
        List<Map<String, Object>> rows =
                SqlRunner.db().selectList("SELECT VdId FROM PDC_ReserveStorageHeader WHERE HeadId = {0}", headId);
        return rows.isEmpty() ? null : (String) rows.get(0).get("VdId");
    }

    @Update("UPDATE VD_MtrVdReview SET AuditStatus = 3 WHERE Id = #{id}")
    int approveMtrVdReview(@Param("id") String id);
}
