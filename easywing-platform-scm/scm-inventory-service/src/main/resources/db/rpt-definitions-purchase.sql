-- ============================================================
-- 采购域报表定义（原 PO 域迁移）
--
-- 原 4 个采购查询页均依赖已丢失的视图/函数
--   （F_BASE_GetBrandNameById、F_BASE_ColorInfo、V_* 视图）
-- 这里按业务语义用新库实表重写。
-- ============================================================

-- ------------------------------------------------------------
-- 15. 大货采购报表  /PO/RptProduct/index
--     语义：采购单按款号/SKC 汇总下单量、金额与进度
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PO_RPT_PRODUCT';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-po-rpt-product', 'PO_RPT_PRODUCT', '大货采购报表', 'purchase', '/PO/RptProduct/index',
 'SELECT p.OrderNum          AS orderNum,
         p.OrderCategory     AS orderCategory,
         p.OrderStatus       AS orderStatus,
         p.SkcCountTotal     AS skcCount,
         p.PoQtyTotal        AS poQty,
         p.CutQtyTotal       AS cutQty,
         p.ReqStorageDateMin AS reqStorageDateMin,
         p.ReqStorageDateMax AS reqStorageDateMax,
         p.ProcessCategory   AS processCategory,
         p.Merchandiser      AS merchandiser,
         v.VdShortName       AS vdShortName,
         p.CreateDate        AS orderDate,
         CASE WHEN IFNULL(p.PoQtyTotal, 0) = 0 THEN 0
              ELSE ROUND(IFNULL(p.CutQtyTotal, 0) * 100.0 / p.PoQtyTotal, 1)
         END AS cutPercent
  FROM PO_ProductHeader p
  LEFT JOIN VD_Vendor v ON v.Id = p.PoVdId
  WHERE (:orderNum IS NULL OR p.OrderNum LIKE :orderNum)
    AND (:orderCategory IS NULL OR p.OrderCategory = :orderCategory)
    AND (:merchandiser IS NULL OR p.Merchandiser LIKE :merchandiser)
    AND (:dateFrom IS NULL OR p.CreateDate >= :dateFrom)
    AND (:dateTo IS NULL OR p.CreateDate <= :dateTo)',
 '[{"name":"orderNum","label":"订单号","type":"text","required":false},
   {"name":"orderCategory","label":"订单类别","type":"text","required":false},
   {"name":"merchandiser","label":"跟单员","type":"text","required":false},
   {"name":"dateFrom","label":"下单日期从","type":"date","required":false},
   {"name":"dateTo","label":"下单日期至","type":"date","required":false}]',
 '[{"prop":"orderNum","label":"订单号","width":160},
   {"prop":"orderCategory","label":"订单类别","width":100},
   {"prop":"orderStatus","label":"订单状态","width":100},
   {"prop":"skcCount","label":"SKC数","width":90,"summable":true},
   {"prop":"poQty","label":"下单数量","width":120,"summable":true},
   {"prop":"cutQty","label":"裁剪数量","width":120,"summable":true},
   {"prop":"cutPercent","label":"裁剪完成率%","width":120},
   {"prop":"reqStorageDateMin","label":"要求入库起","width":130},
   {"prop":"reqStorageDateMax","label":"要求入库止","width":130},
   {"prop":"processCategory","label":"工艺类别","width":120},
   {"prop":"merchandiser","label":"跟单员","width":110},
   {"prop":"vdShortName","label":"供应商","width":170},
   {"prop":"orderDate","label":"下单时间","width":150}]',
 'orderDate DESC', 1, 1,
 '原报表依赖已丢失的视图与自定义函数；按 PO_ProductHeader 重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 16. 大货面料周期报表  /PO/RptItemMtrCycle/index
--     原：设计款号 → SKC → 大货BOM主面料 → 供应商物料 → 下单周期
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PO_ITEM_MTR_CYCLE';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-po-item-mtr-cycle', 'PO_ITEM_MTR_CYCLE', '大货面料周期报表', 'purchase', '/PO/RptItemMtrCycle/index',
 'SELECT ds.DesignCode        AS designCode,
         ds.DesignYear        AS designYear,
         ds.DesignSeason      AS designSeason,
         ds.Band              AS band,
         sk.ItemSpu           AS itemSpu,
         sk.ItemSkc           AS itemSkc,
         CONCAT(IFNULL(ds.DesignCode,''''), ''_'', IFNULL(sk.ItemSpu,'''')) AS itemSpuSkc,
         c.Name               AS colorName,
         c.Code               AS colorCode,
         m.MtrCode            AS mtrCode,
         m.MtrName            AS mtrName,
         mv.OrderCycle        AS produceCycle,
         mv.OrderMinQty       AS orderMinQty,
         m.MtrCode            AS vdMtrCode,
         v.VdShortName        AS vdShortName
  FROM DS_ItemSkc sk
  JOIN DS_Design ds ON ds.Id = sk.DsId
  LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
  JOIN DS_ItemBomHeader ibh ON ibh.ItemSkcId = sk.Id
  JOIN DS_ItemBomLine ibl ON ibl.HeadId = ibh.HeadId AND ibl.MtrCatagory = ''主面料''
  LEFT JOIN MTR_VdMateriel mv ON mv.Id = ibl.VdMtrId
  LEFT JOIN MTR_Materiel m ON m.Id = IFNULL(mv.S_MtrCodeId, ibl.MtrCodeId)
  LEFT JOIN VD_Vendor v ON v.Id = mv.VdId
  WHERE (:designCode IS NULL OR ds.DesignCode LIKE :designCode)
    AND (:itemSkc IS NULL OR sk.ItemSkc LIKE :itemSkc)
    AND (:designYear IS NULL OR ds.DesignYear = :designYear)',
 '[{"name":"designCode","label":"设计款号","type":"text","required":false},
   {"name":"itemSkc","label":"款号","type":"text","required":false},
   {"name":"designYear","label":"年份","type":"text","required":false}]',
 '[{"prop":"designCode","label":"设计款号","width":140},
   {"prop":"designYear","label":"年份","width":80},
   {"prop":"designSeason","label":"季节","width":80},
   {"prop":"band","label":"波段","width":80},
   {"prop":"itemSpu","label":"SPU","width":130},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"colorName","label":"颜色","width":110},
   {"prop":"colorCode","label":"颜色编码","width":100},
   {"prop":"mtrCode","label":"物料编码","width":130},
   {"prop":"mtrName","label":"物料名称","width":180},
   {"prop":"produceCycle","label":"生产周期(天)","width":120,"summable":true},
   {"prop":"orderMinQty","label":"起订量","width":100,"summable":true},
   {"prop":"vdMtrCode","label":"供应商物料编码","width":150},
   {"prop":"vdShortName","label":"供应商","width":170}]',
 'designCode ASC', 1, 1,
 '原报表依赖已丢失的视图与 F_BASE_ColorInfo；按 SKC→大货BOM→主面料→供应商物料重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 17. 开发数据统计报表  /PO/RptMtrDevdata/index
--     语义：开发BOM物料用量与成本的统计
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PO_MTR_DEV_DATA';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-po-mtr-dev-data', 'PO_MTR_DEV_DATA', '开发数据统计报表', 'purchase', '/PO/RptMtrDevdata/index',
 'SELECT ds.DesignCode        AS designCode,
         ds.DesignYear        AS designYear,
         ds.DesignSeason      AS designSeason,
         c.Name               AS colorName,
         h.Category           AS category,
         h.BomStatus          AS bomStatus,
         l.MtrCatagory        AS mtrCatagory,
         m.MtrCode            AS mtrCode,
         m.MtrName            AS mtrName,
         m.MtrUnit            AS mtrUnit,
         l.ItemUseNum         AS itemUseNum,
         l.Wastage            AS wastage,
         ROUND(IFNULL(l.ItemUseNum,0) * (1 + IFNULL(l.Wastage,0) / 100), 3) AS useNumWithWastage,
         mv.S_DevPrice        AS devPrice,
         ROUND(IFNULL(l.ItemUseNum,0) * (1 + IFNULL(l.Wastage,0) / 100)
               * IFNULL(mv.S_DevPrice,0), 2) AS amount
  FROM DS_DevBomLine l
  JOIN DS_DevBomHeader h ON h.HeadId = l.HeadId
  LEFT JOIN DS_Design ds ON ds.Id = h.DsId
  LEFT JOIN BASE_Color c ON c.Id = h.ColorId
  LEFT JOIN MTR_Materiel m ON m.Id = l.MtrCodeId
  LEFT JOIN MTR_VdMateriel mv ON mv.Id = l.VdMtrId
  WHERE (:designCode IS NULL OR ds.DesignCode LIKE :designCode)
    AND (:mtrCatagory IS NULL OR l.MtrCatagory = :mtrCatagory)
    AND (:designYear IS NULL OR ds.DesignYear = :designYear)',
 '[{"name":"designCode","label":"设计款号","type":"text","required":false},
   {"name":"mtrCatagory","label":"物料类别","type":"text","required":false},
   {"name":"designYear","label":"年份","type":"text","required":false}]',
 '[{"prop":"designCode","label":"设计款号","width":140},
   {"prop":"designYear","label":"年份","width":80},
   {"prop":"designSeason","label":"季节","width":80},
   {"prop":"colorName","label":"颜色","width":110},
   {"prop":"category","label":"样板类别","width":110},
   {"prop":"bomStatus","label":"BOM状态","width":100},
   {"prop":"mtrCatagory","label":"物料类别","width":110},
   {"prop":"mtrCode","label":"物料编码","width":130},
   {"prop":"mtrName","label":"物料名称","width":180},
   {"prop":"mtrUnit","label":"单位","width":80},
   {"prop":"itemUseNum","label":"用量","width":100,"summable":true},
   {"prop":"wastage","label":"损耗%","width":90},
   {"prop":"useNumWithWastage","label":"含损耗用量","width":120,"summable":true},
   {"prop":"devPrice","label":"开发价","width":100},
   {"prop":"amount","label":"金额","width":130,"summable":true}]',
 'designCode ASC', 1, 1,
 '开发BOM用量×开发价统计；原报表依赖已丢失的视图',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 18. 大货无效面料明细  /PO/RptItemMtrReview/Index
--     原语义：面料评审状态与采购限额监控
--     新库无评审明细表，按「评审状态 + 月采购限额」可用的字段重写
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'PO_ITEM_MTR_REVIEW';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-po-item-mtr-review', 'PO_ITEM_MTR_REVIEW', '大货无效面料明细', 'purchase', '/PO/RptItemMtrReview/Index',
 'SELECT ds.DesignCode       AS designCode,
         ds.DesignYear       AS designYear,
         ds.DesignSeason     AS designSeason,
         ds.CreateDate       AS dsCreateDate,
         sk.ItemSpu          AS itemSpu,
         sk.ItemSkc          AS itemSkc,
         c.Name              AS colorName,
         c.Code              AS colorCode,
         m.MtrCode           AS mtrCode,
         m.MtrName           AS mtrName,
         m.MtrCode           AS vdMtrCode,
         mv.VdColorCode      AS vdColorCode,
         mv.CheckStatus      AS checkStatus,
         mv.CheckRemark      AS checkRemark,
         mv.IsNoReqCheck     AS isNoReqCheck,
         mv.IsEnabled        AS isEnabled,
         v.VdShortName       AS vdShortName,
         v.MthCapacityAvgOfMtrPoAmt AS monthlyPoLimit,
         mv.S_DevPrice       AS devPrice
  FROM MTR_VdMateriel mv
  LEFT JOIN MTR_Materiel m ON m.Id = mv.S_MtrCodeId
  LEFT JOIN VD_Vendor v ON v.Id = mv.VdId
  LEFT JOIN DS_ItemBomLine ibl ON ibl.VdMtrId = mv.Id
  LEFT JOIN DS_ItemBomHeader ibh ON ibh.HeadId = ibl.HeadId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = ibh.ItemSkcId
  LEFT JOIN DS_Design ds ON ds.Id = sk.DsId
  LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
  WHERE (:checkStatus IS NULL OR mv.CheckStatus = :checkStatus)
    AND (:designCode IS NULL OR ds.DesignCode LIKE :designCode)
    AND (:vdShortName IS NULL OR v.VdShortName LIKE :vdShortName)',
 '[{"name":"checkStatus","label":"评审状态","type":"text","required":false},
   {"name":"designCode","label":"设计款号","type":"text","required":false},
   {"name":"vdShortName","label":"供应商","type":"text","required":false}]',
 '[{"prop":"designCode","label":"设计款号","width":140},
   {"prop":"designYear","label":"年份","width":80},
   {"prop":"designSeason","label":"季节","width":80},
   {"prop":"itemSpu","label":"SPU","width":130},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"colorName","label":"颜色","width":110},
   {"prop":"mtrCode","label":"物料编码","width":130},
   {"prop":"mtrName","label":"物料名称","width":180},
   {"prop":"vdMtrCode","label":"供应商物料编码","width":150},
   {"prop":"vdColorCode","label":"供应商色号","width":130},
   {"prop":"checkStatus","label":"评审状态","width":110},
   {"prop":"checkRemark","label":"评审备注","width":200},
   {"prop":"isNoReqCheck","label":"免检","width":80},
   {"prop":"vdShortName","label":"供应商","width":170},
   {"prop":"monthlyPoLimit","label":"月采购限额","width":130,"summable":true},
   {"prop":"devPrice","label":"开发价","width":100}]',
 'designCode ASC', 1, 1,
 '原报表用 BASE_Config 参数化月限额；新库直接取供应商的 MthCapacityAvgOfMtrPoAmt',
 NOW(), NOW());
