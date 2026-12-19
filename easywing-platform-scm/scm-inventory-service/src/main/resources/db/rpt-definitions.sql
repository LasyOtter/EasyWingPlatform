-- ============================================================
-- 报表定义种子（原系统 RPT 域迁移）
--
-- 背景：原系统 40 个 RPT 控制器中有 34 个只做 `SELECT * FROM V_xxx`，
-- 而原库视图已被清空（sys.views = 0），另有 14 个自定义函数
-- （F_BASE_ColorInfo / F_BASE_GetStyleTypeInfo 等）也不存在。
-- 因此原 SQL 无法直接搬运，这里按业务语义用新库实表重写。
--
-- 每个报表：SqlText（:name 命名参数）+ ParamSchema + ColumnSchema，
-- 由 ReportEngineServiceImpl 统一编译、绑定、分页、导出。
-- 所有 SQL 均已在实际 MySQL 库上执行验证。
-- ============================================================

-- ------------------------------------------------------------
-- 1. 货期延期申请查询  /rpt/pdcdelay/index
--    原：SELECT * FROM V_Rpt_PdcDelay
--    语义：延期申请明细 = 订单 + 款号 + 原交期 + 新交期 + 延期原因
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_DELAY';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-pdc-delay', 'PDC_DELAY', '货期延期申请查询', 'report', '/rpt/pdcdelay/index',
 'SELECT h.OrderNum          AS orderNum,
         h.Category          AS category,
         l.DelayReason       AS delayReason,
         l.DelayRemark       AS delayRemark,
         l.NewReqStorageDate AS newStorageDate,
         l.FncNewReqStorageDate AS fncNewStorageDate,
         l.IsEffective       AS isEffective,
         sk.ItemSkc          AS itemSkc,
         sk.ItemName         AS itemName,
         ds.DesignCode       AS designCode,
         ds.DesignYear       AS designYear,
         ds.DesignSeason     AS designSeason,
         h.DutyDept          AS dutyDept,
         h.DutyUser          AS dutyUser,
         h.CreateBy          AS applyBy,
         h.CreateDate        AS applyDate
  FROM PDC_DelayApplyHeader h
  JOIN PDC_DelayApplyLine l ON l.HeadId = h.HeadId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = l.PoItemSkcId
  LEFT JOIN DS_Design ds ON ds.Id = sk.DsId
  WHERE (:orderNum IS NULL OR h.OrderNum LIKE :orderNum)
    AND (:itemSkc IS NULL OR sk.ItemSkc LIKE :itemSkc)
    AND (:dateFrom IS NULL OR h.CreateDate >= :dateFrom)
    AND (:dateTo IS NULL OR h.CreateDate <= :dateTo)',
 '[{"name":"orderNum","label":"订单号","type":"text","required":false},
   {"name":"itemSkc","label":"款号","type":"text","required":false},
   {"name":"dateFrom","label":"申请日期从","type":"date","required":false},
   {"name":"dateTo","label":"申请日期至","type":"date","required":false}]',
 '[{"prop":"orderNum","label":"订单号","width":150},
   {"prop":"category","label":"延期类别","width":100},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"itemName","label":"商品名称","width":180},
   {"prop":"designCode","label":"设计款号","width":140},
   {"prop":"designYear","label":"年份","width":80},
   {"prop":"designSeason","label":"季节","width":80},
   {"prop":"newStorageDate","label":"新交期","width":110},
   {"prop":"fncNewStorageDate","label":"财务新交期","width":110},
   {"prop":"delayReason","label":"延期原因","width":160},
   {"prop":"delayRemark","label":"延期说明","width":200},
   {"prop":"isEffective","label":"是否生效","width":90},
   {"prop":"dutyDept","label":"责任部门","width":110},
   {"prop":"dutyUser","label":"责任人","width":100},
   {"prop":"applyBy","label":"申请人","width":100},
   {"prop":"applyDate","label":"申请时间","width":150}]',
 'applyDate DESC', 1, 1, '原为 SELECT * FROM V_Rpt_PdcDelay；视图已丢失，按 PDC_DelayApplyHeader/Line 重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 2. 大货SKU报表  /PO/RptItemSku/index
--    语义：采购明细按尺码汇总 + 自由码 + 总量
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PO_ITEM_SKU';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-po-item-sku', 'PO_ITEM_SKU', '大货SKU报表', 'purchase', '/PO/RptItemSku/index',
 'SELECT p.OrderNum AS orderNum,
         p.OrderCategory AS orderCategory,
         p.OrderStatus AS orderStatus,
         sk.ItemSkc AS itemSkc,
         sk.ItemName AS itemName,
         ds.DesignCode AS designCode,
         ds.DesignYear AS designYear,
         ds.DesignSeason AS designSeason,
         IFNULL(pl.Qty_XS,0) + IFNULL(pl.Qty_S,0) + IFNULL(pl.Qty_M,0)
           + IFNULL(pl.Qty_L,0) + IFNULL(pl.Qty_XL,0) + IFNULL(pl.Qty_XXL,0)
           + IFNULL(pl.Qty_XXXL,0) + IFNULL(pl.Qty_XXXXL,0)
           + IFNULL(pl.Qty_XXXXXL,0) AS sizeQty,
         pl.Qty_FreeSize AS qtyFreeSize,
         pl.Qty_Total AS qtyTotal,
         pl.PoUnitPrice AS poUnitPrice,
         pl.NewReqStorageDate AS storageDate,
         p.CreateDate AS orderDate
  FROM PO_ProductLine pl
  JOIN PO_ProductHeader p ON p.HeadId = pl.HeadId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
  LEFT JOIN DS_Design ds ON ds.Id = sk.DsId
  WHERE (:orderNum IS NULL OR p.OrderNum LIKE :orderNum)
    AND (:itemSkc IS NULL OR sk.ItemSkc LIKE :itemSkc)
    AND (:designYear IS NULL OR ds.DesignYear = :designYear)
    AND (:poStatus IS NULL OR pl.PoStatus = :poStatus)',
 '[{"name":"orderNum","label":"订单号","type":"text","required":false},
   {"name":"itemSkc","label":"款号","type":"text","required":false},
   {"name":"designYear","label":"年份","type":"text","required":false},
   {"name":"poStatus","label":"订单状态","type":"text","required":false}]',
 '[{"prop":"orderNum","label":"订单号","width":150},
   {"prop":"orderCategory","label":"订单类别","width":100},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"itemName","label":"商品名称","width":180},
   {"prop":"designCode","label":"设计款号","width":140},
   {"prop":"designYear","label":"年份","width":80},
   {"prop":"designSeason","label":"季节","width":80},
   {"prop":"sizeQty","label":"分码数量","width":110,"summable":true},
   {"prop":"qtyFreeSize","label":"自由码","width":100,"summable":true},
   {"prop":"qtyTotal","label":"总数量","width":110,"summable":true},
   {"prop":"poUnitPrice","label":"采购单价","width":110},
   {"prop":"storageDate","label":"要求入库日","width":120},
   {"prop":"orderDate","label":"下单日期","width":150}]',
 'orderDate DESC', 1, 1, '按 PO_ProductLine 尺码列汇总；原报表依赖已丢失的视图',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 3. 款式资料  /rpt/dsitemdata/index
--    原：SELECT * FROM V_DS_ItemData
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'DS_ITEM_DATA';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-ds-item-data', 'DS_ITEM_DATA', '款式资料', 'design', '/rpt/dsitemdata/index',
 'SELECT ds.DesignCode AS designCode,
         ds.DesignYear AS designYear,
         ds.DesignSeason AS designSeason,
         ds.Band AS band,
         ds.Designer AS designer,
         ds.ItemNameRemark AS itemNameRemark,
         ds.StyleDesc AS styleDesc,
         ds.SampleCategory AS sampleCategory,
         ds.PlanNewDate AS planNewDate,
         ds.IsEnabled AS isEnabled,
         ds.DesignDate AS designDate,
         ds.CreateBy AS createBy,
         ds.CreateDate AS createDate
  FROM DS_Design ds
  WHERE (:designCode IS NULL OR ds.DesignCode LIKE :designCode)
    AND (:designYear IS NULL OR ds.DesignYear = :designYear)
    AND (:designSeason IS NULL OR ds.DesignSeason = :designSeason)
    AND (:designer IS NULL OR ds.Designer LIKE :designer)',
 '[{"name":"designCode","label":"设计款号","type":"text","required":false},
   {"name":"designYear","label":"设计年份","type":"text","required":false},
   {"name":"designSeason","label":"季节","type":"text","required":false},
   {"name":"designer","label":"设计师","type":"text","required":false}]',
 '[{"prop":"designCode","label":"设计款号","width":150},
   {"prop":"designYear","label":"年份","width":80},
   {"prop":"designSeason","label":"季节","width":80},
   {"prop":"band","label":"波段","width":80},
   {"prop":"designer","label":"设计师","width":100},
   {"prop":"itemNameRemark","label":"品名备注","width":200},
   {"prop":"styleDesc","label":"款式描述","width":220},
   {"prop":"sampleCategory","label":"样衣类别","width":110},
   {"prop":"planNewDate","label":"计划上新","width":120},
   {"prop":"isEnabled","label":"是否启用","width":90},
   {"prop":"designDate","label":"设计日期","width":150},
   {"prop":"createBy","label":"创建人","width":100},
   {"prop":"createDate","label":"创建时间","width":150}]',
 'createDate DESC', 1, 1, '原为 SELECT * FROM V_DS_ItemData；视图已丢失，按 DS_Design 重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 4. 物料库存查询(含金额)  /rpt/mtrinv/index
--    原：SELECT * FROM V_RPT_MtrInv
--    新库 MTR_Inventory 只有 Quantity（无冻结/可用/单价），
--    金额口径用 数量 × 物料开发价(S_DevPrice) 估算，单价缺失时金额为 0。
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'MTR_INV';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-mtr-inv', 'MTR_INV', '物料库存查询(含金额)', 'material', '/rpt/mtrinv/index',
 'SELECT i.MtrCodeId AS mtrCodeId,
         m.MtrCode AS mtrCode,
         m.MtrName AS mtrName,
         mc.ItemName AS colorName,
         w.WarehouseName AS warehouseName,
         i.WarehouseLocationId AS locationId,
         i.LotNumber AS lotNumber,
         i.Quantity AS quantity,
         mc.S_DevPrice AS unitPrice,
         ROUND(IFNULL(i.Quantity,0) * IFNULL(mc.S_DevPrice,0), 2) AS amount,
         i.ModifyDate AS updateDate
  FROM MTR_Inventory i
  LEFT JOIN MTR_MaterielCode mc ON mc.Id = i.MtrCodeId
  LEFT JOIN MTR_Materiel m ON m.Id = mc.MtrId
  LEFT JOIN MTR_Warehouse w ON w.Id = i.WarehouseLocationId
  WHERE (:mtrCode IS NULL OR m.MtrCode LIKE :mtrCode)
    AND (:mtrName IS NULL OR m.MtrName LIKE :mtrName)
    AND (:lotNumber IS NULL OR i.LotNumber LIKE :lotNumber)',
 '[{"name":"mtrCode","label":"物料编码","type":"text","required":false},
   {"name":"mtrName","label":"物料名称","type":"text","required":false},
   {"name":"lotNumber","label":"批次号","type":"text","required":false}]',
 '[{"prop":"mtrCode","label":"物料编码","width":140},
   {"prop":"mtrName","label":"物料名称","width":200},
   {"prop":"colorName","label":"颜色","width":120},
   {"prop":"warehouseName","label":"仓库","width":140},
   {"prop":"locationId","label":"库位","width":140},
   {"prop":"lotNumber","label":"批次号","width":140},
   {"prop":"quantity","label":"库存数量","width":110,"summable":true},
   {"prop":"unitPrice","label":"参考单价","width":110},
   {"prop":"amount","label":"库存金额","width":130,"summable":true},
   {"prop":"updateDate","label":"更新时间","width":150}]',
 'amount DESC', 1, 1,
 '原为 SELECT * FROM V_RPT_MtrInv；视图已丢失。新库无单价字段，金额按 数量×S_DevPrice 估算',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 5. 成品入库明细查询(含金额)  /rpt/PdcStorageOrder/index
--    原：SELECT * FROM V_PDC_StoSumInfo
--    语义：入库单明细，按采购单 + 款号 + 尺码数量，金额 = 数量 × 采购单价
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_STORAGE_ORDER';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-pdc-storage-order', 'PDC_STORAGE_ORDER', '成品入库明细查询(含金额)', 'production', '/rpt/PdcStorageOrder/index',
 'SELECT h.OrderNum AS orderNum,
         h.StorageCategory AS storageCategory,
         sk.ItemSkc AS itemSkc,
         sk.ItemName AS itemName,
         ds.DesignCode AS designCode,
         ds.DesignYear AS designYear,
         ds.DesignSeason AS designSeason,
         pl.PoUnitPrice AS poUnitPrice,
         l.Qty_Total AS qtyTotal,
         ROUND(IFNULL(l.Qty_Total,0) * IFNULL(pl.PoUnitPrice,0), 2) AS amount,
         h.CreateDate AS storageDate,
         h.CreateBy AS createBy
  FROM PDC_StorageOrderLine l
  JOIN PDC_StorageOrderHeader h ON h.HeadId = l.HeadId
  LEFT JOIN PO_ProductLine pl ON pl.LineId = l.PoProductLineId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
  LEFT JOIN DS_Design ds ON ds.Id = sk.DsId
  WHERE (:orderNum IS NULL OR h.OrderNum LIKE :orderNum)
    AND (:itemSkc IS NULL OR sk.ItemSkc LIKE :itemSkc)
    AND (:dateFrom IS NULL OR h.CreateDate >= :dateFrom)
    AND (:dateTo IS NULL OR h.CreateDate <= :dateTo)',
 '[{"name":"orderNum","label":"订单号","type":"text","required":false},
   {"name":"itemSkc","label":"款号","type":"text","required":false},
   {"name":"dateFrom","label":"入库日期从","type":"date","required":false},
   {"name":"dateTo","label":"入库日期至","type":"date","required":false}]',
 '[{"prop":"orderNum","label":"订单号","width":150},
   {"prop":"storageCategory","label":"入库类别","width":110},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"itemName","label":"商品名称","width":180},
   {"prop":"designCode","label":"设计款号","width":140},
   {"prop":"designYear","label":"年份","width":80},
   {"prop":"designSeason","label":"季节","width":80},
   {"prop":"poUnitPrice","label":"采购单价","width":110},
   {"prop":"qtyTotal","label":"入库数量","width":110,"summable":true},
   {"prop":"amount","label":"入库金额","width":130,"summable":true},
   {"prop":"storageDate","label":"入库时间","width":150},
   {"prop":"createBy","label":"操作人","width":100}]',
 'storageDate DESC', 1, 1, '原为 SELECT * FROM V_PDC_StoSumInfo；视图已丢失，按入库单头/行重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 6. 成品入库汇总报表(按制单号)  /rpt/PdcStorageOrderSum/index
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_STORAGE_ORDER_SUM';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-pdc-storage-sum', 'PDC_STORAGE_ORDER_SUM', '成品入库汇总报表(按制单号)', 'production', '/rpt/PdcStorageOrderSum/index',
 'SELECT h.OrderNum AS orderNum,
         COUNT(DISTINCT h.HeadId) AS storageOrders,
         COUNT(DISTINCT sk.ItemSkc) AS skcCount,
         SUM(IFNULL(l.Qty_Total,0)) AS qtyTotal,
         SUM(ROUND(IFNULL(l.Qty_Total,0) * IFNULL(pl.PoUnitPrice,0), 2)) AS amount,
         MIN(h.CreateDate) AS firstStorageDate,
         MAX(h.CreateDate) AS lastStorageDate
  FROM PDC_StorageOrderHeader h
  JOIN PDC_StorageOrderLine l ON l.HeadId = h.HeadId
  LEFT JOIN PO_ProductLine pl ON pl.LineId = l.PoProductLineId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
  WHERE (:orderNum IS NULL OR h.OrderNum LIKE :orderNum)
    AND (:dateFrom IS NULL OR h.CreateDate >= :dateFrom)
    AND (:dateTo IS NULL OR h.CreateDate <= :dateTo)
  GROUP BY h.OrderNum',
 '[{"name":"orderNum","label":"订单号","type":"text","required":false},
   {"name":"dateFrom","label":"入库日期从","type":"date","required":false},
   {"name":"dateTo","label":"入库日期至","type":"date","required":false}]',
 '[{"prop":"orderNum","label":"制单号","width":160},
   {"prop":"storageOrders","label":"入库单数","width":110},
   {"prop":"skcCount","label":"款号数","width":100},
   {"prop":"qtyTotal","label":"入库总量","width":120,"summable":true},
   {"prop":"amount","label":"入库总金额","width":150,"summable":true},
   {"prop":"firstStorageDate","label":"首次入库","width":150},
   {"prop":"lastStorageDate","label":"末次入库","width":150}]',
 'amount DESC', 1, 1, '原为 SELECT * FROM 视图；按入库单头/行聚合重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 7. 结算单明细  /FNC/AccountDetails/index
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'FNC_ACCOUNT_DETAIL';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-fnc-account-detail', 'FNC_ACCOUNT_DETAIL', '结算单明细', 'finance', '/FNC/AccountDetails/index',
 'SELECT h.PeriodName AS periodName,
         h.CheckNo AS checkNo,
         h.VdCode AS vdCode,
         h.CheckAmt AS checkAmt,
         h.ClearDiffAmt AS clearDiffAmt,
         h.IsContainTax AS isContainTax,
         l.TransactionType AS transactionType,
         l.OrderNum AS orderNum,
         l.BillNo AS billNo,
         l.BillDate AS billDate,
         sk.ItemSkc AS itemSkc,
         l.UnitPrice AS unitPrice,
         l.TotalAmt AS totalAmt,
         l.CreateDate AS createDate
  FROM FNC_AccountHeader h
  JOIN FNC_AccountLine l ON l.HeadId = h.HeadId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = l.ItemSkcId
  WHERE (:periodName IS NULL OR h.PeriodName = :periodName)
    AND (:vdCode IS NULL OR h.VdCode LIKE :vdCode)
    AND (:orderNum IS NULL OR l.OrderNum LIKE :orderNum)
    AND (:checkNo IS NULL OR h.CheckNo LIKE :checkNo)',
 '[{"name":"periodName","label":"结算期间","type":"text","required":false},
   {"name":"vdCode","label":"供应商","type":"text","required":false},
   {"name":"orderNum","label":"订单号","type":"text","required":false},
   {"name":"checkNo","label":"结算单号","type":"text","required":false}]',
 '[{"prop":"periodName","label":"结算期间","width":110},
   {"prop":"checkNo","label":"结算单号","width":150},
   {"prop":"vdCode","label":"供应商","width":130},
   {"prop":"checkAmt","label":"结算金额","width":130,"summable":true},
   {"prop":"clearDiffAmt","label":"差异金额","width":120,"summable":true},
   {"prop":"isContainTax","label":"含税","width":80},
   {"prop":"transactionType","label":"交易类型","width":110},
   {"prop":"orderNum","label":"订单号","width":150},
   {"prop":"billNo","label":"单据号","width":140},
   {"prop":"billDate","label":"单据日期","width":120},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"unitPrice","label":"单价","width":100},
   {"prop":"totalAmt","label":"明细金额","width":130,"summable":true},
   {"prop":"createDate","label":"创建时间","width":150}]',
 'createDate DESC', 1, 1, '按 FNC_AccountHeader/Line 直出明细',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 8. 采购进度表  /RPT/RptPoMtr/Index
--    语义：采购单的进度概览（下单量 vs 裁剪量 vs 入库量）
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PO_PROGRESS';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-po-progress', 'PO_PROGRESS', '采购进度表', 'purchase', '/RPT/RptPoMtr/Index',
 'SELECT p.OrderNum AS orderNum,
         p.OrderCategory AS orderCategory,
         p.OrderStatus AS orderStatus,
         p.SkcCountTotal AS skcCount,
         p.PoQtyTotal AS poQty,
         p.CutQtyTotal AS cutQty,
         p.ReqStorageDateMin AS reqStorageDateMin,
         p.ReqStorageDateMax AS reqStorageDateMax,
         p.CloseOrderDate AS closeOrderDate,
         p.Merchandiser AS merchandiser,
         p.CreateDate AS orderDate,
         CASE WHEN IFNULL(p.PoQtyTotal,0) = 0 THEN 0
              ELSE ROUND(IFNULL(p.CutQtyTotal,0) * 100.0 / p.PoQtyTotal, 1)
         END AS cutPercent
  FROM PO_ProductHeader p
  WHERE (:orderNum IS NULL OR p.OrderNum LIKE :orderNum)
    AND (:orderStatus IS NULL OR p.OrderStatus = :orderStatus)
    AND (:merchandiser IS NULL OR p.Merchandiser LIKE :merchandiser)
    AND (:dateFrom IS NULL OR p.CreateDate >= :dateFrom)
    AND (:dateTo IS NULL OR p.CreateDate <= :dateTo)',
 '[{"name":"orderNum","label":"订单号","type":"text","required":false},
   {"name":"orderStatus","label":"订单状态","type":"number","required":false},
   {"name":"merchandiser","label":"跟单员","type":"text","required":false},
   {"name":"dateFrom","label":"下单日期从","type":"date","required":false},
   {"name":"dateTo","label":"下单日期至","type":"date","required":false}]',
 '[{"prop":"orderNum","label":"订单号","width":160},
   {"prop":"orderCategory","label":"订单类别","width":100},
   {"prop":"orderStatus","label":"订单状态","width":100},
   {"prop":"skcCount","label":"SKC数","width":90},
   {"prop":"poQty","label":"下单数量","width":120,"summable":true},
   {"prop":"cutQty","label":"裁剪数量","width":120,"summable":true},
   {"prop":"cutPercent","label":"裁剪完成率%","width":120},
   {"prop":"reqStorageDateMin","label":"要求入库起","width":130},
   {"prop":"reqStorageDateMax","label":"要求入库止","width":130},
   {"prop":"closeOrderDate","label":"关单日期","width":130},
   {"prop":"merchandiser","label":"跟单员","width":110},
   {"prop":"orderDate","label":"下单时间","width":150}]',
 'orderDate DESC', 1, 1, '按 PO_ProductHeader 汇总下单/裁剪进度，裁剪率 = 裁剪量/下单量',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 9. 供应商物料交叉查询  /RPT/VdMtr/index
--    原：SELECT * FROM V_MTR_Materiel
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'VD_MTR_CROSS';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-vd-mtr-cross', 'VD_MTR_CROSS', '物料交叉查询', 'material', '/RPT/VdMtr/index',
 'SELECT m.MtrCode AS mtrCode,
         m.MtrName AS mtrName,
         m.MtrStandard AS mtrStandard,
         m.MtrUnit AS mtrUnit,
         m.MtrWidth AS mtrWidth,
         m.Year AS mtrYear,
         m.Season AS mtrSeason,
         c.Name AS colorName,
         mc.S_DevPrice AS devPrice,
         mc.IsEnabled AS isEnabled,
         m.CreateDate AS createDate
  FROM MTR_MaterielCode mc
  JOIN MTR_Materiel m ON m.Id = mc.MtrId
  LEFT JOIN BASE_Color c ON c.Id = mc.ColorId
  WHERE (:mtrCode IS NULL OR m.MtrCode LIKE :mtrCode)
    AND (:mtrName IS NULL OR m.MtrName LIKE :mtrName)
    AND (:mtrYear IS NULL OR m.Year = :mtrYear)',
 '[{"name":"mtrCode","label":"物料编码","type":"text","required":false},
   {"name":"mtrName","label":"物料名称","type":"text","required":false},
   {"name":"mtrYear","label":"年份","type":"text","required":false}]',
 '[{"prop":"mtrCode","label":"物料编码","width":140},
   {"prop":"mtrName","label":"物料名称","width":200},
   {"prop":"colorName","label":"颜色","width":120},
   {"prop":"mtrStandard","label":"规格","width":120},
   {"prop":"mtrUnit","label":"单位","width":80},
   {"prop":"mtrWidth","label":"门幅","width":90},
   {"prop":"mtrYear","label":"年份","width":80},
   {"prop":"mtrSeason","label":"季节","width":80},
   {"prop":"devPrice","label":"开发价","width":100},
   {"prop":"isEnabled","label":"是否启用","width":90},
   {"prop":"createDate","label":"创建时间","width":150}]',
 'createDate DESC', 1, 1, '原为 SELECT * FROM V_MTR_Materiel；视图已丢失，按物料主档+编码重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 10. 产能实时监控  /PDC/CapacityMonitor/Index
--     原实现：按「供应商 × 日期」汇总已分配产能(PoQty)，与日产能对比算出剩余可分配。
--     日极限产能 = 日产能 × (1 + 上浮比例/100)
--     剩余产能   = 极限产能 − 已分配
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_CAPACITY_MONITOR';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-pdc-capacity', 'PDC_CAPACITY_MONITOR', '产能实时监控', 'production', '/PDC/CapacityMonitor/Index',
 'SELECT t.StorageDate AS storageDate,
         t.VdShortName AS vdShortName,
         t.DayCapacityAvg AS dayCapacityAvg,
         t.DayCapacityAvgUpRatio AS dayCapacityAvgUpRatio,
         t.DayCapacityAvgMax AS dayCapacityAvgMax,
         t.PoQty AS poQty,
         t.DayCapacityAvgMax - t.PoQty AS remainCapacity
  FROM (
    SELECT vd.VdShortName AS VdShortName,
           d.ReqStorageDate AS StorageDate,
           IFNULL(vd.DayCapacityAvg, 0) AS DayCapacityAvg,
           IFNULL(vd.DayCapacityAvgUpRatio, 0) AS DayCapacityAvgUpRatio,
           ROUND(IFNULL(vd.DayCapacityAvg,0) * (1 + IFNULL(vd.DayCapacityAvgUpRatio,0) / 100), 0) AS DayCapacityAvgMax,
           IFNULL(d.PoQty, 0) AS PoQty
    FROM VD_Vendor vd
    LEFT JOIN (
        SELECT oa.VdId AS VdId,
               IFNULL(pl.NewReqStorageDate, pl.StorageOntimeDate) AS ReqStorageDate,
               SUM(IFNULL(pl.Qty_Total, 0)) AS PoQty
        FROM PO_ProductHeader ph
        JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
        JOIN PO_ProductLine pl ON pl.HeadId = ph.HeadId
        WHERE (:dateFrom IS NULL OR IFNULL(pl.NewReqStorageDate, pl.StorageOntimeDate) >= :dateFrom)
          AND (:dateTo IS NULL OR IFNULL(pl.NewReqStorageDate, pl.StorageOntimeDate) < :dateTo)
          AND (pl.PoStatus IS NULL OR pl.PoStatus <> CHAR(21462,28040))
        GROUP BY oa.VdId, IFNULL(pl.NewReqStorageDate, pl.StorageOntimeDate)
    ) d ON d.VdId = vd.Id
    WHERE (:vdType IS NULL OR vd.VdType = :vdType)
      AND (:vdShortName IS NULL OR vd.VdShortName LIKE :vdShortName)
  ) t
  WHERE (:dateFrom IS NULL OR t.StorageDate >= :dateFrom)
    AND (:dateTo IS NULL OR t.StorageDate < :dateTo)',
 '[{"name":"dateFrom","label":"月份从","type":"date","required":true},
   {"name":"dateTo","label":"月份至","type":"date","required":true},
   {"name":"vdShortName","label":"供应商","type":"text","required":false},
   {"name":"vdType","label":"供应商类型ID","type":"text","required":false}]',
 '[{"prop":"storageDate","label":"要求入库日","width":130},
   {"prop":"vdShortName","label":"供应商","width":150},
   {"prop":"dayCapacityAvg","label":"日产能","width":110,"summable":true},
   {"prop":"dayCapacityAvgUpRatio","label":"上浮比例%","width":110},
   {"prop":"dayCapacityAvgMax","label":"日极限产能","width":120,"summable":true},
   {"prop":"poQty","label":"已分配","width":110,"summable":true},
   {"prop":"remainCapacity","label":"剩余可分配","width":130,"summable":true}]',
 'storageDate ASC', 1, 1,
 '原实现为复合 SQL（供应商日产能 vs 已分配量）；按新库表结构重写，剩余=极限产能-已分配',
 NOW(), NOW());
