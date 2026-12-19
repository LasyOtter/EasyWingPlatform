-- ============================================================
-- 物料管理域报表定义（原 MTR/InvTransaction 迁移）
-- 原依赖已丢失的 F_MTR_GetWarehouse（按仓库 Id 取两级名称），
-- 这里改为自关联 MTR_Warehouse（ParentId）拼「上级-本级」。
-- ============================================================

-- ------------------------------------------------------------
-- 24. 库存异动报表  /mtr/InvTransaction/index
--     口径：以物料流水 MTR_Transaction 为主干
--       1) 按 TransactionType 翻译异动类型（1~8）
--       2) 单号按来源单据类型分别取（采购接收/出库单/盘点单/调拨单）
--       3) 仓库按来源行取；调拨出/入库分别取调出/调入仓
--       4) 回联 MTR_Inventory 显示当前结存
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'MTR_INV_TRANSACTION';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-mtr-inv-transaction', 'MTR_INV_TRANSACTION', '库存异动报表', 'material', '/mtr/InvTransaction/index',
 'SELECT x.transDate AS transDate,
         x.transType AS transType,
         x.transQty AS transQty,
         x.orderNum AS orderNum,
         x.itemCode AS itemCode,
         x.mtrName AS mtrName,
         x.colorName AS colorName,
         x.mtrUnit AS mtrUnit,
         x.warehouseName AS warehouseName,
         x.stockQty AS stockQty,
         x.vdShortName AS vdShortName,
         x.remark AS remark,
         x.createBy AS createBy
  FROM (
    SELECT tr.CreateDate AS transDate,
           CASE tr.TransactionType
                WHEN 1 THEN ''采购入库'' WHEN 2 THEN ''正常出库'' WHEN 3 THEN ''余料入库''
                WHEN 4 THEN ''盘盈入库'' WHEN 5 THEN ''盘亏出库'' WHEN 6 THEN ''调拨出库''
                WHEN 7 THEN ''调拨入库'' WHEN 8 THEN ''赠品入库''
                ELSE CONCAT(''类型'', tr.TransactionType) END AS transType,
           tr.TransactionQty AS transQty,
           COALESCE(mrh.OrderNum, tmoh.OrderNum, qh.OrderNum, tfh.OrderNum) AS orderNum,
           mc.ItemCode AS itemCode,
           m.MtrName AS mtrName,
           mc.ItemName AS colorName,
           m.MtrUnit AS mtrUnit,
           CASE WHEN w1.WarehouseName IS NULL THEN NULL
                WHEN w0.WarehouseName IS NULL THEN w1.WarehouseName
                ELSE CONCAT(w0.WarehouseName, ''-'', w1.WarehouseName) END AS warehouseName,
           IFNULL(inv.Qty, 0) AS stockQty,
           v.VdShortName AS vdShortName,
           tr.Remark AS remark,
           tr.CreateBy AS createBy
    FROM MTR_Transaction tr
    LEFT JOIN PO_StorageQualityHeader sqh ON sqh.HeadId = tr.SourceHeadId
    LEFT JOIN PO_MtrReceiveHeader mrh ON mrh.HeadId = sqh.PoMtrReceiveId
    LEFT JOIN PO_StorageQualityLine sl ON sl.LineId = tr.SourceLineId
    LEFT JOIN MTR_TakeMtrOutHeader tmoh ON tmoh.HeadId = tr.SourceHeadId
    LEFT JOIN MTR_TakeMtrOutLine tml ON tml.LineId = tr.SourceLineId
    LEFT JOIN MTR_QtyCheckHeader qh ON qh.HeadId = tr.SourceHeadId
    LEFT JOIN MTR_QtyCheckLine ql ON ql.LineId = tr.SourceLineId
    LEFT JOIN MTR_InvTransferHeader tfh ON tfh.HeadId = tr.SourceHeadId
    LEFT JOIN MTR_Warehouse w1 ON w1.Id = COALESCE(sl.WarehouseId, tml.WarehouseId, ql.WarehouseId,
                                      CASE tr.TransactionType WHEN 6 THEN tfh.WarehouseIdOut
                                                              WHEN 7 THEN tfh.WarehouseIdIn END)
    LEFT JOIN MTR_Warehouse w0 ON w0.Id = w1.ParentId
    LEFT JOIN MTR_MaterielCode mc ON mc.Id = tr.MtrCodeId
    LEFT JOIN MTR_Materiel m ON m.Id = mc.MtrId
    LEFT JOIN MTR_VdMateriel vm ON vm.Id = mc.DefaultVdMtrId
    LEFT JOIN VD_Vendor v ON v.Id = vm.VdId
    LEFT JOIN (
        SELECT OrgId, OrganizationId, MtrCodeId, WarehouseLocationId, SUM(IFNULL(Quantity, 0)) AS Qty
        FROM MTR_Inventory
        GROUP BY OrgId, OrganizationId, MtrCodeId, WarehouseLocationId
    ) inv ON inv.MtrCodeId = tr.MtrCodeId
         AND (inv.OrgId <=> tr.OrgId)
         AND (inv.OrganizationId <=> tr.OrganizationId)
         AND (inv.WarehouseLocationId <=> w1.Id)
    WHERE (:mtrCode IS NULL OR mc.ItemCode LIKE :mtrCode)
      AND (:mtrName IS NULL OR m.MtrName LIKE :mtrName)
      AND (:transType IS NULL OR tr.TransactionType = :transType)
      AND (:dateFrom IS NULL OR tr.CreateDate >= :dateFrom)
      AND (:dateTo IS NULL OR tr.CreateDate <= :dateTo)
  ) x',
 '[{"name":"mtrCode","label":"物料编码","type":"text","required":false},
   {"name":"mtrName","label":"物料名称","type":"text","required":false},
   {"name":"transType","label":"异动类型(1-8)","type":"number","required":false},
   {"name":"dateFrom","label":"异动日期从","type":"date","required":false},
   {"name":"dateTo","label":"异动日期至","type":"date","required":false}]',
 '[{"prop":"transDate","label":"异动时间","width":150},
   {"prop":"transType","label":"异动类型","width":110},
   {"prop":"transQty","label":"异动数量","width":110,"summable":true},
   {"prop":"orderNum","label":"工单号/单号","width":160},
   {"prop":"itemCode","label":"物料编码","width":140},
   {"prop":"mtrName","label":"物料名称","width":180},
   {"prop":"colorName","label":"颜色","width":120},
   {"prop":"mtrUnit","label":"单位","width":80},
   {"prop":"warehouseName","label":"仓库","width":180},
   {"prop":"stockQty","label":"当前结存","width":110,"summable":true},
   {"prop":"vdShortName","label":"供应商","width":170},
   {"prop":"remark","label":"备注","width":200},
   {"prop":"createBy","label":"操作人","width":100}]',
 'transDate DESC', 1, 1,
 '原报表依赖已丢失的 F_MTR_GetWarehouse；仓库名改为 ParentId 自关联取「上级-本级」',
 NOW(), NOW());
