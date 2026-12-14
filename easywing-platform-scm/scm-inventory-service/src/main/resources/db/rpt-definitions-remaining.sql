-- ============================================================
-- 剩余报表定义：在途、入库月维度、延期率、生产周期、采购明细/进度、产前准备、订单分配、异常率
-- 在途口径：已下单量 - 已入库量；金额按采购单价估算。
-- ============================================================

DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_TRANSIT_SKC';
INSERT INTO Rpt_Definition
(Id,DefCode,DefName,DomainCode,SourceMenuUrl,SqlText,ParamSchema,ColumnSchema,DefaultSort,SupportExport,Enabled,Remark,CreateBy,CreateDate)
VALUES ('rpt-def-pdc-transit-skc','PDC_TRANSIT_SKC','在途数(按SKC)','production','/rpt/PdcTransitSkc/index',
 'SELECT t.itemSpu AS itemSpu, t.itemSkc AS itemSkc, t.itemName AS itemName, t.colorName AS colorName,
         SUM(t.poQty) AS poQty, SUM(t.storedQty) AS storedQty,
         SUM(t.poQty) - SUM(t.storedQty) AS transitQty,
         SUM(ROUND((t.poQty - t.storedQty) * IFNULL(t.unitPrice,0),2)) AS transitAmt,
         MAX(t.lastPoDate) AS lastPoDate
  FROM (
    SELECT sk.ItemSpu AS itemSpu, sk.ItemSkc AS itemSkc, sk.ItemName AS itemName,
           c.Name AS colorName, IFNULL(pl.Qty_Total,0) AS poQty,
           IFNULL(sto.storedQty,0) AS storedQty, pl.PoUnitPrice AS unitPrice, ph.CreateDate AS lastPoDate
    FROM PO_ProductLine pl
    JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
    LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
    LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
    LEFT JOIN (
      SELECT PoProductLineId, SUM(IFNULL(Qty_Total,0)) AS storedQty
      FROM PDC_StorageOrderLine GROUP BY PoProductLineId
    ) sto ON sto.PoProductLineId = pl.LineId
    WHERE ph.OrderStatus IN (0,1)
      AND (:itemSpu IS NULL OR sk.ItemSpu LIKE :itemSpu)
      AND (:vdId IS NULL OR EXISTS (SELECT 1 FROM PDC_OrderAllot oa WHERE oa.OrderNum = ph.OrderNum AND oa.VdId = :vdId))
  ) t
  GROUP BY t.itemSpu, t.itemSkc, t.itemName, t.colorName',
 '[{"name":"itemSpu","label":"SPU","type":"text","required":false},{"name":"vdId","label":"供应商ID","type":"text","required":false}]',
 '[{"prop":"itemSpu","label":"SPU","width":140},{"prop":"itemSkc","label":"款号","width":140},{"prop":"itemName","label":"商品名称","width":180},{"prop":"colorName","label":"颜色","width":110},{"prop":"poQty","label":"下单量","width":110,"summable":true},{"prop":"storedQty","label":"已入库","width":110,"summable":true},{"prop":"transitQty","label":"在途量","width":110,"summable":true},{"prop":"transitAmt","label":"在途金额","width":130,"summable":true},{"prop":"lastPoDate","label":"最后下单日","width":150}]',
 'itemSpu ASC',1,1,'在途=下单量-已入库量，按SKC汇总',NOW(),NOW());

DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_STORAGE_BY_VENDOR_MONTH';
INSERT INTO Rpt_Definition
(Id,DefCode,DefName,DomainCode,SourceMenuUrl,SqlText,ParamSchema,ColumnSchema,DefaultSort,SupportExport,Enabled,Remark,CreateBy,CreateDate)
VALUES ('rpt-def-pdc-storage-vendor-month','PDC_STORAGE_BY_VENDOR_MONTH','入库报表(供应商+月份)','production','/RPT/PdcStorageByVendorMonth/Index',
 'SELECT DATE_FORMAT(h.CreateDate,''%Y-%m'') AS storageMth,
         v.VdShortName AS vdShortName,
         COUNT(DISTINCT h.HeadId) AS storageOrders,
         SUM(IFNULL(l.Qty_Total,0)) AS qtyTotal,
         SUM(ROUND(IFNULL(l.Qty_Total,0)*IFNULL(pl.PoUnitPrice,0),2)) AS amount
  FROM PDC_StorageOrderHeader h
  JOIN PDC_StorageOrderLine l ON l.HeadId = h.HeadId
  JOIN PO_ProductLine pl ON pl.LineId = l.PoProductLineId
  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
  LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
  LEFT JOIN VD_Vendor v ON v.Id = oa.VdId
  WHERE (:vdId IS NULL OR oa.VdId = :vdId)
    AND (:dateFrom IS NULL OR h.CreateDate >= :dateFrom)
    AND (:dateTo IS NULL OR h.CreateDate <= :dateTo)
  GROUP BY DATE_FORMAT(h.CreateDate,''%Y-%m''), v.VdShortName',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":false},{"name":"dateFrom","label":"入库日期从","type":"date","required":false},{"name":"dateTo","label":"入库日期至","type":"date","required":false}]',
 '[{"prop":"storageMth","label":"入库月份","width":120},{"prop":"vdShortName","label":"供应商","width":180},{"prop":"storageOrders","label":"入库单数","width":110,"summable":true},{"prop":"qtyTotal","label":"入库总量","width":120,"summable":true},{"prop":"amount","label":"入库金额","width":140,"summable":true}]',
 'storageMth DESC',1,1,'按供应商与入库月份汇总',NOW(),NOW());

DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_DELAY_PER';
INSERT INTO Rpt_Definition
(Id,DefCode,DefName,DomainCode,SourceMenuUrl,SqlText,ParamSchema,ColumnSchema,DefaultSort,SupportExport,Enabled,Remark,CreateBy,CreateDate)
VALUES ('rpt-def-pdc-delay-per','PDC_DELAY_PER','延期率','production','/rpt/PdcDelayPer/Month',
 'SELECT DATE_FORMAT(ph.CreateDate,''%Y-%m'') AS statMonth,
         COUNT(*) AS totalOrders,
         SUM(CASE WHEN pl.NewReqStorageDate IS NOT NULL AND pl.NewReqStorageDate > IFNULL(pl.StorageOntimeDate, pl.NewReqStorageDate) THEN 1 ELSE 0 END) AS delayedOrders,
         CASE WHEN COUNT(*) = 0 THEN 0 ELSE ROUND(SUM(CASE WHEN pl.NewReqStorageDate IS NOT NULL AND pl.NewReqStorageDate > IFNULL(pl.StorageOntimeDate, pl.NewReqStorageDate) THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) END AS delayRate
  FROM PO_ProductLine pl
  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
  LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
  WHERE (:vdId IS NULL OR oa.VdId = :vdId)
    AND (:year IS NULL OR YEAR(ph.CreateDate) = :year)
  GROUP BY DATE_FORMAT(ph.CreateDate,''%Y-%m'')',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":false},{"name":"year","label":"年份","type":"number","required":false}]',
 '[{"prop":"statMonth","label":"月份","width":120},{"prop":"totalOrders","label":"订单数","width":110,"summable":true},{"prop":"delayedOrders","label":"延期单数","width":110,"summable":true},{"prop":"delayRate","label":"延期率%","width":110}]',
 'statMonth ASC',1,1,'按月份统计延期单占比；延期以新要求交期晚于85%入库日近似',NOW(),NOW());

DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_CYCLE';
INSERT INTO Rpt_Definition
(Id,DefCode,DefName,DomainCode,SourceMenuUrl,SqlText,ParamSchema,ColumnSchema,DefaultSort,SupportExport,Enabled,Remark,CreateBy,CreateDate)
VALUES ('rpt-def-pdc-cycle','PDC_CYCLE','生产周期统计','production','/RPT/PdcCycle/Index',
 'SELECT t.styleTypeName2 AS styleTypeName2,
         SUM(CASE WHEN t.designSeason = ''春'' THEN t.avgDay ELSE 0 END) AS sprAvg,
         SUM(CASE WHEN t.designSeason = ''夏'' THEN t.avgDay ELSE 0 END) AS summAvg,
         SUM(CASE WHEN t.designSeason = ''秋'' THEN t.avgDay ELSE 0 END) AS fallAvg,
         SUM(CASE WHEN t.designSeason = ''冬'' THEN t.avgDay ELSE 0 END) AS winAvg,
         SUM(t.avgDay) AS totalAvg
  FROM (
    SELECT st.Name AS styleTypeName2, ds.DesignSeason AS designSeason,
           AVG(DATEDIFF(sto.firstStorageDate, ph.CreateDate)) AS avgDay
    FROM PO_ProductHeader ph
    JOIN PO_ProductLine pl ON pl.HeadId = ph.HeadId AND pl.PoStatus = ''正常''
    JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
    JOIN DS_Design ds ON ds.Id = sk.DsId
    LEFT JOIN BASE_StyleType st ON st.Id = ds.StyleType1
    LEFT JOIN (
      SELECT PoProductLineId, MIN(CreateDate) AS firstStorageDate
      FROM PDC_StorageOrderLine GROUP BY PoProductLineId
    ) sto ON sto.PoProductLineId = pl.LineId
    LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
    WHERE sto.firstStorageDate IS NOT NULL
      AND (:year IS NULL OR YEAR(ph.CreateDate) = :year)
      AND (:vdId IS NULL OR oa.VdId = :vdId)
    GROUP BY st.Name, ds.DesignSeason
  ) t
  GROUP BY t.styleTypeName2',
 '[{"name":"year","label":"年份","type":"number","required":false},{"name":"vdId","label":"供应商ID","type":"text","required":false}]',
 '[{"prop":"styleTypeName2","label":"类目","width":180},{"prop":"sprAvg","label":"春季平均(天)","width":130,"summable":true},{"prop":"summAvg","label":"夏季平均(天)","width":130,"summable":true},{"prop":"fallAvg","label":"秋季平均(天)","width":130,"summable":true},{"prop":"winAvg","label":"冬季平均(天)","width":130,"summable":true},{"prop":"totalAvg","label":"平均周期(天)","width":140,"summable":true}]',
 'styleTypeName2 ASC',1,1,'按类目×季节统计下单到首次入库平均天数',NOW(),NOW());

DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_PO_ITEM_DETAIL';
INSERT INTO Rpt_Definition
(Id,DefCode,DefName,DomainCode,SourceMenuUrl,SqlText,ParamSchema,ColumnSchema,DefaultSort,SupportExport,Enabled,Remark,CreateBy,CreateDate)
VALUES ('rpt-def-pdc-po-item-detail','PDC_PO_ITEM_DETAIL','大货采购明细报表','purchase','/rpt/PdcPoItemDetail/index',
 'SELECT ph.OrderNum AS orderNum, ph.OrderCategory AS orderCategory, ph.OrderStatus AS orderStatus,
         sk.ItemSpu AS itemSpu, sk.ItemSkc AS itemSkc, sk.ItemName AS itemName,
         c.Name AS colorName, pl.Qty_Total AS poQty, pl.PoUnitPrice AS unitPrice,
         ROUND(IFNULL(pl.Qty_Total,0)*IFNULL(pl.PoUnitPrice,0),2) AS amount,
         pl.PoStatus AS poStatus, ph.CreateDate AS orderDate,
         pl.NewReqStorageDate AS reqStorageDate
  FROM PO_ProductLine pl
  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
  LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
  LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
  WHERE (:vdId IS NULL OR oa.VdId = :vdId)
    AND (:orderNum IS NULL OR ph.OrderNum LIKE :orderNum)
    AND (:itemSkc IS NULL OR sk.ItemSkc LIKE :itemSkc)',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":false},{"name":"orderNum","label":"制单号","type":"text","required":false},{"name":"itemSkc","label":"款号","type":"text","required":false}]',
 '[{"prop":"orderNum","label":"制单号","width":160},{"prop":"orderCategory","label":"订单类别","width":110},{"prop":"orderStatus","label":"订单状态","width":100},{"prop":"itemSpu","label":"SPU","width":140},{"prop":"itemSkc","label":"款号","width":140},{"prop":"itemName","label":"商品名称","width":180},{"prop":"colorName","label":"颜色","width":110},{"prop":"poQty","label":"数量","width":110,"summable":true},{"prop":"unitPrice","label":"单价","width":100},{"prop":"amount","label":"金额","width":130,"summable":true},{"prop":"poStatus","label":"行状态","width":100},{"prop":"orderDate","label":"下单时间","width":170},{"prop":"reqStorageDate","label":"要求入库日","width":130}]',
 'orderDate DESC',1,1,'采购明细行级清单',NOW(),NOW());

DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_PO_ITEM_PROCESS';
INSERT INTO Rpt_Definition
(Id,DefCode,DefName,DomainCode,SourceMenuUrl,SqlText,ParamSchema,ColumnSchema,DefaultSort,SupportExport,Enabled,Remark,CreateBy,CreateDate)
VALUES ('rpt-def-pdc-po-item-process','PDC_PO_ITEM_PROCESS','大货采购进度报表','purchase','/rpt/PdcPoItemProcess/index',
 'SELECT ph.OrderNum AS orderNum, ph.OrderCategory AS orderCategory, ph.OrderStatus AS orderStatus,
         ph.PoQtyTotal AS poQty, ph.CutQtyTotal AS cutQty,
         IFNULL(sto.storedQty,0) AS storedQty,
         CASE WHEN IFNULL(ph.PoQtyTotal,0)=0 THEN 0 ELSE ROUND(IFNULL(ph.CutQtyTotal,0)*100.0/ph.PoQtyTotal,1) END AS cutPercent,
         CASE WHEN IFNULL(ph.PoQtyTotal,0)=0 THEN 0 ELSE ROUND(IFNULL(sto.storedQty,0)*100.0/ph.PoQtyTotal,1) END AS storedPercent,
         ph.ReqStorageDateMin AS reqStorageDateMin, ph.ReqStorageDateMax AS reqStorageDateMax,
         ph.Merchandiser AS merchandiser, v.VdShortName AS vdShortName, ph.CreateDate AS orderDate
  FROM PO_ProductHeader ph
  LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
  LEFT JOIN VD_Vendor v ON v.Id = oa.VdId
  LEFT JOIN (
    SELECT ph2.HeadId AS headId, SUM(IFNULL(l.Qty_Total,0)) AS storedQty
    FROM PDC_StorageOrderLine l
    JOIN PO_ProductLine pl2 ON pl2.LineId = l.PoProductLineId
    JOIN PO_ProductHeader ph2 ON ph2.HeadId = pl2.HeadId
    GROUP BY ph2.HeadId
  ) sto ON sto.headId = ph.HeadId
  WHERE (:vdId IS NULL OR oa.VdId = :vdId)
    AND (:orderNum IS NULL OR ph.OrderNum LIKE :orderNum)',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":false},{"name":"orderNum","label":"制单号","type":"text","required":false}]',
 '[{"prop":"orderNum","label":"制单号","width":160},{"prop":"orderCategory","label":"订单类别","width":110},{"prop":"orderStatus","label":"订单状态","width":100},{"prop":"poQty","label":"下单量","width":110,"summable":true},{"prop":"cutQty","label":"裁剪量","width":110,"summable":true},{"prop":"cutPercent","label":"裁剪进度%","width":120},{"prop":"storedQty","label":"已入库","width":110,"summable":true},{"prop":"storedPercent","label":"入库进度%","width":120},{"prop":"reqStorageDateMin","label":"要求入库起","width":130},{"prop":"reqStorageDateMax","label":"要求入库止","width":130},{"prop":"merchandiser","label":"跟单员","width":110},{"prop":"vdShortName","label":"供应商","width":180},{"prop":"orderDate","label":"下单时间","width":170}]',
 'orderDate DESC',1,1,'按下单/裁剪/入库三段进度',NOW(),NOW());

DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_PREPARE';
INSERT INTO Rpt_Definition
(Id,DefCode,DefName,DomainCode,SourceMenuUrl,SqlText,ParamSchema,ColumnSchema,DefaultSort,SupportExport,Enabled,Remark,CreateBy,CreateDate)
VALUES ('rpt-def-pdc-prepare','PDC_PREPARE','产前准备汇总查询','production','/rpt/pdcprepare/index',
 'SELECT ph.OrderNum AS orderNum, sk.ItemSkc AS itemSkc, sk.ItemName AS itemName,
         c.Name AS colorName, pm.PrepareStatus AS prepareStatus,
         pm.IsMtrTimeValid AS isMtrTimeValid, pm.IsMtrPriceValid AS isMtrPriceValid,
         pm.Remark AS remark, pm.CreateDate AS createDate
  FROM PDC_PrepareMateriel pm
  JOIN PO_ProductLine pl ON pl.LineId = pm.PoProductLineId
  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
  LEFT JOIN DS_ItemSkc sk ON sk.Id = pm.PoItemSkcId
  LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
  LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
  WHERE (:vdId IS NULL OR oa.VdId = :vdId)
    AND (:orderNum IS NULL OR ph.OrderNum LIKE :orderNum)
    AND (:prepareStatus IS NULL OR pm.PrepareStatus = :prepareStatus)',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":false},{"name":"orderNum","label":"制单号","type":"text","required":false},{"name":"prepareStatus","label":"准备状态","type":"text","required":false}]',
 '[{"prop":"orderNum","label":"制单号","width":160},{"prop":"itemSkc","label":"款号","width":140},{"prop":"itemName","label":"商品名称","width":180},{"prop":"colorName","label":"颜色","width":110},{"prop":"prepareStatus","label":"准备状态","width":120},{"prop":"isMtrTimeValid","label":"物料时效有效","width":130},{"prop":"isMtrPriceValid","label":"物料价格有效","width":130},{"prop":"remark","label":"备注","width":200},{"prop":"createDate","label":"创建时间","width":170}]',
 'orderNum ASC',1,1,'产前准备状态汇总',NOW(),NOW());

DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_ORDER_ALLOT';
INSERT INTO Rpt_Definition
(Id,DefCode,DefName,DomainCode,SourceMenuUrl,SqlText,ParamSchema,ColumnSchema,DefaultSort,SupportExport,Enabled,Remark,CreateBy,CreateDate)
VALUES ('rpt-def-pdc-order-allot','PDC_ORDER_ALLOT','生产订单分配查询(含金额)','production','/rpt/PdcOrderAllot/index',
 'SELECT oa.OrderNum AS orderNum, oa.ProcessCatagory AS processCatagory,
         v.VdShortName AS vdShortName, oa.Merchandiser AS merchandiser,
         oa.IsVdConfirm AS isVdConfirm, oa.VdConfirmDate AS vdConfirmDate,
         ph.SkcCountTotal AS skcCount, ph.PoQtyTotal AS poQty,
         SUM(ROUND(IFNULL(pl.Qty_Total,0)*IFNULL(pl.PoUnitPrice,0),2)) AS amount,
         ph.CreateDate AS orderDate, oa.CreateDate AS allotDate
  FROM PDC_OrderAllot oa
  JOIN PO_ProductHeader ph ON ph.OrderNum = oa.OrderNum
  LEFT JOIN PO_ProductLine pl ON pl.HeadId = ph.HeadId
  LEFT JOIN VD_Vendor v ON v.Id = oa.VdId
  WHERE (:vdId IS NULL OR oa.VdId = :vdId)
    AND (:orderNum IS NULL OR oa.OrderNum LIKE :orderNum)
  GROUP BY oa.OrderNum, oa.ProcessCatagory, v.VdShortName, oa.Merchandiser, oa.IsVdConfirm, oa.VdConfirmDate, ph.SkcCountTotal, ph.PoQtyTotal, ph.CreateDate, oa.CreateDate',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":false},{"name":"orderNum","label":"制单号","type":"text","required":false}]',
 '[{"prop":"orderNum","label":"制单号","width":160},{"prop":"processCatagory","label":"工艺类别","width":120},{"prop":"vdShortName","label":"供应商","width":180},{"prop":"merchandiser","label":"跟单员","width":110},{"prop":"isVdConfirm","label":"供应商已确认","width":130},{"prop":"vdConfirmDate","label":"确认时间","width":170},{"prop":"skcCount","label":"SKC数","width":90,"summable":true},{"prop":"poQty","label":"下单量","width":110,"summable":true},{"prop":"amount","label":"订单金额","width":140,"summable":true},{"prop":"orderDate","label":"下单时间","width":170},{"prop":"allotDate","label":"分配时间","width":170}]',
 'orderDate DESC',1,1,'订单分配维度金额汇总',NOW(),NOW());

DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_KPI_UNNORMAL';
INSERT INTO Rpt_Definition
(Id,DefCode,DefName,DomainCode,SourceMenuUrl,SqlText,ParamSchema,ColumnSchema,DefaultSort,SupportExport,Enabled,Remark,CreateBy,CreateDate)
VALUES ('rpt-def-pdc-kpi-unnormal','PDC_KPI_UNNORMAL','大货生产异常率统计报表','production','/RPT/PdcKpi/UnNormal',
 'SELECT DATE_FORMAT(ph.CreateDate,''%Y-%m'') AS statMonth,
         COUNT(*) AS totalLines,
         SUM(CASE WHEN pl.PoStatus <> ''正常'' THEN 1 ELSE 0 END) AS abnormalLines,
         CASE WHEN COUNT(*) = 0 THEN 0 ELSE ROUND(SUM(CASE WHEN pl.PoStatus <> ''正常'' THEN 1 ELSE 0 END)*100.0/COUNT(*),2) END AS abnormalRate
  FROM PO_ProductLine pl
  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
  LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
  WHERE (:vdId IS NULL OR oa.VdId = :vdId)
    AND (:year IS NULL OR YEAR(ph.CreateDate) = :year)
  GROUP BY DATE_FORMAT(ph.CreateDate,''%Y-%m'')',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":false},{"name":"year","label":"年份","type":"number","required":false}]',
 '[{"prop":"statMonth","label":"月份","width":120},{"prop":"totalLines","label":"订单行数","width":110,"summable":true},{"prop":"abnormalLines","label":"异常行数","width":110,"summable":true},{"prop":"abnormalRate","label":"异常率%","width":110}]',
 'statMonth ASC',1,1,'以非正常行状态统计异常率',NOW(),NOW());

DELETE FROM Rpt_Definition WHERE DefCode = 'PDC_STORAGE_MONTH';
INSERT INTO Rpt_Definition
(Id,DefCode,DefName,DomainCode,SourceMenuUrl,SqlText,ParamSchema,ColumnSchema,DefaultSort,SupportExport,Enabled,Remark,CreateBy,CreateDate)
VALUES ('rpt-def-pdc-storage-month','PDC_STORAGE_MONTH','入库报表(月)','production','/rpt/PdcStorage1/Month',
 'SELECT DATE_FORMAT(h.CreateDate,''%Y-%m'') AS storageMth,
         COUNT(DISTINCT h.HeadId) AS storageOrders,
         SUM(IFNULL(l.Qty_Total,0)) AS qtyTotal,
         SUM(ROUND(IFNULL(l.Qty_Total,0)*IFNULL(pl.PoUnitPrice,0),2)) AS amount
  FROM PDC_StorageOrderHeader h
  JOIN PDC_StorageOrderLine l ON l.HeadId = h.HeadId
  LEFT JOIN PO_ProductLine pl ON pl.LineId = l.PoProductLineId
  LEFT JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
  LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
  WHERE (:vdId IS NULL OR oa.VdId = :vdId)
    AND (:dateFrom IS NULL OR h.CreateDate >= :dateFrom)
    AND (:dateTo IS NULL OR h.CreateDate <= :dateTo)
  GROUP BY DATE_FORMAT(h.CreateDate,''%Y-%m'')',
 '[{"name":"vdId","label":"供应商ID","type":"text","required":false},{"name":"dateFrom","label":"入库日期从","type":"date","required":false},{"name":"dateTo","label":"入库日期至","type":"date","required":false}]',
 '[{"prop":"storageMth","label":"入库月份","width":120},{"prop":"storageOrders","label":"入库单数","width":110,"summable":true},{"prop":"qtyTotal","label":"入库总量","width":120,"summable":true},{"prop":"amount","label":"入库金额","width":140,"summable":true}]',
 'storageMth DESC',1,1,'按月份汇总入库量与金额',NOW(),NOW());
