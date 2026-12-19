-- ============================================================
-- 供应商门户报表定义（原 Areas/VD 的报表类功能）
--
-- 数据范围：所有报表都带必填参数 :vdId，由门户前端从
-- VdScopeResolver.requireVdId() 拿到后传入，供应商只能看到自己的数据。
-- 原系统靠 Where_Vd() 在数据层强制，这里用参数 + 门户端点封装等价实现。
-- ============================================================

-- ------------------------------------------------------------
-- 25. 生产进度报表(供应商)  /VD/RptPdcSch/index
--     原：SELECT * FROM V_PDC_Sch（视图已丢失）
--     语义：按订单行列出「要求入库日 / 已入库 / 进度状态」
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'VD_PDC_SCH';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-vd-pdc-sch', 'VD_PDC_SCH', '生产进度报表(供应商)', 'vd', '/VD/RptPdcSch/index',
 'SELECT p.OrderNum AS orderNum,
         p.OrderCategory AS orderCategory,
         p.OrderStatus AS orderStatus,
         sk.ItemSkc AS itemSkc,
         sk.ItemSpu AS itemSpu,
         sk.ItemName AS itemName,
         c.Name AS colorName,
         pl.Qty_Total AS poQty,
         IFNULL(sto.storedQty, 0) AS storedQty,
         CASE WHEN IFNULL(pl.Qty_Total,0) = 0 THEN 0
              ELSE ROUND(IFNULL(sto.storedQty,0) * 100.0 / pl.Qty_Total, 1)
         END AS storedPercent,
         pl.NewReqStorageDate AS reqStorageDate,
         mer.CutDate AS cutDate,
         mer.TailorDate AS tailorDate,
         mer.EstimatedDeliveryDate AS estDeliveryDate,
         mer.MtrActualReadyDate AS mtrReadyDate,
         p.Merchandiser AS merchandiser
  FROM PDC_OrderAllot oa
  JOIN PO_ProductHeader p ON p.OrderNum = oa.OrderNum
  JOIN PO_ProductLine pl ON pl.HeadId = p.HeadId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
  LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
  LEFT JOIN PDC_MerchandiserInfo mer ON mer.PoProductLineId = pl.LineId
  LEFT JOIN (
      SELECT PoProductLineId, SUM(IFNULL(Qty_Total,0)) AS storedQty
      FROM PDC_StorageOrderLine GROUP BY PoProductLineId
  ) sto ON sto.PoProductLineId = pl.LineId
  WHERE oa.VdId = :vdId
    AND (:orderNum IS NULL OR p.OrderNum LIKE :orderNum)',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":true},
   {"name":"orderNum","label":"制单号","type":"text","required":false}]',
 '[{"prop":"orderNum","label":"制单号","width":160},
   {"prop":"orderCategory","label":"订单类别","width":110},
   {"prop":"orderStatus","label":"订单状态","width":100},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"itemName","label":"商品名称","width":180},
   {"prop":"colorName","label":"颜色","width":110},
   {"prop":"poQty","label":"下单量","width":110,"summable":true},
   {"prop":"storedQty","label":"已入库","width":110,"summable":true},
   {"prop":"storedPercent","label":"入库进度%","width":120},
   {"prop":"reqStorageDate","label":"要求入库日","width":130},
   {"prop":"mtrReadyDate","label":"面料齐备日","width":130},
   {"prop":"cutDate","label":"开裁日","width":130},
   {"prop":"tailorDate","label":"车缝日","width":130},
   {"prop":"estDeliveryDate","label":"预计交货","width":130},
   {"prop":"merchandiser","label":"跟单员","width":110}]',
 'orderNum ASC', 1, 1,
 '原查 V_PDC_Sch（已丢失）；按订单行 + 入库汇总重写，进度=已入库/下单量',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 26. 成品入库明细查询(含金额)  —— 门户版（原 /vd/RptPdcStorageOrder/index）
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'VD_STORAGE_ORDER';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-vd-storage-order', 'VD_STORAGE_ORDER', '成品入库明细(供应商)', 'vd', '/vd/RptPdcStorageOrder/index',
 'SELECT h.OrderNum AS storageOrderNum,
         h.StorageCategory AS storageCategory,
         ph.OrderNum AS poOrderNum,
         sk.ItemSkc AS itemSkc,
         sk.ItemName AS itemName,
         c.Name AS colorName,
         l.Qty_Total AS qtyTotal,
         pl.PoUnitPrice AS unitPrice,
         ROUND(IFNULL(l.Qty_Total,0) * IFNULL(pl.PoUnitPrice,0), 2) AS amount,
         h.CreateDate AS storageDate
  FROM PDC_StorageOrderLine l
  JOIN PDC_StorageOrderHeader h ON h.HeadId = l.HeadId
  JOIN PO_ProductLine pl ON pl.LineId = l.PoProductLineId
  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
  JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
  LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
  LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
  WHERE oa.VdId = :vdId
    AND (:orderNum IS NULL OR ph.OrderNum LIKE :orderNum)
    AND (:dateFrom IS NULL OR h.CreateDate >= :dateFrom)
    AND (:dateTo IS NULL OR h.CreateDate <= :dateTo)',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":true},
   {"name":"orderNum","label":"制单号","type":"text","required":false},
   {"name":"dateFrom","label":"入库日期从","type":"date","required":false},
   {"name":"dateTo","label":"入库日期至","type":"date","required":false}]',
 '[{"prop":"storageOrderNum","label":"入库单号","width":160},
   {"prop":"storageCategory","label":"入库类别","width":110},
   {"prop":"poOrderNum","label":"制单号","width":160},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"itemName","label":"商品名称","width":180},
   {"prop":"colorName","label":"颜色","width":110},
   {"prop":"qtyTotal","label":"入库数量","width":110,"summable":true},
   {"prop":"unitPrice","label":"单价","width":100},
   {"prop":"amount","label":"入库金额","width":130,"summable":true},
   {"prop":"storageDate","label":"入库时间","width":170}]',
 'storageDate DESC', 1, 1,
 '门户版成品入库明细；金额=数量×采购单价',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 27. 入库预约+收货+检验报表  /VD/RptPdcRTQ/index
--     原口径：预约(Reserve) + 收货(TakeDelivery) + 质检(QualityCheck) 三段串联
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'VD_PDC_RTQ';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-vd-pdc-rtq', 'VD_PDC_RTQ', '入库预约+收货+检验报表', 'vd', '/VD/RptPdcRTQ/index',
 'SELECT h.OrderNum AS reserveOrderNum,
         h.RelOrderNum AS poOrderNum,
         sk.ItemSkc AS itemSkc,
         sk.ItemName AS itemName,
         c.Name AS colorName,
         pl.Qty_Total AS poQty,
         rl.ReserveQty AS reserveQty,
         CASE WHEN IFNULL(rl.IsUrgent,0) = 1 THEN ''是'' ELSE ''否'' END AS isUrgent,
         rl.ReserveReturnDate AS reserveReturnDate,
         td.TakeDeliveryDate AS takeDeliveryDate,
         td.TakeDeliveryUser AS takeDeliveryUser,
         IFNULL(td.Qty_Total,0) AS deliveryQty,
         qc.CheckDate AS checkDate,
         qc.CheckUser AS checkUser,
         qc.CheckQty AS checkQty,
         qc.DefectiveQty AS defectiveQty,
         CASE WHEN IFNULL(qc.CheckQty,0) = 0 THEN NULL
              ELSE ROUND(IFNULL(qc.DefectiveQty,0) * 100.0 / qc.CheckQty, 2)
         END AS defectivePercent
  FROM PDC_ReserveStorageHeader h
  JOIN PDC_OrderAllot oa ON oa.OrderNum = h.RelOrderNum
  LEFT JOIN PDC_ReserveStorageLine rl ON rl.HeadId = h.HeadId
  LEFT JOIN PO_ProductLine pl ON pl.LineId = rl.PoProductLineId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = rl.PoItemSkcId
  LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
  LEFT JOIN PDC_TakeDelivery td ON td.PdcReserveStorageLineId = rl.LineId
  LEFT JOIN PDC_TakeDeliveryQualityCheck qc ON qc.PdcTakeDeliveryId = td.Id
  WHERE oa.VdId = :vdId
    AND (:orderNum IS NULL OR h.RelOrderNum LIKE :orderNum)
    AND (:dateFrom IS NULL OR h.CreateDate >= :dateFrom)
    AND (:dateTo IS NULL OR h.CreateDate <= :dateTo)',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":true},
   {"name":"orderNum","label":"制单号","type":"text","required":false},
   {"name":"dateFrom","label":"预约日期从","type":"date","required":false},
   {"name":"dateTo","label":"预约日期至","type":"date","required":false}]',
 '[{"prop":"reserveOrderNum","label":"预约单号","width":160},
   {"prop":"poOrderNum","label":"制单号","width":160},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"itemName","label":"商品名称","width":180},
   {"prop":"colorName","label":"颜色","width":110},
   {"prop":"poQty","label":"下单量","width":110,"summable":true},
   {"prop":"reserveQty","label":"预约量","width":110,"summable":true},
   {"prop":"isUrgent","label":"加急","width":80},
   {"prop":"reserveReturnDate","label":"预约回货日","width":130},
   {"prop":"takeDeliveryDate","label":"收货日","width":130},
   {"prop":"takeDeliveryUser","label":"收货人","width":110},
   {"prop":"deliveryQty","label":"收货量","width":110,"summable":true},
   {"prop":"checkDate","label":"检验日期","width":130},
   {"prop":"checkUser","label":"检验人","width":110},
   {"prop":"checkQty","label":"检验量","width":110,"summable":true},
   {"prop":"defectiveQty","label":"次品量","width":110,"summable":true},
   {"prop":"defectivePercent","label":"次品率%","width":110}]',
 'reserveOrderNum DESC', 1, 1,
 '原报表串联预约/收货/质检三段；按新库 PDC_ReserveStorage/PDC_TakeDelivery/PDC_TakeDeliveryQualityCheck 重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 28. 入库前退货报表  /vd/RptPdcStorageReturn/index
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'VD_STORAGE_RETURN';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-vd-storage-return', 'VD_STORAGE_RETURN', '入库前退货报表(供应商)', 'vd', '/vd/RptPdcStorageReturn/index',
 'SELECT h.OrderNum AS returnOrderNum,
         ph.OrderNum AS poOrderNum,
         sk.ItemSkc AS itemSkc,
         sk.ItemName AS itemName,
         c.Name AS colorName,
         l.Qty_Total AS returnQty,
         h.Remark AS remark,
         h.CreateDate AS returnDate
  FROM PDC_StorageReturnLine l
  JOIN PDC_StorageReturnHeader h ON h.HeadId = l.HeadId
  LEFT JOIN PDC_ReserveStorageHeader rh ON rh.HeadId = h.PdcReserveStorageId
  LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = rh.RelOrderNum
  LEFT JOIN PO_ProductHeader ph ON ph.OrderNum = rh.RelOrderNum
  LEFT JOIN PDC_ReserveStorageLine rl ON rl.LineId = l.PdcReserveStorageLineId
  LEFT JOIN PO_ProductLine pl ON pl.LineId = rl.PoProductLineId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
  LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
  WHERE oa.VdId = :vdId
    AND (:orderNum IS NULL OR rh.RelOrderNum LIKE :orderNum)
    AND (:dateFrom IS NULL OR h.CreateDate >= :dateFrom)
    AND (:dateTo IS NULL OR h.CreateDate <= :dateTo)',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":true},
   {"name":"orderNum","label":"制单号","type":"text","required":false},
   {"name":"dateFrom","label":"退货日期从","type":"date","required":false},
   {"name":"dateTo","label":"退货日期至","type":"date","required":false}]',
 '[{"prop":"returnOrderNum","label":"退货单号","width":160},
   {"prop":"poOrderNum","label":"制单号","width":160},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"itemName","label":"商品名称","width":180},
   {"prop":"colorName","label":"颜色","width":110},
   {"prop":"returnQty","label":"退货数量","width":110,"summable":true},
   {"prop":"remark","label":"备注","width":200},
   {"prop":"returnDate","label":"退货时间","width":170}]',
 'returnDate DESC', 1, 1,
 '按 PDC_StorageReturnHeader/Line 关联预约单与制单号重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 29. FOB采购单查询  /VD/RptPdcFobOrder/Index
--     原口径：FOB 单号 + 关联大货订单
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'VD_FOB_ORDER';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-vd-fob-order', 'VD_FOB_ORDER', 'FOB采购单查询(供应商)', 'vd', '/VD/RptPdcFobOrder/Index',
 'SELECT f.Id AS fobId,
         f.OrderNum AS fobOrderNum,
         ph.OrderNum AS poOrderNum,
         ph.OrderCategory AS orderCategory,
         ph.OrderStatus AS orderStatus,
         sk.ItemSkc AS itemSkc,
         sk.ItemName AS itemName,
         pl.Qty_Total AS qtyTotal,
         pl.PoUnitPrice AS unitPrice,
         ROUND(IFNULL(pl.Qty_Total,0) * IFNULL(pl.PoUnitPrice,0), 2) AS amount,
         ph.CreateDate AS poDate,
         f.Remark AS remark
  FROM PDC_FOB f
  JOIN PO_ProductHeader ph ON ph.OrderNum = f.OrderNum
  JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
  LEFT JOIN PO_ProductLine pl ON pl.HeadId = ph.HeadId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
  WHERE oa.VdId = :vdId
    AND (:orderNum IS NULL OR f.OrderNum LIKE :orderNum)',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":true},
   {"name":"orderNum","label":"FOB单号","type":"text","required":false}]',
 '[{"prop":"fobOrderNum","label":"FOB单号","width":160},
   {"prop":"poOrderNum","label":"制单号","width":160},
   {"prop":"orderCategory","label":"订单类别","width":110},
   {"prop":"orderStatus","label":"订单状态","width":100},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"itemName","label":"商品名称","width":180},
   {"prop":"qtyTotal","label":"数量","width":110,"summable":true},
   {"prop":"unitPrice","label":"单价","width":100},
   {"prop":"amount","label":"金额","width":130,"summable":true},
   {"prop":"poDate","label":"下单日期","width":170},
   {"prop":"remark","label":"备注","width":200}]',
 'fobOrderNum DESC', 1, 1,
 'PDC_FOB 表仅存单号，按 OrderNum 关联大货订单',
 NOW(), NOW());
