package com.easywing.platform.scm.production.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 需检测物料-送检清单查询（原系统 `PDC/MtrOutCheck/Reg_Data` 的 SQL 逻辑移植）
 * <p>
 * 数据来源与推导链（不含 PDC_MtrOutCheck 主表，它仅作为“是否已登记”的左连接标记）：
 * <pre>
 * PO_ProductHeader + PO_ProductLine  采购制单明细
 *   → DS_ItemSkc / BASE_Color        商品与颜色
 *   → FNC_CostAccountHeader/Line     成本核算明细（优先价/用量）
 *   → DS_DevBomHeader/DS_DevBomLine  开发 BOM（成本缺失时回退）
 *   → DS_BomMtrOutCheck              技术属性标记 IsNeedCheck（是否需要检测）
 *   → PDC_MtrOutCheck (LEFT JOIN)    已登记的外检记录（判定“待新建/已新建”）
 *   → V_MTR_MtrInfo                  物料综合信息（过滤 IsNeedOutCheck=1）
 * </pre>
 * 单价优先级：成本核算 NewUnitPrice > UnitPrice > 物料当前价；
 * 用量优先级：成本核算 NewUnitQty > UnitQty > BOM NewUseNum > ItemUseNum > UseNum。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface MtrOutCheckRegMapper {

    /**
     * 待送检清单（分页由调用方用 LIMIT/OFFSET 控制）。
     *
     * @param poBeginDate  下单日期起（可空）
     * @param poEndDate    下单日期止（可空）
     * @param keyword      制单号/款号模糊（可空）
     * @param onlyUnchecked true=仅未登记（moc.Id IS NULL）
     */
    @Select("""
            <script>
            SELECT
                t.OrderNum,
                t.OrderCategory,
                t.OrderStatus,
                t.OrderStatusText,
                t.ItemSpu,
                t.ItemSkc,
                t.ColorFullName,
                t.VdId,
                t.VdShortName,
                t.PoQty,
                t.ItemCode,
                t.MtrVdShortName,
                t.VdMtrCode,
                t.VdColorCode,
                t.VdMtrStandard,
                t._MtrCategory        AS mtrCategory,
                t.UnitPrice,
                t.UnitQty,
                t.DataSource,
                t.CreateStatus,
                t.IsNeedCheckText,
                t.ToCheckStatus,
                t.ToCheckUser,
                t.ToCheckDate,
                t.ReceiveDate,
                t.RptNum,
                t.CheckEnt,
                t.IngredientResult,
                t.PhResult,
                t.HchoResult,
                t.mocId              AS mocId
            FROM (
                SELECT
                    a.OrderNum, a.OrderCategory, a.OrderStatus, a.OrderStatusText,
                    a.ItemSpu, a.ItemSkc, a.ColorFullName,
                    a.VdId, a.VdShortName, a.PoQty,
                    mtr.ItemCode, mtr.MtrVdShortName, mtr.VdMtrCode,
                    mtr.VdColorCode, mtr.VdMtrStandard,
                    COALESCE(a.MtrType, dbom._MtrCatagory) AS _MtrCategory,
                    COALESCE(a._UnitPrice, mtr.ItemPrice)  AS UnitPrice,
                    COALESCE(a._UnitQty, dbom._UseNum)     AS UnitQty,
                    CASE WHEN a.CalLineId IS NOT NULL THEN '成本'
                         WHEN dbom.DsId1 IS NOT NULL THEN 'BOM'
                         ELSE '' END                      AS DataSource,
                    CASE WHEN moc.Id IS NULL THEN '待新建' ELSE '已新建' END AS CreateStatus,
                    CASE WHEN noc.IsNeedCheck = 1 THEN '是' ELSE '否' END    AS IsNeedCheckText,
                    moc.Id           AS mocId,
                    moc.ToCheckStatus, moc.ToCheckUser, moc.ToCheckDate,
                    moc.ReceiveDate, moc.RptNum, moc.CheckEnt,
                    moc.IngredientResult, moc.PhResult, moc.HchoResult
                FROM (
                    SELECT
                        ph.OrgId AS _OrgId,
                        ph.OrganizationId AS _OrganizationId,
                        ph.DsId AS DsId0,
                        skc.ColorId AS ColorId0,
                        ph.OrderNum, ph.OrderCategory, ph.OrderStatus,
                        CASE ph.OrderStatus
                             WHEN 0 THEN '待分配'
                             WHEN 1 THEN '生产中'
                             WHEN 2 THEN '完成'
                             WHEN 3 THEN '取消'
                             ELSE NULL END AS OrderStatusText,
                        skc.ItemSpu, skc.ItemSkc,
                        CONCAT(bc.Name, '(', bc.Code, ')') AS ColorFullName,
                        vd.Id AS VdId, vd.VdShortName,
                        cal.LineId AS CalLineId, cal.VdMtrId AS VdMtrId0,
                        cal.MtrType,
                        COALESCE(cal.NewUnitPrice, cal.UnitPrice) AS _UnitPrice,
                        COALESCE(cal.NewUnitQty, cal.UnitQty)     AS _UnitQty,
                        pl.Qty_Total AS PoQty
                    FROM PO_ProductHeader ph
                    JOIN PO_ProductLine pl ON ph.HeadId = pl.HeadId
                         AND (#{poBeginDate} IS NULL OR ph.CreateDate &gt;= #{poBeginDate})
                         AND (#{poEndDate} IS NULL OR ph.CreateDate &lt; #{poEndDate})
                    JOIN DS_ItemSkc skc ON skc.Id = pl.ItemSkcId
                    JOIN BASE_Color bc ON bc.Id = skc.ColorId
                    LEFT JOIN FNC_CostAccountHeader cah ON cah.BillNo = ph.OrderNum
                         AND cah.SkcCode = skc.ItemSkc
                         AND cah.AuditStatus NOT IN (0, 2)
                    LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
                    LEFT JOIN VD_Vendor vd ON vd.Id = oa.VdId
                    LEFT JOIN FNC_CostAccountLine cal ON cal.HeadId = cah.HeadId
                         AND (cal.MtrType = '主面料'
                              OR cal.MtrType LIKE '里料%'
                              OR cal.MtrType LIKE '配料%')
                ) a
                LEFT JOIN (
                    SELECT dbl.LineId AS DevBomLineId0,
                           dbh.DsId AS DsId1,
                           dbh.ColorId AS ColorId1,
                           dbl.VdMtrId AS VdMtrId1,
                           dbl.MtrCatagory AS _MtrCatagory,
                           COALESCE(dbl.NewUseNum, dbl.ItemUseNum, dbl.UseNum) AS _UseNum
                    FROM DS_DevBomHeader dbh
                    JOIN DS_DevBomLine dbl ON dbh.HeadId = dbl.HeadId
                         AND (dbh.BomStatus = '大货' OR dbh.AuditStatus NOT IN (0, 2))
                         AND dbh.Category = '齐色样'
                         AND dbl.IsEnabled = 0
                         AND (dbl.MtrCatagory = '主面料'
                              OR dbl.MtrCatagory LIKE '里料%'
                              OR dbl.MtrCatagory LIKE '配料%')
                ) dbom ON a.CalLineId IS NULL
                     AND a.DsId0 = dbom.DsId1
                     AND a.ColorId0 = dbom.ColorId1
                LEFT JOIN DS_BomMtrOutCheck noc ON noc.DsId = a.DsId0
                     AND noc.ColorId = a.ColorId0
                     AND noc.VdMtrId = COALESCE(a.VdMtrId0, dbom.VdMtrId1)
                LEFT JOIN PDC_MtrOutCheck moc ON moc.DsId = a.DsId0
                     AND moc.ColorId = a.ColorId0
                     AND moc.RelOrderNum = a.OrderNum
                     AND moc.VdMtrId = COALESCE(a.VdMtrId0, dbom.VdMtrId1)
                JOIN V_MTR_MtrInfo mtr
                     ON mtr.VdMtrId = COALESCE(a.VdMtrId0, dbom.VdMtrId1)
                     AND mtr.IsNeedOutCheck = 1
            ) t
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (t.OrderNum LIKE CONCAT('%', #{keyword}, '%')
                         OR t.ItemSkc LIKE CONCAT('%', #{keyword}, '%'))
                </if>
                <if test="onlyUnchecked">
                    AND t.mocId IS NULL
                </if>
            </where>
            ORDER BY t.OrderNum DESC, t.ItemSkc
            LIMIT #{limit} OFFSET #{offset}
            </script>
            """)
    List<Map<String, Object>> selectRegList(@Param("poBeginDate") String poBeginDate,
                                            @Param("poEndDate") String poEndDate,
                                            @Param("keyword") String keyword,
                                            @Param("onlyUnchecked") boolean onlyUnchecked,
                                            @Param("limit") int limit,
                                            @Param("offset") int offset);

    /** 待送检清单总数（与列表同条件） */
    @Select("""
            <script>
            SELECT COUNT(*) FROM (
                SELECT a.OrderNum, a.DsId0, a.ColorId0,
                       COALESCE(a.VdMtrId0, dbom.VdMtrId1) AS vdMtrId, moc.Id AS mocId
                FROM (
                    SELECT ph.DsId AS DsId0, skc.ColorId AS ColorId0, ph.OrderNum,
                           cal.VdMtrId AS VdMtrId0, cal.LineId AS CalLineId
                    FROM PO_ProductHeader ph
                    JOIN PO_ProductLine pl ON ph.HeadId = pl.HeadId
                         AND (#{poBeginDate} IS NULL OR ph.CreateDate &gt;= #{poBeginDate})
                         AND (#{poEndDate} IS NULL OR ph.CreateDate &lt; #{poEndDate})
                    JOIN DS_ItemSkc skc ON skc.Id = pl.ItemSkcId
                    LEFT JOIN FNC_CostAccountHeader cah ON cah.BillNo = ph.OrderNum
                         AND cah.SkcCode = skc.ItemSkc
                         AND cah.AuditStatus NOT IN (0, 2)
                    LEFT JOIN FNC_CostAccountLine cal ON cal.HeadId = cah.HeadId
                         AND (cal.MtrType = '主面料' OR cal.MtrType LIKE '里料%' OR cal.MtrType LIKE '配料%')
                ) a
                LEFT JOIN (
                    SELECT dbh.DsId AS DsId1, dbh.ColorId AS ColorId1, dbl.VdMtrId AS VdMtrId1
                    FROM DS_DevBomHeader dbh
                    JOIN DS_DevBomLine dbl ON dbh.HeadId = dbl.HeadId
                         AND (dbh.BomStatus = '大货' OR dbh.AuditStatus NOT IN (0, 2))
                         AND dbh.Category = '齐色样'
                         AND dbl.IsEnabled = 0
                         AND (dbl.MtrCatagory = '主面料' OR dbl.MtrCatagory LIKE '里料%' OR dbl.MtrCatagory LIKE '配料%')
                ) dbom ON a.CalLineId IS NULL AND a.DsId0 = dbom.DsId1 AND a.ColorId0 = dbom.ColorId1
                LEFT JOIN PDC_MtrOutCheck moc ON moc.DsId = a.DsId0
                     AND moc.ColorId = a.ColorId0
                     AND moc.RelOrderNum = a.OrderNum
                     AND moc.VdMtrId = COALESCE(a.VdMtrId0, dbom.VdMtrId1)
                JOIN V_MTR_MtrInfo mtr ON mtr.VdMtrId = COALESCE(a.VdMtrId0, dbom.VdMtrId1)
                     AND mtr.IsNeedOutCheck = 1
                <if test="keyword != null and keyword != ''">
                    WHERE (a.OrderNum LIKE CONCAT('%', #{keyword}, '%'))
                </if>
                <if test="onlyUnchecked">
                    AND moc.Id IS NULL
                </if>
            ) x
            </script>
            """)
    long countReg(@Param("poBeginDate") String poBeginDate,
                  @Param("poEndDate") String poEndDate,
                  @Param("keyword") String keyword,
                  @Param("onlyUnchecked") boolean onlyUnchecked);
}
