-- ============================================================
-- 成本域报表定义（原 CST/NoMtrPrice 迁移）
-- 语义：供应商物料中「当前无有效价格」的清单。
-- 原口径：
--   1) 只取物料编码的默认供应商物料（MTR_MaterielCode.DefaultVdMtrId）
--   2) 排除当前有效价格：CST_VdMtrPrice.PriceStatus=1 且今天在 [StartDate,EndDate]
--   3) 参考价取最新一条已审价格（AuditStatus=3，按 CreateDate DESC 取首行）
-- ============================================================

DELETE FROM Rpt_Definition WHERE DefCode = 'CST_NO_MTR_PRICE';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-cst-no-mtr-price', 'CST_NO_MTR_PRICE', '无价格物料', 'cost', '/CST/NoMtrPrice/Index',
 'SELECT v.VdShortName AS vdShortName,
         IFNULL(v.VdCodeOld,'''') AS vdCode,
         v.Buyer AS buyer,
         mtr.MtrCode AS itemCode,
         mtr.MtrName AS itemName,
         mtr.MtrUnit AS mtrUnit,
         mc.ItemName AS colorName,
         mv.VdColorCode AS vdColorCode,
         mv.OrderCycle AS produceCycle,
         mv.OrderMinQty AS orderMinQty,
         mv.DisperseQty AS disperseQty,
         mv.MtrWidth AS mtrWidth,
         mv.GPerMeter AS gPerMeter,
         vp.DispersePrice AS dispersePrice,
         vp.ItemPrice AS itemPrice,
         vp.TaxPoint AS taxPoint,
         vp.StartDate AS startDate,
         vp.EndDate AS endDate,
         vp.Remark AS remark
  FROM MTR_MaterielCode mc
  JOIN MTR_Materiel mtr ON mtr.Id = mc.MtrId
  JOIN MTR_VdMaterielCross cross1 ON cross1.MtrCodeId = mc.Id AND cross1.VdMtrId = mc.DefaultVdMtrId
  JOIN MTR_VdMateriel mv ON mv.Id = cross1.VdMtrId
  JOIN VD_Vendor v ON v.Id = mv.VdId
  LEFT JOIN (
      SELECT p1.*
      FROM CST_VdMtrPrice p1
      JOIN (
          SELECT VdMtrId, MAX(CreateDate) AS maxDate
          FROM CST_VdMtrPrice
          WHERE AuditStatus = 3
          GROUP BY VdMtrId
      ) latest ON latest.VdMtrId = p1.VdMtrId AND p1.CreateDate = latest.maxDate
      WHERE p1.AuditStatus = 3
  ) vp ON vp.VdMtrId = mv.Id
  WHERE NOT EXISTS (
      SELECT 1 FROM CST_VdMtrPrice eff
      WHERE eff.VdMtrId = mv.Id
        AND eff.PriceStatus = 1
        AND DATE(NOW()) BETWEEN DATE(eff.StartDate) AND DATE(eff.EndDate)
  )
    AND (:vdShortName IS NULL OR v.VdShortName LIKE :vdShortName)
    AND (:itemCode IS NULL OR mtr.MtrCode LIKE :itemCode)
    AND (:itemName IS NULL OR mtr.MtrName LIKE :itemName)',
 '[{"name":"vdShortName","label":"供应商简称","type":"text","required":false},
   {"name":"itemCode","label":"物料编码","type":"text","required":false},
   {"name":"itemName","label":"物料名称","type":"text","required":false}]',
 '[{"prop":"vdShortName","label":"供应商简称","width":170},
   {"prop":"vdCode","label":"供应商编码","width":130},
   {"prop":"buyer","label":"采购员","width":100},
   {"prop":"itemCode","label":"物料编码","width":140},
   {"prop":"itemName","label":"物料名称","width":200},
   {"prop":"colorName","label":"颜色","width":120},
   {"prop":"mtrUnit","label":"单位","width":80},
   {"prop":"vdColorCode","label":"供应商色号","width":130},
   {"prop":"produceCycle","label":"生产周期(天)","width":120,"summable":true},
   {"prop":"orderMinQty","label":"起订量","width":100,"summable":true},
   {"prop":"disperseQty","label":"零剪数量","width":100,"summable":true},
   {"prop":"mtrWidth","label":"门幅","width":90},
   {"prop":"gPerMeter","label":"克重","width":90},
   {"prop":"dispersePrice","label":"零剪价(参考)","width":120},
   {"prop":"itemPrice","label":"最新审价(参考)","width":130},
   {"prop":"taxPoint","label":"税点","width":90},
   {"prop":"startDate","label":"参考价起","width":130},
   {"prop":"endDate","label":"参考价止","width":130},
   {"prop":"remark","label":"备注","width":200}]',
 'vdShortName ASC', 1, 1,
 '原口径：默认供应商物料中无当前有效价格者；参考价取最新已审价格',
 NOW(), NOW());

-- ============================================================
-- 开发BOM成本报表（原 /CST/RptDevBom/Index）
-- 口径：DS_BomCostHeader/DS_BomCostLine 成本试算快照，BomHeadId -> DS_DevBomHeader
-- ============================================================

DELETE FROM Rpt_Definition WHERE DefCode = 'CST_DEV_BOM_COST';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-cst-dev-bom-cost', 'CST_DEV_BOM_COST', '开发BOM成本报表', 'cost', '/CST/RptDevBom/Index',
 'SELECT d.DesignCode AS designCode,
         d.DesignYear AS designYear,
         d.DesignSeason AS designSeason,
         d.Band AS band,
         h.BomType AS bomType,
         l.MtrType AS mtrType,
         l.ItemCode AS itemCode,
         l.VdShortName AS vdShortName,
         l.UsePart AS usePart,
         l.UseNum AS useNum,
         l.Level1 AS level1,
         l.Level2 AS level2,
         l.Level3 AS level3,
         l.Level4 AS level4,
         l.Level5 AS level5,
         l.MtrPrice AS mtrPrice,
         l.CostAmt1 AS costAmt1,
         l.CostAmt2 AS costAmt2,
         l.CostAmt3 AS costAmt3,
         l.CostAmt4 AS costAmt4,
         l.CostAmt5 AS costAmt5,
         h.Tax AS tax,
         l.Remark AS remark,
         h.CreateDate AS createDate
  FROM DS_BomCostHeader h
  JOIN DS_BomCostLine l ON l.HeadId = h.HeadId
  JOIN DS_DevBomHeader dh ON dh.HeadId = h.BomHeadId
  JOIN DS_Design d ON d.Id = dh.DsId
  WHERE (:designCode IS NULL OR d.DesignCode LIKE :designCode)
    AND (:bomType IS NULL OR h.BomType = :bomType)',
 '[{"name":"designCode","label":"设计款号","type":"text","required":false},
   {"name":"bomType","label":"BOM成本类型","type":"text","required":false}]',
 '[{"prop":"designCode","label":"设计款号","width":140},
   {"prop":"designYear","label":"年份","width":80},
   {"prop":"designSeason","label":"季节","width":90},
   {"prop":"band","label":"波段","width":90},
   {"prop":"bomType","label":"成本类型","width":110},
   {"prop":"mtrType","label":"物料类型","width":110},
   {"prop":"itemCode","label":"物料编码","width":140},
   {"prop":"vdShortName","label":"供应商简称","width":170},
   {"prop":"usePart","label":"使用部位","width":140},
   {"prop":"useNum","label":"用量","width":90,"summable":true},
   {"prop":"level1","label":"阶梯1用量","width":100},
   {"prop":"level2","label":"阶梯2用量","width":100},
   {"prop":"level3","label":"阶梯3用量","width":100},
   {"prop":"level4","label":"阶梯4用量","width":100},
   {"prop":"level5","label":"阶梯5用量","width":100},
   {"prop":"mtrPrice","label":"物料单价","width":110},
   {"prop":"costAmt1","label":"成本额1","width":110,"summable":true},
   {"prop":"costAmt2","label":"成本额2","width":110,"summable":true},
   {"prop":"costAmt3","label":"成本额3","width":110,"summable":true},
   {"prop":"costAmt4","label":"成本额4","width":110,"summable":true},
   {"prop":"costAmt5","label":"成本额5","width":110,"summable":true},
   {"prop":"tax","label":"税额","width":100},
   {"prop":"remark","label":"备注","width":200},
   {"prop":"createDate","label":"试算日期","width":170}]',
 'designCode ASC', 1, 1,
 '原口径：开发BOM成本试算快照（DS_BomCostHeader/Line 经 BomHeadId 关联开发BOM头）',
 'system', NOW());

-- ============================================================
-- 大货BOM成本报表（原 /CST/RptItemBom/Index，旧版快照口径）
-- 口径：DS_BomCostHeader/DS_BomCostLine 快照，BomHeadId -> DS_ItemBomHeader
-- ============================================================

DELETE FROM Rpt_Definition WHERE DefCode = 'CST_ITEM_BOM_COST';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-cst-item-bom-cost', 'CST_ITEM_BOM_COST', '大货BOM成本报表', 'cost', '/CST/RptItemBom/Index',
 'SELECT d.DesignCode AS designCode,
         skc.ItemSkc AS itemSkc,
         skc.ItemSpu AS itemSpu,
         h.BomType AS bomType,
         l.MtrType AS mtrType,
         l.ItemCode AS itemCode,
         l.VdShortName AS vdShortName,
         l.UsePart AS usePart,
         l.UseNum AS useNum,
         l.Level1 AS level1,
         l.Level2 AS level2,
         l.Level3 AS level3,
         l.Level4 AS level4,
         l.Level5 AS level5,
         l.MtrPrice AS mtrPrice,
         l.CostAmt1 AS costAmt1,
         l.CostAmt2 AS costAmt2,
         l.CostAmt3 AS costAmt3,
         l.CostAmt4 AS costAmt4,
         l.CostAmt5 AS costAmt5,
         h.Tax AS tax,
         l.Remark AS remark,
         h.CreateDate AS createDate
  FROM DS_BomCostHeader h
  JOIN DS_BomCostLine l ON l.HeadId = h.HeadId
  JOIN DS_ItemBomHeader ih ON ih.HeadId = h.BomHeadId
  JOIN DS_ItemSkc skc ON skc.Id = ih.ItemSkcId
  LEFT JOIN DS_Design d ON d.Id = skc.DsId
  WHERE (:designCode IS NULL OR d.DesignCode LIKE :designCode)
    AND (:itemSkc IS NULL OR skc.ItemSkc LIKE :itemSkc)
    AND (:bomType IS NULL OR h.BomType = :bomType)',
 '[{"name":"designCode","label":"设计款号","type":"text","required":false},
   {"name":"itemSkc","label":"SKC编码","type":"text","required":false},
   {"name":"bomType","label":"BOM成本类型","type":"text","required":false}]',
 '[{"prop":"designCode","label":"设计款号","width":140},
   {"prop":"itemSkc","label":"SKC编码","width":150},
   {"prop":"itemSpu","label":"SPU编码","width":150},
   {"prop":"bomType","label":"成本类型","width":110},
   {"prop":"mtrType","label":"物料类型","width":110},
   {"prop":"itemCode","label":"物料编码","width":140},
   {"prop":"vdShortName","label":"供应商简称","width":170},
   {"prop":"usePart","label":"使用部位","width":140},
   {"prop":"useNum","label":"用量","width":90,"summable":true},
   {"prop":"level1","label":"阶梯1用量","width":100},
   {"prop":"level2","label":"阶梯2用量","width":100},
   {"prop":"level3","label":"阶梯3用量","width":100},
   {"prop":"level4","label":"阶梯4用量","width":100},
   {"prop":"level5","label":"阶梯5用量","width":100},
   {"prop":"mtrPrice","label":"物料单价","width":110},
   {"prop":"costAmt1","label":"成本额1","width":110,"summable":true},
   {"prop":"costAmt2","label":"成本额2","width":110,"summable":true},
   {"prop":"costAmt3","label":"成本额3","width":110,"summable":true},
   {"prop":"costAmt4","label":"成本额4","width":110,"summable":true},
   {"prop":"costAmt5","label":"成本额5","width":110,"summable":true},
   {"prop":"tax","label":"税额","width":100},
   {"prop":"remark","label":"备注","width":200},
   {"prop":"createDate","label":"试算日期","width":170}]',
 'designCode ASC', 1, 1,
 '原口径：大货BOM成本试算快照（DS_BomCostHeader/Line 经 BomHeadId 关联大货BOM头）',
 'system', NOW());

-- ============================================================
-- 大货BOM成本报表(新)（原 /CST/RptItemBom/ItBom）
-- 口径：实时计算 = 大货BOM行用量(NewUseNum优先) × 当前有效物料价格
-- ============================================================

DELETE FROM Rpt_Definition WHERE DefCode = 'CST_ITEM_BOM_COST_NEW';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-cst-item-bom-cost-new', 'CST_ITEM_BOM_COST_NEW', '大货BOM成本报表(新)', 'cost', '/CST/RptItemBom/ItBom',
 'SELECT d.DesignCode AS designCode,
         skc.ItemSkc AS itemSkc,
         skc.ItemSpu AS itemSpu,
         l.UsePart AS usePart,
         l.MtrCatagory AS mtrCatagory,
         mtr.MtrCode AS itemCode,
         mtr.MtrName AS itemName,
         mtr.MtrUnit AS mtrUnit,
         v.VdShortName AS vdShortName,
         COALESCE(l.NewUseNum, l.ItemUseNum, l.BevUseNum) AS useNum,
         p.ItemPrice AS itemPrice,
         p.TaxPoint AS taxPoint,
         COALESCE(l.NewUseNum, l.ItemUseNum, l.BevUseNum) * IFNULL(p.ItemPrice, 0) AS lineCost
  FROM DS_ItemBomHeader ih
  JOIN DS_ItemSkc skc ON skc.Id = ih.ItemSkcId
  LEFT JOIN DS_Design d ON d.Id = skc.DsId
  JOIN DS_ItemBomLine l ON l.HeadId = ih.HeadId
  LEFT JOIN MTR_MaterielCode mc ON mc.Id = l.MtrCodeId
  LEFT JOIN MTR_Materiel mtr ON mtr.Id = mc.MtrId
  LEFT JOIN MTR_VdMateriel mv ON mv.Id = l.VdMtrId
  LEFT JOIN VD_Vendor v ON v.Id = mv.VdId
  LEFT JOIN CST_VdMtrPrice p ON p.VdMtrId = l.VdMtrId
       AND p.PriceStatus = 1
       AND DATE(NOW()) BETWEEN DATE(p.StartDate) AND DATE(p.EndDate)
  WHERE (:designCode IS NULL OR d.DesignCode LIKE :designCode)
    AND (:itemSkc IS NULL OR skc.ItemSkc LIKE :itemSkc)',
 '[{"name":"designCode","label":"设计款号","type":"text","required":false},
   {"name":"itemSkc","label":"SKC编码","type":"text","required":false}]',
 '[{"prop":"designCode","label":"设计款号","width":140},
   {"prop":"itemSkc","label":"SKC编码","width":150},
   {"prop":"itemSpu","label":"SPU编码","width":150},
   {"prop":"usePart","label":"使用部位","width":140},
   {"prop":"mtrCatagory","label":"物料类别","width":110},
   {"prop":"itemCode","label":"物料编码","width":140},
   {"prop":"itemName","label":"物料名称","width":200},
   {"prop":"mtrUnit","label":"单位","width":80},
   {"prop":"vdShortName","label":"供应商简称","width":170},
   {"prop":"useNum","label":"用量","width":90,"summable":true},
   {"prop":"itemPrice","label":"当前有效价","width":120},
   {"prop":"taxPoint","label":"税点","width":90},
   {"prop":"lineCost","label":"行成本","width":120,"summable":true}]',
 'designCode ASC', 1, 1,
 '原口径(新版)：大货BOM实时用量乘当前有效物料价格；无有效价时单价为空、行成本按0计算',
 'system', NOW());

-- ============================================================
-- 物料调价查询（原 /cst/RptMtrPriceVariance/index）
-- 口径：已审价格按供应商物料取上一条已审价，列出价格发生变化的调价记录
-- ============================================================

DELETE FROM Rpt_Definition WHERE DefCode = 'CST_MTR_PRICE_VARIANCE';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-cst-mtr-price-variance', 'CST_MTR_PRICE_VARIANCE', '物料调价查询', 'cost', '/cst/RptMtrPriceVariance/index',
 'SELECT v.VdShortName AS vdShortName,
         IFNULL(v.VdCodeOld, '''') AS vdCode,
         mtr.MtrCode AS itemCode,
         mtr.MtrName AS itemName,
         mc.ItemName AS colorName,
         mv.VdColorCode AS vdColorCode,
         cur.ItemPrice AS itemPrice,
         cur.prevItemPrice AS prevItemPrice,
         cur.ItemPrice - cur.prevItemPrice AS priceDiff,
         cur.TaxPoint AS taxPoint,
         cur.StartDate AS startDate,
         cur.EndDate AS endDate,
         cur.OldStartDate AS oldStartDate,
         cur.OldEndDate AS oldEndDate,
         cur.CreateDate AS createDate
  FROM (
      SELECT *, LAG(ItemPrice) OVER (PARTITION BY VdMtrId ORDER BY CreateDate) AS prevItemPrice
      FROM CST_VdMtrPrice
      WHERE AuditStatus = 3
  ) cur
  JOIN MTR_VdMateriel mv ON mv.Id = cur.VdMtrId
  JOIN VD_Vendor v ON v.Id = mv.VdId
  LEFT JOIN MTR_MaterielCode mc ON mc.DefaultVdMtrId = mv.Id
  LEFT JOIN MTR_Materiel mtr ON mtr.Id = mc.MtrId
  WHERE cur.prevItemPrice IS NOT NULL
    AND cur.ItemPrice <> cur.prevItemPrice
    AND (:vdShortName IS NULL OR v.VdShortName LIKE :vdShortName)
    AND (:itemCode IS NULL OR mtr.MtrCode LIKE :itemCode)',
 '[{"name":"vdShortName","label":"供应商简称","type":"text","required":false},
   {"name":"itemCode","label":"物料编码","type":"text","required":false}]',
 '[{"prop":"vdShortName","label":"供应商简称","width":170},
   {"prop":"vdCode","label":"供应商编码","width":130},
   {"prop":"itemCode","label":"物料编码","width":140},
   {"prop":"itemName","label":"物料名称","width":200},
   {"prop":"colorName","label":"颜色","width":120},
   {"prop":"vdColorCode","label":"供应商色号","width":130},
   {"prop":"itemPrice","label":"调价后价格","width":120},
   {"prop":"prevItemPrice","label":"调价前价格","width":120},
   {"prop":"priceDiff","label":"价差","width":110,"summable":true},
   {"prop":"taxPoint","label":"税点","width":90},
   {"prop":"startDate","label":"新价起","width":130},
   {"prop":"endDate","label":"新价止","width":130},
   {"prop":"oldStartDate","label":"旧价起","width":130},
   {"prop":"oldEndDate","label":"旧价止","width":130},
   {"prop":"createDate","label":"调价日期","width":170}]',
 'createDate DESC', 1, 1,
 '原口径：已审物料价格与同供应商物料上一条已审价对比，仅列价格变化的调价记录',
 'system', NOW());
