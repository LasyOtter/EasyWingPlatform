package com.easywing.platform.scm.purchase.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * E2E 测试夹具专用 Mapper。
 * <p>测试中建数据/清理/断言查询统一走 MyBatis-Plus 注解 SQL，
 * 保持 SQL 条件、参数与列名不变；仅 surrogate 主键回读用 {@code MAX(Id)} 按名称匹配（与原语义一致）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface PurchaseTestFixtureMapper {

    // ==================== 清理（DELETE，按测试前缀 LIKE） ====================

    @Delete("DELETE FROM MTR_Inventory WHERE MtrCodeId LIKE #{prefix}")
    void deleteMtrInventoryByCodePrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_Warehouse WHERE Id LIKE #{prefix}")
    void deleteMtrWarehouseByIdPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PO_ApplyMaterielLine WHERE HeadId LIKE #{prefix}")
    void deleteApplyMaterielLineByHeadPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PO_ApplyMaterielHeader WHERE HeadId LIKE #{prefix}")
    void deleteApplyMaterielHeaderByHeadPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PO_MaterielHeader WHERE HeadId LIKE #{prefix}")
    void deleteMaterielHeaderByHeadPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_VdMateriel WHERE Id LIKE #{prefix}")
    void deleteVdMaterielByIdPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM VD_Vendor WHERE Id LIKE #{prefix}")
    void deleteVendorByIdPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_MaterielCode WHERE Id LIKE #{prefix}")
    void deleteMaterielCodeByIdPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM MTR_Materiel WHERE Id LIKE #{prefix}")
    void deleteMaterielByIdPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PDC_OrderAllot WHERE OrderNum LIKE #{prefix}")
    void deleteOrderAllotByOrderPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM FNC_CostAccountHeader WHERE BillNo LIKE #{prefix}")
    void deleteCostAccountHeaderByBillPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PO_ProductLine WHERE LineId LIKE #{prefix}")
    void deleteProductLineByLinePrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM PO_ProductHeader WHERE HeadId LIKE #{prefix}")
    void deleteProductHeaderByHeadPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_ItemSkc WHERE Id LIKE #{prefix}")
    void deleteItemSkcByIdPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM BASE_Color WHERE Id LIKE #{prefix}")
    void deleteColorByIdPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM SYS_Config WHERE ParaCode = 'PO_PRODUCT_COM' AND Remark LIKE #{prefix}")
    void deletePriceTimesConfig(@Param("prefix") String prefix);

    @Delete("DELETE FROM VD_Vendor WHERE VdCodeOld LIKE #{prefix}")
    void deleteVendorByVdCodePrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM BASE_Region WHERE region_name LIKE #{prefix}")
    void deleteRegionByNamePrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM BASE_ComDataHeader WHERE Code LIKE #{prefix}")
    void deleteComDataHeaderByCodePrefix(@Param("prefix") String prefix);

    // ==================== ApplyMaterielPrintDataE2ETest 夹具 ====================

    @Insert(
            """
            INSERT INTO MTR_Materiel (Id, IsEnabled, MtrCode, MtrName, MtrUnit, MtrStandard, MtrWidth, CheckStatus, CreateBy, CreateDate)
            VALUES (#{mtrId}, 1, 'MTR-PRINT-001', '打印测试面料', '米', '150D', 150, '免检', 'tester', NOW())
            """)
    void insertMtrMateriel(@Param("mtrId") String mtrId);

    @Insert(
            """
            INSERT INTO MTR_MaterielCode (Id, MtrId, ColorId, ItemName, IsEnabled, CreateBy, CreateDate, DefaultVdMtrId, ItemCode)
            VALUES (#{codeId}, #{mtrId}, #{colorId}, '黑色', 1, 'tester', NOW(), #{vdMtrId}, 'MC-PRINT-001')
            """)
    void insertMtrMaterielCode(
            @Param("codeId") String codeId,
            @Param("mtrId") String mtrId,
            @Param("colorId") String colorId,
            @Param("vdMtrId") String vdMtrId);

    @Insert(
            """
            INSERT INTO MTR_VdMateriel (Id, VdId, VdColorCode, MtrStandard, IsEnabled, CreateBy, CreateDate)
            VALUES (#{vdMtrId}, #{vdId}, 'VD-BLK', '150D', 1, 'tester', NOW())
            """)
    void insertMtrVdMateriel(@Param("vdMtrId") String vdMtrId, @Param("vdId") String vdId);

    @Insert(
            """
            INSERT INTO VD_Vendor (Id, IsEnabled, VdName, VdShortName, VdCategory, CreateBy, CreateDate)
            VALUES (#{vdId}, 1, '打印测试供应商全称', '打印测试供应商', '面料', 'tester', NOW())
            """)
    void insertVendorForApplyPrint(@Param("vdId") String vdId);

    @Insert(
            """
            INSERT INTO PO_MaterielHeader (HeadId, OrderNum, VdId, CreateBy, CreateDate)
            VALUES (#{poHeadId}, 'PO-PRINT-001', #{vdId}, 'tester', NOW())
            """)
    void insertMaterielHeaderForApplyPrint(@Param("poHeadId") String poHeadId, @Param("vdId") String vdId);

    @Insert(
            """
            INSERT INTO PO_ApplyMaterielHeader (HeadId, OrderNum, OrderCatagory, DesignYear, DesignSeason, Designer, CreateBy, CreateDate)
            VALUES (#{headId}, 'REQ-PRINT-001', '面料申购', 2026, '春', '测试设计师', 'tester', NOW())
            """)
    void insertApplyMaterielHeaderForPrint(@Param("headId") String headId);

    @Insert(
            """
            INSERT INTO PO_ApplyMaterielLine
              (LineId, HeadId, PoMaterielId, MtrCodeId, OrderNum, DesignCode, IsUrgent, ReqQty, UnitPrice, PurchaseQty, ReqStorageDate, CreateBy, CreateDate)
            VALUES (#{lineId}, #{headId}, #{poHeadId}, #{codeId}, '', 'D-PRINT-001', 1, 100, 12.5, 8, DATE_ADD(NOW(), INTERVAL 7 DAY), 'tester', NOW())
            """)
    void insertApplyMaterielLineForPrint(
            @Param("lineId") String lineId,
            @Param("headId") String headId,
            @Param("poHeadId") String poHeadId,
            @Param("codeId") String codeId);

    @Insert(
            """
            INSERT INTO MTR_Warehouse (Id, IsEnabled, WarehouseName, CreateBy, CreateDate)
            VALUES (#{warehouseId}, 1, #{warehouseName}, 'tester', NOW())
            """)
    void insertWarehouse(@Param("warehouseId") String warehouseId, @Param("warehouseName") String warehouseName);

    @Insert(
            """
            INSERT INTO MTR_Inventory (Id, WarehouseLocationId, MtrCodeId, Quantity, CreateBy, CreateDate)
            VALUES (#{id}, #{warehouseId}, #{codeId}, #{quantity}, 'tester', NOW())
            """)
    void insertMtrInventory(
            @Param("id") String id,
            @Param("warehouseId") String warehouseId,
            @Param("codeId") String codeId,
            @Param("quantity") int quantity);

    // ==================== PoContractPrintE2ETest 夹具 ====================

    @Insert(
            """
            INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, AuditStatus, OrderCategory, CreateDate)
            VALUES (#{headId}, #{orderNum}, 1, 3, '首单', NOW())
            """)
    void insertProductHeader(@Param("headId") String headId, @Param("orderNum") String orderNum);

    @Insert(
            """
            INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, AuditStatus, CreateDate)
            VALUES (#{headId}, #{orderNum}, 1, 3, NOW())
            """)
    void insertProductHeaderNoCategory(@Param("headId") String headId, @Param("orderNum") String orderNum);

    @Insert(
            """
            INSERT INTO DS_ItemSkc (Id, ItemSkc, ItemSpu, ColorId, CreateDate)
            VALUES (#{skcId}, #{skcCode}, #{skcCode}, #{colorId}, NOW())
            """)
    void insertItemSkc(
            @Param("skcId") String skcId, @Param("skcCode") String skcCode, @Param("colorId") String colorId);

    @Insert(
            """
            INSERT INTO PO_ProductLine (LineId, HeadId, ItemSkcId, PoStatus, Qty_M, Qty_L, Qty_Total, ReqStorageDate)
            VALUES (#{lineId}, #{headId}, #{skcId}, '正常', #{qtyM}, #{qtyL}, #{qtyTotal}, NOW())
            """)
    void insertProductLine(
            @Param("lineId") String lineId,
            @Param("headId") String headId,
            @Param("skcId") String skcId,
            @Param("qtyM") double qtyM,
            @Param("qtyL") double qtyL,
            @Param("qtyTotal") double qtyTotal);

    @Insert(
            """
            INSERT INTO PO_ProductLine (LineId, HeadId, PoStatus, Qty_Total, ReqStorageDate)
            VALUES (#{lineId}, #{headId}, '正常', 5, NOW())
            """)
    void insertProductLineNoSkc(@Param("lineId") String lineId, @Param("headId") String headId);

    @Insert(
            """
            INSERT INTO FNC_CostAccountHeader (HeadId, BillNo, SkcCode, NewCost, IsContainTax, CreateDate)
            VALUES (#{headId}, #{billNo}, #{skcCode}, #{newCost}, 1, NOW())
            """)
    void insertCostAccountHeader(
            @Param("headId") String headId,
            @Param("billNo") String billNo,
            @Param("skcCode") String skcCode,
            @Param("newCost") double newCost);

    @Insert(
            """
            INSERT INTO VD_Vendor (Id, VdName, FncVdName, VdShortName, Addr, IsEnabled, CreateDate)
            VALUES (#{vdId}, #{vdName}, #{fncVdName}, #{vdShortName}, #{addr}, 1, NOW())
            """)
    void insertVendorForContract(
            @Param("vdId") String vdId,
            @Param("vdName") String vdName,
            @Param("fncVdName") String fncVdName,
            @Param("vdShortName") String vdShortName,
            @Param("addr") String addr);

    @Insert(
            """
            INSERT INTO PDC_OrderAllot (Id, OrderNum, VdId, AuditStatus, VdConfirmDateFirst, CreateDate)
            VALUES (#{id}, #{orderNum}, #{vdId}, 3, NOW(), NOW())
            """)
    void insertOrderAllot(@Param("id") String id, @Param("orderNum") String orderNum, @Param("vdId") String vdId);

    @Insert(
            """
            INSERT INTO SYS_Config (ParaCode, ParaValue2, Remark) VALUES ('PO_PRODUCT_COM', '1.5', #{remark})
            """)
    void insertPriceTimesConfig(@Param("remark") String remark);

    @Insert("INSERT INTO BASE_Color (Id, Name, Code) VALUES (#{id}, #{name}, #{code})")
    void insertColor(@Param("id") String id, @Param("name") String name, @Param("code") String code);

    // ==================== VendorMerchandiserInfoE2ETest 夹具 ====================

    @Insert(
            """
            INSERT INTO VD_Vendor (Id, VdShortName, VdCode, IsEnabled, MtrVdLevel, CreateDate)
            VALUES (#{id}, #{shortName}, #{vdCode}, 1, #{level}, NOW())
            """)
    void insertVendorForMerchandiser(
            @Param("id") String id,
            @Param("shortName") String shortName,
            @Param("vdCode") String vdCode,
            @Param("level") String level);

    @Insert(
            """
            INSERT INTO BASE_Region (region_name, parent_id, region_level) VALUES (#{name}, #{parentId}, #{level})
            """)
    void insertRegion(@Param("name") String name, @Param("parentId") String parentId, @Param("level") String level);

    /** 按名称回读最大地区 Id（原 MAX(Id) 查询，改为 Wrapper + 内存取最大） */
    default Integer selectMaxRegionIdByName(@Param("name") String name) {
        List<Map<String, Object>> rows = Db.<Map<String, Object>>listMaps(
                new QueryWrapper<Map<String, Object>>().select("Id AS Id").eq("region_name", name));
        return rows.stream()
                .map(r -> ciGet(r, "Id"))
                .filter(o -> o instanceof Number)
                .map(o -> ((Number) o).intValue())
                .max(Comparator.naturalOrder())
                .orElse(null);
    }

    /** 河北省 Id（原 LIMIT 1，改为 Wrapper + 取首条） */
    default Integer selectHebeiProvinceId() {
        List<Map<String, Object>> rows = Db.<Map<String, Object>>listMaps(new QueryWrapper<Map<String, Object>>()
                .select("Id AS Id")
                .eq("region_name", "河北省")
                .eq("parent_id", "1")
                .orderByAsc("Id"));
        return rows.isEmpty() ? null : toInt(ciGet(rows.get(0), "Id"));
    }

    /** 按省份定位石家庄市 Id（原 LIMIT 1，改为 Wrapper + 取首条） */
    default Integer selectShijiazhuangCityId(@Param("provinceId") String provinceId) {
        List<Map<String, Object>> rows = Db.<Map<String, Object>>listMaps(new QueryWrapper<Map<String, Object>>()
                .select("Id AS Id")
                .eq("region_name", "石家庄市")
                .eq("parent_id", provinceId)
                .orderByAsc("Id"));
        return rows.isEmpty() ? null : toInt(ciGet(rows.get(0), "Id"));
    }

    // ==================== VendorPageTypeE2ETest 夹具 ====================

    @Insert(
            """
            INSERT INTO BASE_ComDataHeader (HeadId, Name, Code, HeadCode, AttVal1, IsEnabled)
            VALUES (#{headId}, #{name}, #{code}, #{headCode}, #{attVal1}, 1)
            """)
    void insertComDataHeader(
            @Param("headId") String headId,
            @Param("name") String name,
            @Param("code") String code,
            @Param("headCode") String headCode,
            @Param("attVal1") String attVal1);

    @Insert(
            """
            INSERT INTO VD_Vendor (Id, VdCodeOld, VdName, VdShortName, VdType, IsEnabled)
            VALUES (#{id}, #{vdCode}, CONCAT(#{shortName}, '全称'), #{shortName}, #{vdType}, 1)
            """)
    void insertVendorForPageType(
            @Param("id") String id,
            @Param("vdCode") String vdCode,
            @Param("shortName") String shortName,
            @Param("vdType") String vdType);

    @Update("UPDATE VD_Vendor SET IsEnabled = 0 WHERE Id = #{id}")
    void disableVendor(@Param("id") String id);

    /** 仅用于断言时读取原始行（保留原断言语义，改为 Wrapper 查询实现）。 */
    default List<Map<String, Object>> selectVendorById(@Param("id") String id) {
        return Db.<Map<String, Object>>listMaps(new QueryWrapper<Map<String, Object>>().eq("Id", id));
    }

    static Object ciGet(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey() != null && e.getKey().equalsIgnoreCase(key)) {
                return e.getValue();
            }
        }
        return null;
    }

    static Integer toInt(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number n) {
            return n.intValue();
        }
        return Integer.valueOf(String.valueOf(v));
    }
}
