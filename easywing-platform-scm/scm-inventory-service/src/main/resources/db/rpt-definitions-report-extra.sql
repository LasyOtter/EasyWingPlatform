-- ============================================================
-- 报表管理域补充定义（第 1 项：5 个缺失报表）
-- 原口径来源：
--   PdcStorageOrderSumAmtController._Data     成品入库汇总（按金额）
--   PoPlanAndProductController._Data          计划与生产对比
--   PdcMarkupController._Data / VdSum_Data    加价申请明细 / 供应商汇总
--   PdcTransit1Controller.Week_Data           在途报表（周）
--   RptPoMtrController.VdMtrUse_Data          供应商物料使用查询
-- 注意：原 SQL 依赖 V_PDC_StoSumInfo / V_FNC_CostLineOfMtrVd 等视图与
--   F_VD_VendorShortName / F_BASE_ColorInfo / F_BASE_GetBrandNameById 函数，
--   原库中这些对象已不存在，以下按业务语义改为表关联重写。
-- ============================================================

-- ------------------------------------------------------------
-- 成品入库汇总（按金额） 原 /RPT/PdcStorageOrderSumAmt/Index
-- 口径：按 组织+品牌+制单号+供应商+SPU+颜色 分组，汇总入库数量与金额；
--       BillCost 为「金额/数量」的均价（原 footer 的 CptDivi）。
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_STORAGE_ORDER_SUM_AMT';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-pdc-storage-order-sum-amt', 'PDC_STORAGE_ORDER_SUM_AMT', '成品入库汇总(按金额)', 'report',
 '/RPT/PdcStorageOrderSumAmt/Index',
 'SELECT t.organizationId AS organizationId,
         t.brand AS brand,
         t.orderNum AS orderNum,
         t.vdShortName AS vdShortName,
         t.itemSpu AS itemSpu,
         t.colorName AS colorName,
         t.colorCode AS colorCode,
         t.designSeason AS designSeason,
         t.orderCategory AS orderCategory,
         SUM(t.qtyTotal) AS qtyTotal,
         ROUND(SUM(t.amount), 3) AS price,
         ROUND(SUM(t.amount) / NULLIF(SUM(t.qtyTotal), 0), 3) AS billCost
  FROM (
    SELECT ph.OrganizationId AS organizationId,
           IFNULL(ds.Band, IFNULL(ds.BrandCode, '''')) AS brand,
           ph.OrderNum AS orderNum,
           IFNULL(v.VdShortName, '''') AS vdShortName,
           sk.ItemSpu AS itemSpu,
           IFNULL(c.Name, '''') AS colorName,
           IFNULL(c.Code, '''') AS colorCode,
           IFNULL(ds.DesignSeason, '''') AS designSeason,
           IFNULL(ph.OrderCategory, '''') AS orderCategory,
           IFNULL(l.Qty_Total, 0) AS qtyTotal,
           ROUND(IFNULL(l.Qty_Total, 0) * IFNULL(pl.PoUnitPrice, 0), 3) AS amount
      FROM PDC_StorageOrderHeader h
      JOIN PDC_StorageOrderLine l ON l.HeadId = h.HeadId
      LEFT JOIN PO_ProductLine pl ON pl.LineId = l.PoProductLineId
      LEFT JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
      LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
      LEFT JOIN DS_Design ds ON ds.Id = sk.DsId
      LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
      LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
      LEFT JOIN VD_Vendor v ON v.Id = oa.VdId
     WHERE (:dateFrom IS NULL OR h.CreateDate >= :dateFrom)
       AND (:dateTo IS NULL OR h.CreateDate <= :dateTo)
       AND (:vdShortName IS NULL OR v.VdShortName LIKE :vdShortName)
       AND (:orderNum IS NULL OR ph.OrderNum LIKE :orderNum)
  ) t
  GROUP BY t.organizationId, t.brand, t.orderNum, t.vdShortName, t.itemSpu,
           t.colorName, t.colorCode, t.designSeason, t.orderCategory',
 '[{"name":"dateFrom","label":"入库开始日期","type":"date","required":false},
   {"name":"dateTo","label":"入库结束日期","type":"date","required":false},
   {"name":"vdShortName","label":"供应商简称","type":"text","required":false},
   {"name":"orderNum","label":"制单号","type":"text","required":false}]',
 '[{"prop":"organizationId","label":"业务实体ID","width":110},
   {"prop":"brand","label":"品牌","width":100},
   {"prop":"orderNum","label":"制单号","width":170},
   {"prop":"vdShortName","label":"供应商简称","width":170},
   {"prop":"itemSpu","label":"大货款号","width":150},
   {"prop":"colorName","label":"颜色","width":110},
   {"prop":"colorCode","label":"色号","width":100},
   {"prop":"designSeason","label":"季节","width":80},
   {"prop":"orderCategory","label":"订单类别","width":110},
   {"prop":"qtyTotal","label":"入库数量","width":110,"summable":true},
   {"prop":"price","label":"入库金额","width":130,"summable":true},
   {"prop":"billCost","label":"单件均价","width":110}]',
 'orderNum ASC', 1, 1,
 '原口径：按组织+品牌+制单+供应商+SPU+颜色汇总入库量与金额；原依赖视图 V_PDC_StoSumInfo 已改为表关联',
 'system', NOW());

-- ------------------------------------------------------------
-- 计划与生产对比 原 /RPT/PoPlanAndProduct/Index
-- 口径：审核通过的成品采购单，按订单类别×下单日 汇总 SKC 数与下单量，
--       分春夏秋冬四季；成本额/上新货值以万元计。
--       原系统另有「计划达成率」「本周下单」行，属页面后处理，这里输出明细行。
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PO_PLAN_AND_PRODUCT';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-po-plan-and-product', 'PO_PLAN_AND_PRODUCT', '计划与生产对比', 'report',
 '/RPT/PoPlanAndProduct/Index',
 'SELECT t.orderCategory AS orderCategory,
         t.organizationId AS organizationId,
         t.organizationName AS organizationName,
         t.remark AS remark,
         t.orderDate AS orderDate,
         SUM(CASE t.designSeason WHEN ''春'' THEN t.skcCount ELSE 0 END) AS sprSkcCount,
         SUM(CASE t.designSeason WHEN ''夏'' THEN t.skcCount ELSE 0 END) AS summSkcCount,
         SUM(CASE t.designSeason WHEN ''秋'' THEN t.skcCount ELSE 0 END) AS fallSkcCount,
         SUM(CASE t.designSeason WHEN ''冬'' THEN t.skcCount ELSE 0 END) AS winSkcCount,
         SUM(t.skcCount) AS skcCountSum,
         SUM(CASE t.designSeason WHEN ''春'' THEN t.poQty ELSE 0 END) AS sprQtyTotal,
         SUM(CASE t.designSeason WHEN ''夏'' THEN t.poQty ELSE 0 END) AS summQtyTotal,
         SUM(CASE t.designSeason WHEN ''秋'' THEN t.poQty ELSE 0 END) AS fallQtyTotal,
         SUM(CASE t.designSeason WHEN ''冬'' THEN t.poQty ELSE 0 END) AS winQtyTotal,
         SUM(t.poQty) AS qtyTotalSum,
         ROUND(SUM(t.poQty) / NULLIF(SUM(t.skcCount), 0), 0) AS cutRate,
         ROUND(SUM(CASE t.designSeason WHEN ''春'' THEN t.poCostAmt / 10000 ELSE 0 END), 2) AS sprBillCost,
         ROUND(SUM(CASE t.designSeason WHEN ''夏'' THEN t.poCostAmt / 10000 ELSE 0 END), 2) AS summBillCost,
         ROUND(SUM(CASE t.designSeason WHEN ''秋'' THEN t.poCostAmt / 10000 ELSE 0 END), 2) AS fallBillCost,
         ROUND(SUM(CASE t.designSeason WHEN ''冬'' THEN t.poCostAmt / 10000 ELSE 0 END), 2) AS winBillCost,
         ROUND(SUM(t.poCostAmt) / 10000, 2) AS billCostSum,
         ROUND(SUM(t.poCostAmt) / NULLIF(SUM(t.poQty), 0), 2) AS oneBillCost,
         ROUND(SUM(CASE t.designSeason WHEN ''春'' THEN t.newAmt / 10000 ELSE 0 END), 2) AS sprStandardPrice,
         ROUND(SUM(CASE t.designSeason WHEN ''夏'' THEN t.newAmt / 10000 ELSE 0 END), 2) AS summStandardPrice,
         ROUND(SUM(CASE t.designSeason WHEN ''秋'' THEN t.newAmt / 10000 ELSE 0 END), 2) AS fallStandardPrice,
         ROUND(SUM(CASE t.designSeason WHEN ''冬'' THEN t.newAmt / 10000 ELSE 0 END), 2) AS winStandardPrice,
         ROUND(SUM(t.newAmt) / 10000, 2) AS standardPriceSum,
         ROUND(SUM(t.newAmt) / NULLIF(SUM(t.poQty), 0), 2) AS onePrice
  FROM (
    SELECT ph.OrderCategory AS orderCategory,
           ph.OrganizationId AS organizationId,
           IFNULL(o.OrganizationName, '''') AS organizationName,
           IFNULL(ph.Remark, '''') AS remark,
           DATE_FORMAT(ph.CreateDate, ''%Y-%m-%d'') AS orderDate,
           ds.DesignSeason AS designSeason,
           COUNT(DISTINCT sk.ItemSkc) AS skcCount,
           SUM(IFNULL(pl.Qty_Total, 0)) AS poQty,
           ROUND(SUM(IFNULL(pl.Qty_Total, 0) * IFNULL(cst.NewCost, cst.BillCost)), 2) AS poCostAmt,
           ROUND(SUM(IFNULL(sk.StandardPrice, 0) * IFNULL(pl.Qty_Total, 0)), 2) AS newAmt
      FROM PO_ProductHeader ph
      JOIN DS_Design ds ON ds.Id = ph.DsId
      JOIN PO_ProductLine pl ON pl.HeadId = ph.HeadId AND pl.PoStatus = ''正常''
      LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
      LEFT JOIN FNC_CostAccountHeader cst ON cst.BillNo = ph.OrderNum AND cst.SkcCode = sk.ItemSkc
      LEFT JOIN sys_organization o ON o.OrganizationId = ph.OrganizationId
     WHERE ph.AuditStatus = 3
       AND DATE_FORMAT(ph.CreateDate, ''%Y-%m'') BETWEEN :dateFrom AND :dateTo
       AND (:organizationId IS NULL OR ph.OrganizationId = :organizationId)
     GROUP BY ph.OrderCategory, ph.OrganizationId, o.OrganizationName, ph.Remark,
              DATE_FORMAT(ph.CreateDate, ''%Y-%m-%d''), ds.DesignSeason
  ) t
  GROUP BY t.orderCategory, t.organizationId, t.organizationName, t.remark, t.orderDate',
 '[{"name":"dateFrom","label":"下单月份起(YYYY-MM)","type":"text","required":true},
   {"name":"dateTo","label":"下单月份止(YYYY-MM)","type":"text","required":true},
   {"name":"organizationId","label":"业务实体ID","type":"number","required":false}]',
 '[{"prop":"orderCategory","label":"订单类别","width":110},
   {"prop":"organizationId","label":"业务实体ID","width":110},
   {"prop":"organizationName","label":"业务实体","width":150},
   {"prop":"orderDate","label":"下单日期","width":120},
   {"prop":"remark","label":"备注","width":150},
   {"prop":"sprSkcCount","label":"春SKC数","width":100},
   {"prop":"summSkcCount","label":"夏SKC数","width":100},
   {"prop":"fallSkcCount","label":"秋SKC数","width":100},
   {"prop":"winSkcCount","label":"冬SKC数","width":100},
   {"prop":"skcCountSum","label":"SKC总数","width":100,"summable":true},
   {"prop":"sprQtyTotal","label":"春下单量","width":100},
   {"prop":"summQtyTotal","label":"夏下单量","width":100},
   {"prop":"fallQtyTotal","label":"秋下单量","width":100},
   {"prop":"winQtyTotal","label":"冬下单量","width":100},
   {"prop":"qtyTotalSum","label":"下单总量","width":110,"summable":true},
   {"prop":"cutRate","label":"SKC均量","width":100},
   {"prop":"sprBillCost","label":"春成本(万)","width":110},
   {"prop":"summBillCost","label":"夏成本(万)","width":110},
   {"prop":"fallBillCost","label":"秋成本(万)","width":110},
   {"prop":"winBillCost","label":"冬成本(万)","width":110},
   {"prop":"billCostSum","label":"成本合计(万)","width":120,"summable":true},
   {"prop":"oneBillCost","label":"单件成本(元)","width":120},
   {"prop":"sprStandardPrice","label":"春货值(万)","width":110},
   {"prop":"summStandardPrice","label":"夏货值(万)","width":110},
   {"prop":"fallStandardPrice","label":"秋货值(万)","width":110},
   {"prop":"winStandardPrice","label":"冬货值(万)","width":110},
   {"prop":"standardPriceSum","label":"货值合计(万)","width":120,"summable":true},
   {"prop":"onePrice","label":"上新均价(元)","width":120}]',
 'orderDate ASC', 1, 1,
 '原口径：审核通过成品采购单按订单类别×下单日×季节汇总；原 F_BASE_GetBrandNameById 改为 sys_organization 关联',
 'system', NOW());

-- ------------------------------------------------------------
-- 加价申请明细 原 /rpt/PdcMarkup/index
-- 口径：加价申请单行 × 采购行 × SKC；加价金额 = 单价差 × 单价用量，
--       加价总额 = 加价金额 × 采购数量，加价率 = 差价/原价×100。
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_MARKUP_DETAIL';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-pdc-markup-detail', 'PDC_MARKUP_DETAIL', '加价申请明细', 'report',
 '/rpt/PdcMarkup/index',
 'SELECT h.AuditStatus AS auditStatus,
         h.Remark AS headRemark,
         CASE ph.OrderStatus WHEN 0 THEN ''待分配'' WHEN 1 THEN ''生产中''
                             WHEN 2 THEN ''完成'' WHEN 3 THEN ''取消''
                             ELSE CAST(ph.OrderStatus AS CHAR) END AS orderStatus,
         ph.OrderNum AS orderNum,
         ph.CreateDate AS poCreateDate,
         sk.ItemSpu AS itemSpu,
         c.Name AS colorName,
         c.Code AS colorCode,
         ph.OrderCategory AS orderCategory,
         oa.ProcessCatagory AS processCatagory,
         v.VdShortName AS vdName,
         sk.StandardPrice AS standardPrice,
         IFNULL(cst.NewCost, cst.BillCost) AS billCost,
         l.OrderCatagory AS orderCatagory,
         l.OldPrice AS oldPrice,
         l.NewPrice AS newPrice,
         l.UnitQty AS unitQty,
         ROUND(ROUND(l.NewPrice - l.OldPrice, 3) * IFNULL(l.UnitQty, 1), 3) AS increaseAmt,
         ROUND(ROUND(l.NewPrice - l.OldPrice, 3) * IFNULL(l.UnitQty, 1) * IFNULL(pl.Qty_Total, 0), 3) AS increaseAmtTotal,
         ROUND((l.NewPrice - l.OldPrice) / NULLIF(l.OldPrice, 0) * 100, 2) AS increaseAmtPer,
         l.OrderNum AS orderCode,
         l.OrderName AS orderName,
         l.MarkupReason AS markupReason,
         l.VdShortName AS lineVdShortName,
         l.UpDownCategory AS upDownCategory,
         l.Remark AS lineRemark,
         ph.OrganizationId AS organizationId,
         ph.OrgId AS orgId
  FROM PDC_MarkupApplyLine l
  JOIN PDC_MarkupApplyHeader h ON h.HeadId = l.HeadId
  JOIN PO_ProductLine pl ON pl.LineId = h.PoProductLineId
  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
  JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
  LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
  LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
  LEFT JOIN VD_Vendor v ON v.Id = oa.VdId
  LEFT JOIN FNC_CostAccountHeader cst ON cst.BillNo = ph.OrderNum AND cst.SkcCode = sk.ItemSkc
 WHERE (:auditStatus IS NULL OR h.AuditStatus = :auditStatus)
   AND (:orderNum IS NULL OR ph.OrderNum LIKE :orderNum)
   AND (:excludeCancel IS NULL OR ph.OrderStatus <> 3)
   AND (:dateFrom IS NULL OR l.CreateDate >= :dateFrom)
   AND (:dateTo IS NULL OR l.CreateDate <= :dateTo)',
 '[{"name":"auditStatus","label":"审核状态","type":"number","required":false},
   {"name":"orderNum","label":"制单号","type":"text","required":false},
   {"name":"excludeCancel","label":"排除取消单(填1)","type":"number","required":false},
   {"name":"dateFrom","label":"申请开始日期","type":"date","required":false},
   {"name":"dateTo","label":"申请结束日期","type":"date","required":false}]',
 '[{"prop":"auditStatus","label":"审核状态","width":100},
   {"prop":"orderStatus","label":"制单状态","width":100},
   {"prop":"orderNum","label":"制单号","width":170},
   {"prop":"poCreateDate","label":"下单时间","width":160},
   {"prop":"itemSpu","label":"大货款号","width":150},
   {"prop":"colorName","label":"颜色","width":100},
   {"prop":"colorCode","label":"色号","width":90},
   {"prop":"orderCategory","label":"订单类别","width":110},
   {"prop":"processCatagory","label":"加工类别","width":110},
   {"prop":"vdName","label":"成衣工厂","width":160},
   {"prop":"standardPrice","label":"上新价","width":100},
   {"prop":"billCost","label":"成本","width":100},
   {"prop":"orderCatagory","label":"价格变更类别","width":130},
   {"prop":"oldPrice","label":"原价","width":100},
   {"prop":"newPrice","label":"新单价","width":100},
   {"prop":"unitQty","label":"单价用量","width":100},
   {"prop":"increaseAmt","label":"加价金额","width":110,"summable":true},
   {"prop":"increaseAmtTotal","label":"加价总额","width":120,"summable":true},
   {"prop":"increaseAmtPer","label":"加价率(%)","width":110},
   {"prop":"orderCode","label":"编码","width":110},
   {"prop":"orderName","label":"名称","width":150},
   {"prop":"markupReason","label":"加价原因","width":150},
   {"prop":"upDownCategory","label":"涨跌类别","width":110},
   {"prop":"lineRemark","label":"行备注","width":160}]',
 'orderNum ASC', 1, 1,
 '原口径：加价行×(采购行)→SKC；加价率=差价/原价×100；原 F_BASE_ColorInfo 改为 BASE_Color 关联',
 'system', NOW());

-- ------------------------------------------------------------
-- 加价申请供应商汇总 原 /rpt/PdcMarkup/VdSum
-- 口径：仅审核通过的加价单，按供应商分组，按加价原因归类统计加价金额。
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_MARKUP_VD_SUM';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-pdc-markup-vd-sum', 'PDC_MARKUP_VD_SUM', '加价申请供应商汇总', 'report',
 '/rpt/PdcMarkup/VdSum',
 'SELECT t.vdShortName AS vdShortName,
         t.jjType AS jjType,
         COUNT(*) AS lineCount,
         ROUND(SUM(t.jjPrice), 3) AS jjPriceSum,
         ROUND(SUM(t.jjUnitQtyAmt), 3) AS jjUnitQtyAmtSum
  FROM (
    SELECT v.VdShortName AS vdShortName,
           l.NewPrice - l.OldPrice AS jjPrice,
           ROUND(ROUND(l.NewPrice - l.OldPrice, 3) * IFNULL(l.UnitQty, 1), 3) AS jjUnitQtyAmt,
           CASE
             WHEN l.MarkupReason = ''加工费'' THEN ''加工费''
             WHEN l.MarkupReason IN (''印绣花价二次工艺价格'', ''染色费'') THEN ''洗水外协''
             WHEN l.MarkupReason IN (''面料用量成本单和实际面料有差异加价'', ''面料用量'', ''漏算辅料'') THEN ''核价漏失''
             WHEN l.MarkupReason = ''面料加价'' THEN ''面料涨价''
             WHEN l.MarkupReason = ''面料更换供应商加价'' THEN ''面料更换''
             WHEN l.MarkupReason = ''辅料加价'' THEN ''辅料原因''
             WHEN l.MarkupReason = ''面料固色'' THEN ''面料固色''
             WHEN l.MarkupReason = ''洗水费用'' THEN ''洗水费用''
             WHEN l.MarkupReason = ''面料核算公式修改'' THEN ''面料—价格调整''
             ELSE ''其他''
           END AS jjType
      FROM PDC_MarkupApplyHeader h
      JOIN PO_ProductLine pl ON pl.LineId = h.PoProductLineId AND h.AuditStatus = 3 AND pl.PoStatus = ''正常''
      JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId AND ph.OrderStatus IN (1, 2)
      JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
      JOIN VD_Vendor v ON v.Id = oa.VdId
      JOIN PDC_MarkupApplyLine l ON l.HeadId = h.HeadId
      JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
     WHERE (:dateFrom IS NULL OR ph.CreateDate >= :dateFrom)
       AND (:dateTo IS NULL OR ph.CreateDate < :dateTo)
       AND (:upDownCategory IS NULL OR l.UpDownCategory = :upDownCategory)
  ) t
  GROUP BY t.vdShortName, t.jjType',
 '[{"name":"dateFrom","label":"下单开始日期","type":"date","required":false},
   {"name":"dateTo","label":"下单结束日期","type":"date","required":false},
   {"name":"upDownCategory","label":"涨跌类别","type":"text","required":false}]',
 '[{"prop":"vdShortName","label":"供应商简称","width":200},
   {"prop":"jjType","label":"加价归类","width":140},
   {"prop":"lineCount","label":"行数","width":90,"summable":true},
   {"prop":"jjPriceSum","label":"加价单价合计","width":140,"summable":true},
   {"prop":"jjUnitQtyAmtSum","label":"加价金额合计","width":140,"summable":true}]',
 'vdShortName ASC', 1, 1,
 '原口径：仅审核通过加价单，按供应商×加价原因归类；原系统按 SttType 切换分组，这里固定供应商维度',
 'system', NOW());

-- ------------------------------------------------------------
-- 在途报表(周) 原 /RPT/PdcTransit1/Week
-- 口径：审核通过、未关单、行正常、回货未达 85%、有要求入库日的采购行；
--       在途量 = 裁剪量（无则采购量）- 入库量。
--       原按 ISO 周做透视，这里输出「月×周」明细行，透视由前端负责。
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_TRANSIT_WEEK';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-pdc-transit-week', 'PDC_TRANSIT_WEEK', '在途报表(周)', 'report',
 '/rpt/PdcTransit1/Week',
 'SELECT w.WeekYear AS weekYear,
         w.WeekMonth AS weekMonth,
         w.WeekIndex AS weekIndex,
         SUM(t.traQty) AS invQty,
         ROUND(SUM(t.traQty * IFNULL(t.costAmt, 0)) / 10000, 3) AS invAmt,
         ROUND(SUM(t.traQty * IFNULL(t.standardPrice, 0)) / 10000, 3) AS newAmt
  FROM (
    SELECT pol.LineId AS lineId,
           IFNULL(pol.StorageOntimeDate, pol.NewReqStorageDate) AS planDate,
           IFNULL(cut.Qty_Total, pol.Qty_Total) - IFNULL(inv.Qty_Total, 0) AS traQty,
           IFNULL(cst.NewCost, cst.BillCost) AS costAmt,
           sk.StandardPrice AS standardPrice
      FROM PO_ProductHeader poh
      JOIN PO_ProductLine pol ON pol.HeadId = poh.HeadId
      JOIN DS_ItemSkc sk ON sk.Id = pol.ItemSkcId
      JOIN DS_Design ds ON ds.Id = sk.DsId
      LEFT JOIN (
            SELECT PoProductLineId, SUM(IFNULL(Qty_Total, 0)) AS Qty_Total
              FROM PDC_StorageOrderLine GROUP BY PoProductLineId
           ) inv ON inv.PoProductLineId = pol.LineId
      LEFT JOIN PDC_CutOrder cut ON cut.PoProductLineId = pol.LineId
      LEFT JOIN FNC_CostAccountHeader cst ON cst.BillNo = poh.OrderNum AND cst.SkcCode = sk.ItemSkc
     WHERE poh.AuditStatus = 3
       AND poh.OrderStatus IN (0, 1)
       AND pol.PoStatus = ''正常''
       AND pol.StorageOntimeDate IS NULL
       AND pol.NewReqStorageDate IS NOT NULL
       AND (:organizationId IS NULL OR ds.OrganizationId = :organizationId)
       AND YEAR(IFNULL(pol.NewReqStorageDate, pol.StorageOntimeDate)) = :invYear
  ) t
  JOIN BASE_Week w ON t.planDate >= w.BeginDate AND t.planDate <= w.EndDate
 GROUP BY w.WeekYear, w.WeekMonth, w.WeekIndex',
 '[{"name":"invYear","label":"年份","type":"number","required":true},
   {"name":"organizationId","label":"业务实体ID","type":"number","required":false}]',
 '[{"prop":"weekYear","label":"年","width":80},
   {"prop":"weekMonth","label":"月","width":70},
   {"prop":"weekIndex","label":"周","width":70},
   {"prop":"invQty","label":"在途数量","width":120,"summable":true},
   {"prop":"invAmt","label":"在途成本额(万)","width":150,"summable":true},
   {"prop":"newAmt","label":"在途上新货值(万)","width":160,"summable":true}]',
 'weekMonth ASC, weekIndex ASC', 1, 1,
 '原口径：在途量=裁剪量(无则采购量)-入库量；原按周透视由页面处理，这里输出月×周明细',
 'system', NOW());

-- ------------------------------------------------------------
-- 供应商物料使用查询 原 /RPT/RptPoMtr/VdMtrUse
-- 口径：按供应商物料汇总使用次数、平均用量、采购金额，
--       并给出最新价格与当前有效价格。
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PO_VD_MTR_USE';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-po-vd-mtr-use', 'PO_VD_MTR_USE', '供应商物料使用查询', 'report',
 '/RPT/RptPoMtr/VdMtrUse',
 'SELECT t.vdShortName AS vdShortName,
         t.vdColorCode AS vdColorCode,
         t.mtrStandard AS mtrStandard,
         t.itemCode AS itemCode,
         t.itemName AS itemName,
         t.mtrUnit AS mtrUnit,
         t.mtrType1Name AS mtrType1Name,
         t.mtrType2Name AS mtrType2Name,
         t.mtrType3Name AS mtrType3Name,
         t.useTimes AS useTimes,
         t.unitQtyAvg AS unitQtyAvg,
         t.poQty AS poQty,
         t.useQty AS useQty,
         t.unitPriceMax AS unitPriceMax,
         t.unitPriceMin AS unitPriceMin,
         t.unitPriceAvg AS unitPriceAvg,
         t.poAmt AS poAmt,
         t.itemPriceLast AS itemPriceLast,
         t.itemPriceNow AS itemPriceNow
  FROM (
    SELECT v.VdShortName AS vdShortName,
           mv.VdColorCode AS vdColorCode,
           mv.MtrStandard AS mtrStandard,
           mtr.MtrCode AS itemCode,
           mtr.MtrName AS itemName,
           mtr.MtrUnit AS mtrUnit,
           mtr.MtrType1 AS mtrType1Name,
           mtr.MtrType2 AS mtrType2Name,
           mtr.MtrType3 AS mtrType3Name,
           COUNT(*) AS useTimes,
           ROUND(AVG(IFNULL(il.ItemUseNum, il.BevUseNum)), 3) AS unitQtyAvg,
           SUM(IFNULL(pl.Qty_Total, 0)) AS poQty,
           ROUND(SUM(IFNULL(il.ItemUseNum, il.BevUseNum) * IFNULL(pl.Qty_Total, 0)), 0) AS useQty,
           MAX(p.ItemPrice) AS unitPriceMax,
           MIN(p.ItemPrice) AS unitPriceMin,
           ROUND(AVG(p.ItemPrice), 3) AS unitPriceAvg,
           ROUND(SUM(IFNULL(il.ItemUseNum, il.BevUseNum) * IFNULL(p.ItemPrice, 0) * IFNULL(pl.Qty_Total, 0)), 0) AS poAmt,
           MAX(CASE WHEN p.AuditStatus = 3 THEN p.ItemPrice END) AS itemPriceLast,
           MAX(CASE WHEN p.AuditStatus = 3 AND p.PriceStatus = 1
                     AND DATE(NOW()) BETWEEN DATE(p.StartDate) AND DATE(p.EndDate)
                    THEN p.ItemPrice END) AS itemPriceNow,
           mv.Id AS vdMtrId
      FROM DS_ItemBomLine il
      JOIN DS_ItemBomHeader ih ON ih.HeadId = il.HeadId
      JOIN DS_ItemSkc sk ON sk.Id = ih.ItemSkcId
      JOIN PO_ProductLine pl ON pl.ItemSkcId = sk.Id
      JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
      JOIN MTR_VdMateriel mv ON mv.Id = il.VdMtrId
      JOIN VD_Vendor v ON v.Id = mv.VdId
      LEFT JOIN MTR_MaterielCode mc ON mc.Id = il.MtrCodeId
      LEFT JOIN MTR_Materiel mtr ON mtr.Id = mc.MtrId
      LEFT JOIN CST_VdMtrPrice p ON p.VdMtrId = mv.Id
     WHERE (:vdShortName IS NULL OR v.VdShortName LIKE :vdShortName)
       AND (:itemCode IS NULL OR mtr.MtrCode LIKE :itemCode)
     GROUP BY v.VdShortName, mv.Id, mv.VdColorCode, mv.MtrStandard,
              mtr.MtrCode, mtr.MtrName, mtr.MtrUnit,
              mtr.MtrType1, mtr.MtrType2, mtr.MtrType3
  ) t',
 '[{"name":"vdShortName","label":"供应商简称","type":"text","required":false},
   {"name":"itemCode","label":"物料编码","type":"text","required":false}]',
 '[{"prop":"vdShortName","label":"供应商简称","width":170},
   {"prop":"vdColorCode","label":"供应商色号","width":130},
   {"prop":"mtrStandard","label":"物料规格","width":140},
   {"prop":"itemCode","label":"物料编码","width":140},
   {"prop":"itemName","label":"物料名称","width":180},
   {"prop":"mtrUnit","label":"单位","width":80},
   {"prop":"mtrType1Name","label":"物料类型1","width":110},
   {"prop":"mtrType2Name","label":"物料类型2","width":110},
   {"prop":"mtrType3Name","label":"物料类型3","width":110},
   {"prop":"useTimes","label":"使用次数","width":100,"summable":true},
   {"prop":"unitQtyAvg","label":"平均用量","width":110},
   {"prop":"poQty","label":"采购件数","width":110,"summable":true},
   {"prop":"useQty","label":"总使用数量","width":120,"summable":true},
   {"prop":"unitPriceMax","label":"最高单价","width":110},
   {"prop":"unitPriceMin","label":"最低单价","width":110},
   {"prop":"unitPriceAvg","label":"平均单价","width":110},
   {"prop":"poAmt","label":"采购金额","width":130,"summable":true},
   {"prop":"itemPriceLast","label":"最新价格","width":110},
   {"prop":"itemPriceNow","label":"当前有效价","width":120}]',
 'vdShortName ASC', 1, 1,
 '原口径：按供应商物料汇总使用次数/平均用量/采购金额；原依赖视图 V_FNC_CostLineOfMtrVd 已改为大货BOM行关联',
 'system', NOW());
