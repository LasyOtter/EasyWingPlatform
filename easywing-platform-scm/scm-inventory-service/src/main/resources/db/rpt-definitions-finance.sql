-- ============================================================
-- 财务报表定义（原 FNC 域迁移）
--
-- 原系统 4 个财务查询页全部依赖已丢失的视图
--   V_PO_InvDetail（入库未结算口径）
-- 与自定义函数 F_BASE_GetBrandNameById。
--
-- 未结算口径（原 PayUnInAmt/PayUnInDetails 一致）：
--   PO_ProductHeader.AcctStatus = 0  →  尚未结算
--   金额 = 入库数量 × 采购单价（原 BillCost）
-- ============================================================

-- ------------------------------------------------------------
-- 11. 入库未结算金额(按供应商)  /FNC/PayUnInAmt/index
--     原：SELECT ... FROM V_PO_InvDetail WHERE AcctStatus = 0 GROUP BY 供应商
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'FNC_PAY_UN_IN_AMT';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-fnc-pay-un-in-amt', 'FNC_PAY_UN_IN_AMT', '入库未结算金额(按供应商)', 'finance', '/FNC/PayUnInAmt/index',
 'SELECT t.vdId            AS vdId,
         t.vdCode          AS vdCode,
         t.vdShortName     AS vdShortName,
         CONCAT(IFNULL(t.vdCode,''''), ''_'', IFNULL(t.vdShortName,'''')) AS vdInfo,
         t.processCategory AS processCategory,
         t.orderCount      AS orderCount,
         t.qtyTotal        AS qtyTotal,
         ROUND(t.qtyTotal * IFNULL(t.billCost, 0), 2) AS totalAmt
  FROM (
    SELECT v.Id                        AS vdId,
           v.VdCodeOld                    AS vdCode,
           v.VdShortName               AS vdShortName,
           ph.ProcessCategory          AS processCategory,
           COUNT(DISTINCT ph.HeadId)   AS orderCount,
           SUM(IFNULL(sl.Qty_Total,0)) AS qtyTotal,
           AVG(IFNULL(pl.PoUnitPrice,0)) AS billCost
    FROM PDC_StorageOrderLine sl
    JOIN PDC_StorageOrderHeader sh ON sh.HeadId = sl.HeadId
    JOIN PO_ProductLine  pl ON pl.LineId = sl.PoProductLineId
    JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
    LEFT JOIN VD_Vendor v ON v.Id = ph.PoVdId
    WHERE IFNULL(ph.AcctStatus, 0) = 0
      AND (:processCategory IS NULL OR ph.ProcessCategory = :processCategory)
    GROUP BY v.Id, v.VdCodeOld, v.VdShortName, ph.ProcessCategory
  ) t',
 '[{"name":"processCategory","label":"工艺类别","type":"text","required":false}]',
 '[{"prop":"vdCode","label":"供应商编码","width":140},
   {"prop":"vdShortName","label":"供应商简称","width":180},
   {"prop":"processCategory","label":"工艺类别","width":120},
   {"prop":"orderCount","label":"制单数","width":100,"summable":true},
   {"prop":"qtyTotal","label":"未结算数量","width":120,"summable":true},
   {"prop":"billCost","label":"参考单价","width":110},
   {"prop":"totalAmt","label":"未结算金额","width":140,"summable":true}]',
 'totalAmt DESC', 1, 1,
 '原为 SELECT ... FROM V_PO_InvDetail WHERE AcctStatus=0；视图已丢失，按入库单+采购行重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 12. 入库未结算明细  /FNC/PayUnInDetails/index
--     原：SELECT ... FROM V_PO_InvDetail（按供应商下钻到入库明细）
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'FNC_PAY_UN_IN_DETAIL';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-fnc-pay-un-in-detail', 'FNC_PAY_UN_IN_DETAIL', '入库未结算明细', 'finance', '/FNC/PayUnInDetails/index',
 'SELECT ph.OrderNum                  AS poNum,
         ph.OrderStatus               AS orderStatus,
         ph.ProcessCategory           AS processCategory,
         sk.ItemSpu                   AS itemSpu,
         sk.ItemSkc                   AS itemSkc,
         sk.ItemName                  AS itemName,
         ds.DesignCode                AS designCode,
         v.VdCodeOld                     AS vdCode,
         v.VdShortName                AS vdShortName,
         sh.OrderNum                  AS storageOrderNum,
         sh.StorageCategory           AS storageCategory,
         sh.CreateDate                AS storageDate,
         sl.Qty_XS                    AS qtyXS,
         sl.Qty_S                     AS qtyS,
         sl.Qty_M                     AS qtyM,
         sl.Qty_L                     AS qtyL,
         sl.Qty_XL                    AS qtyXL,
         sl.Qty_XXL                   AS qtyXXL,
         sl.Qty_XXXL                  AS qtyXXXL,
         sl.Qty_XXXXL                 AS qtyXXXXL,
         sl.Qty_XXXXXL                AS qtyXXXXXL,
         sl.Qty_FreeSize              AS qtyFreeSize,
         sl.Qty_Total                 AS qtyTotal,
         pl.PoUnitPrice               AS billCost,
         ROUND(IFNULL(sl.Qty_Total,0) * IFNULL(pl.PoUnitPrice,0), 2) AS amount
  FROM PDC_StorageOrderLine sl
  JOIN PDC_StorageOrderHeader sh ON sh.HeadId = sl.HeadId
  JOIN PO_ProductLine  pl ON pl.LineId = sl.PoProductLineId
  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
  LEFT JOIN DS_Design  ds ON ds.Id = sk.DsId
  LEFT JOIN VD_Vendor  v ON v.Id = ph.PoVdId
  WHERE IFNULL(ph.AcctStatus, 0) = 0
    AND (:vdId IS NULL OR ph.PoVdId = :vdId)
    AND (:orderNum IS NULL OR ph.OrderNum LIKE :orderNum)
    AND (:processCategory IS NULL OR ph.ProcessCategory = :processCategory)',
 '[{"name":"vdId","label":"供应商","type":"text","required":false},
   {"name":"orderNum","label":"制单号","type":"text","required":false},
   {"name":"processCategory","label":"工艺类别","type":"text","required":false}]',
 '[{"prop":"poNum","label":"制单号","width":150},
   {"prop":"orderStatus","label":"制单状态","width":100},
   {"prop":"processCategory","label":"工艺类别","width":110},
   {"prop":"itemSpu","label":"SPU","width":130},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"itemName","label":"商品名称","width":180},
   {"prop":"designCode","label":"设计款号","width":140},
   {"prop":"vdCode","label":"供应商编码","width":130},
   {"prop":"vdShortName","label":"供应商简称","width":160},
   {"prop":"storageOrderNum","label":"入库单号","width":150},
   {"prop":"storageCategory","label":"入库类别","width":110},
   {"prop":"storageDate","label":"入库日期","width":150},
   {"prop":"qtyXS","label":"XS","width":70,"summable":true},
   {"prop":"qtyS","label":"S","width":70,"summable":true},
   {"prop":"qtyM","label":"M","width":70,"summable":true},
   {"prop":"qtyL","label":"L","width":70,"summable":true},
   {"prop":"qtyXL","label":"XL","width":70,"summable":true},
   {"prop":"qtyXXL","label":"XXL","width":70,"summable":true},
   {"prop":"qtyXXXL","label":"XXXL","width":70,"summable":true},
   {"prop":"qtyXXXXL","label":"XXXXL","width":80,"summable":true},
   {"prop":"qtyXXXXXL","label":"XXXXXL","width":85,"summable":true},
   {"prop":"qtyFreeSize","label":"自由码","width":90,"summable":true},
   {"prop":"qtyTotal","label":"总数量","width":110,"summable":true},
   {"prop":"billCost","label":"单价","width":100},
   {"prop":"amount","label":"金额","width":130,"summable":true}]',
 'storageDate DESC', 1, 1,
 '原为 SELECT ... FROM V_PO_InvDetail；视图已丢失，按入库明细下钻重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 13. 采购结算明细  /FNC/AccountPur/Index
--     语义：已做结算的采购入库行（AcctStatus <> 0）
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'FNC_ACCOUNT_PUR';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-fnc-account-pur', 'FNC_ACCOUNT_PUR', '采购结算明细', 'finance', '/FNC/AccountPur/Index',
 'SELECT ph.OrderNum       AS orderNum,
         ph.OrderStatus    AS orderStatus,
         ph.AcctStatus     AS acctStatus,
         ph.ProcessCategory AS processCategory,
         sk.ItemSkc        AS itemSkc,
         sk.ItemName       AS itemName,
         v.VdCodeOld          AS vdCode,
         v.VdShortName     AS vdShortName,
         sh.OrderNum       AS storageOrderNum,
         sh.CreateDate     AS storageDate,
         sl.Qty_Total      AS qtyTotal,
         pl.PoUnitPrice    AS billCost,
         ROUND(IFNULL(sl.Qty_Total,0) * IFNULL(pl.PoUnitPrice,0), 2) AS amount,
         ph.CloseOrderDate AS closeOrderDate
  FROM PDC_StorageOrderLine sl
  JOIN PDC_StorageOrderHeader sh ON sh.HeadId = sl.HeadId
  JOIN PO_ProductLine  pl ON pl.LineId = sl.PoProductLineId
  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
  LEFT JOIN VD_Vendor  v ON v.Id = ph.PoVdId
  WHERE IFNULL(ph.AcctStatus, 0) <> 0
    AND (:orderNum IS NULL OR ph.OrderNum LIKE :orderNum)
    AND (:vdId IS NULL OR ph.PoVdId = :vdId)
    AND (:dateFrom IS NULL OR sh.CreateDate >= :dateFrom)
    AND (:dateTo IS NULL OR sh.CreateDate <= :dateTo)',
 '[{"name":"orderNum","label":"制单号","type":"text","required":false},
   {"name":"vdId","label":"供应商","type":"text","required":false},
   {"name":"dateFrom","label":"入库日期从","type":"date","required":false},
   {"name":"dateTo","label":"入库日期至","type":"date","required":false}]',
 '[{"prop":"orderNum","label":"制单号","width":150},
   {"prop":"orderStatus","label":"制单状态","width":100},
   {"prop":"acctStatus","label":"结算状态","width":100},
   {"prop":"processCategory","label":"工艺类别","width":110},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"itemName","label":"商品名称","width":180},
   {"prop":"vdCode","label":"供应商编码","width":130},
   {"prop":"vdShortName","label":"供应商简称","width":160},
   {"prop":"storageOrderNum","label":"入库单号","width":150},
   {"prop":"storageDate","label":"入库日期","width":150},
   {"prop":"qtyTotal","label":"数量","width":110,"summable":true},
   {"prop":"billCost","label":"单价","width":100},
   {"prop":"amount","label":"金额","width":130,"summable":true},
   {"prop":"closeOrderDate","label":"关单日期","width":150}]',
 'storageDate DESC', 1, 1,
 '已结算口径 = PO_ProductHeader.AcctStatus <> 0（与未结算两页互补）',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 14. 预付单明细  /rpt/FncPrePay/Index
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'FNC_PREPAY_DETAIL';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-fnc-prepay', 'FNC_PREPAY_DETAIL', '预付单明细', 'finance', '/rpt/FncPrePay/Index',
 'SELECT h.HeadId        AS headId,
         h.PeriodName   AS periodName,
         h.VdCode       AS vdCode,
         h.CheckAmt     AS checkAmt,
         h.ClearDiffAmt AS clearDiffAmt,
         h.IsContainTax AS isContainTax,
         l.TransactionType AS transactionType,
         l.OrderNum     AS orderNum,
         l.BillNo       AS billNo,
         l.ReqDate      AS reqDate,
         l.BillDate     AS billDate,
         l.UnitPrice    AS unitPrice,
         l.TotalAmt     AS totalAmt,
         l.CreateDate   AS createDate
  FROM FNC_AccountHeader h
  JOIN FNC_AccountLine l ON l.HeadId = h.HeadId
  WHERE (:periodName IS NULL OR h.PeriodName = :periodName)
    AND (:vdCode IS NULL OR h.VdCode LIKE :vdCode)
    AND (:orderNum IS NULL OR l.OrderNum LIKE :orderNum)',
 '[{"name":"periodName","label":"结算期间","type":"text","required":false},
   {"name":"vdCode","label":"供应商","type":"text","required":false},
   {"name":"orderNum","label":"关联单号","type":"text","required":false}]',
 '[{"prop":"periodName","label":"结算期间","width":110},
   {"prop":"vdCode","label":"供应商","width":130},
   {"prop":"checkAmt","label":"结算金额","width":130,"summable":true},
   {"prop":"clearDiffAmt","label":"差异金额","width":120,"summable":true},
   {"prop":"isContainTax","label":"含税","width":80},
   {"prop":"transactionType","label":"交易类型","width":110},
   {"prop":"orderNum","label":"关联单号","width":150},
   {"prop":"billNo","label":"单据号","width":140},
   {"prop":"reqDate","label":"申请日期","width":120},
   {"prop":"billDate","label":"单据日期","width":120},
   {"prop":"unitPrice","label":"单价","width":100},
   {"prop":"totalAmt","label":"明细金额","width":130,"summable":true},
   {"prop":"createDate","label":"创建时间","width":150}]',
 'createDate DESC', 1, 1,
 '按 FNC_AccountHeader/Line 直出预付明细',
 NOW(), NOW());
