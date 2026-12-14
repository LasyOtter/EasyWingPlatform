-- ============================================================
-- 预警域报表定义（原 WARN 域迁移）
-- 原看板依赖已丢失的视图/函数：
--   V_WARN_DesignDevPro、V_WARN_DesignDevelopments
--   F_BASE_ColorInfo、F_VD_VendorShortName、F_BASE_AuditDate、F_RPT_DateDiffInfo
-- 本文件按业务语义用新库实表重写。
-- ============================================================

-- ------------------------------------------------------------
-- 20. 生产预警看板  /Warn/Production/index
--     口径：采购行状态正常、制单生产中；各节点以 WARN_OrderStdDate 为标准日，
--     实际日为空时按今天计，超期 1 天绿、2 天黄、>=3 天红。
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'WARN_PRODUCTION';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-warn-production', 'WARN_PRODUCTION', '生产预警看板', 'warn', '/Warn/Production/index',
 'SELECT w.orderNum AS orderNum,
         w.orderCategory AS orderCategory,
         w.orderStatus AS orderStatus,
         w.itemSkc AS itemSkc,
         w.itemSpu AS itemSpu,
         w.colorName AS colorName,
         w.reqStorageDate AS reqStorageDate,
         w.vdShortName AS vdShortName,
         w.merchandiser AS merchandiser,
         w.poDate AS poDate,
         w.allotDate AS allotDate,
         w.vdConfirmDate AS vdConfirmDate,
         w.firstStorageDate AS firstStorageDate,
         w.mtrActualReadyDate AS mtrActualReadyDate,
         w.mtrToCheckDate AS mtrToCheckDate,
         w.actualCutDate AS actualCutDate,
         w.tailorDate AS tailorDate,
         w.tailDate AS tailDate,
         w.mtrCheckStdDate AS mtrCheckStdDate,
         w.mtrToCheckDiff AS mtrToCheckDiff,
         CASE WHEN w.orderStatus NOT IN (0, 1) THEN NULL WHEN w.mtrToCheckDiff = 1 THEN ''green'' WHEN w.mtrToCheckDiff = 2 THEN ''yellow'' WHEN w.mtrToCheckDiff >= 3 THEN ''red'' ELSE NULL END AS mtrToCheckColor,
         w.tailorStdDate AS tailorStdDate,
         w.tailorDiff AS tailorDiff,
         CASE WHEN w.orderStatus NOT IN (0, 1) THEN NULL WHEN w.tailorDiff = 1 THEN ''green'' WHEN w.tailorDiff = 2 THEN ''yellow'' WHEN w.tailorDiff >= 3 THEN ''red'' ELSE NULL END AS tailorColor,
         w.orderInvStdDate AS orderInvStdDate,
         w.orderInvDiff AS orderInvDiff,
         CASE WHEN w.orderStatus NOT IN (0, 1) THEN NULL WHEN w.orderInvDiff = 1 THEN ''green'' WHEN w.orderInvDiff = 2 THEN ''yellow'' WHEN w.orderInvDiff >= 3 THEN ''red'' ELSE NULL END AS orderInvColor,
         w.tailStdDate AS tailStdDate,
         w.tailDiff AS tailDiff,
         CASE WHEN w.orderStatus NOT IN (0, 1) THEN NULL WHEN w.tailDiff = 1 THEN ''green'' WHEN w.tailDiff = 2 THEN ''yellow'' WHEN w.tailDiff >= 3 THEN ''red'' ELSE NULL END AS tailColor,
         w.sewingStdDate AS sewingStdDate,
         w.sewingDiff AS sewingDiff,
         CASE WHEN w.orderStatus NOT IN (0, 1) THEN NULL WHEN w.sewingDiff = 1 THEN ''green'' WHEN w.sewingDiff = 2 THEN ''yellow'' WHEN w.sewingDiff >= 3 THEN ''red'' ELSE NULL END AS sewingColor,
         w.mtrAcceptStdDate AS mtrAcceptStdDate,
         w.mtrAcceptDiff AS mtrAcceptDiff,
         CASE WHEN w.orderStatus NOT IN (0, 1) THEN NULL WHEN w.mtrAcceptDiff = 1 THEN ''green'' WHEN w.mtrAcceptDiff = 2 THEN ''yellow'' WHEN w.mtrAcceptDiff >= 3 THEN ''red'' ELSE NULL END AS mtrAcceptColor,
         w.warnTop AS warnTop,
         w.warnPresell AS warnPresell
  FROM (
    SELECT ph.OrderNum AS orderNum,
           ph.OrderCategory AS orderCategory,
           ph.OrderStatus AS orderStatus,
           sk.ItemSkc AS itemSkc,
           sk.ItemSpu AS itemSpu,
           c.Name AS colorName,
           IFNULL(pl.NewReqStorageDate, pl.StorageOntimeDate) AS reqStorageDate,
           v.VdShortName AS vdShortName,
           oa.Merchandiser AS merchandiser,
           ph.CreateDate AS poDate,
           oa.CreateDate AS allotDate,
           oa.VdConfirmDate AS vdConfirmDate,
           sto.firstStorageDate AS firstStorageDate,
           mer.MtrActualReadyDate AS mtrActualReadyDate,
           mer.MtrToCheckDate AS mtrToCheckDate,
           cut.ActualCutDate AS actualCutDate,
           mer.TailorDate AS tailorDate,
           mer.TailDate AS tailDate,
           std.MtrCheckDate AS mtrCheckStdDate,
           DATEDIFF(COALESCE(mer.MtrToCheckDate, CURDATE()), std.MtrCheckDate) AS mtrToCheckDiff,
           std.TailorDate AS tailorStdDate,
           DATEDIFF(COALESCE(cut.ActualCutDate, CURDATE()), std.TailorDate) AS tailorDiff,
           COALESCE(std.OrderInvDate, DATE_SUB(IFNULL(pl.NewReqStorageDate, pl.StorageOntimeDate), INTERVAL 3 DAY)) AS orderInvStdDate,
           DATEDIFF(COALESCE(DATE_SUB(IFNULL(pl.NewReqStorageDate, pl.StorageOntimeDate), INTERVAL 3 DAY), CURDATE()), COALESCE(std.OrderInvDate, DATE_SUB(IFNULL(pl.NewReqStorageDate, pl.StorageOntimeDate), INTERVAL 3 DAY))) AS orderInvDiff,
           std.TailDate AS tailStdDate,
           DATEDIFF(COALESCE(mer.TailDate, CURDATE()), std.TailDate) AS tailDiff,
           std.SewingDate AS sewingStdDate,
           DATEDIFF(COALESCE(mer.TailorDate, CURDATE()), std.SewingDate) AS sewingDiff,
           std.MtrAcceptDate AS mtrAcceptStdDate,
           DATEDIFF(COALESCE(mer.MtrActualReadyDate, CURDATE()), std.MtrAcceptDate) AS mtrAcceptDiff,
           (SELECT MAX(WarnType) FROM WARN_ItemCode ic WHERE ic.ItemCode = sk.ItemSpu AND ic.WarnType = ''TOP款'') AS warnTop,
           (SELECT MAX(WarnType) FROM WARN_ItemCode ic WHERE ic.ItemCode = sk.ItemSpu AND ic.WarnType = ''预售款'') AS warnPresell
    FROM PO_ProductHeader ph
    JOIN PO_ProductLine pl ON pl.HeadId = ph.HeadId AND pl.PoStatus = ''正常''
    LEFT JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
    LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
    LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
    LEFT JOIN VD_Vendor v ON v.Id = oa.VdId
    LEFT JOIN (
        SELECT PoProductLineId, MIN(CreateDate) AS firstStorageDate
        FROM PDC_StorageOrderLine GROUP BY PoProductLineId
    ) sto ON sto.PoProductLineId = pl.LineId
    LEFT JOIN PDC_MerchandiserInfo mer ON mer.PoProductLineId = pl.LineId
    LEFT JOIN PDC_CutOrder cut ON cut.PoProductLineId = pl.LineId
    LEFT JOIN (
        SELECT PoLineID, MAX(MtrAcceptDate) AS MtrAcceptDate, MAX(MtrCheckDate) AS MtrCheckDate,
               MAX(TailorDate) AS TailorDate, MAX(SewingDate) AS SewingDate,
               MAX(TailDate) AS TailDate, MAX(OrderInvDate) AS OrderInvDate
        FROM WARN_OrderStdDate GROUP BY PoLineID
    ) std ON std.PoLineID = pl.LineId
    WHERE ph.OrderStatus = 1
      AND (:orderNum IS NULL OR ph.OrderNum LIKE :orderNum)
      AND (:itemSkc IS NULL OR sk.ItemSkc LIKE :itemSkc)
      AND (:vdShortName IS NULL OR v.VdShortName LIKE :vdShortName)
      AND (:merchandiser IS NULL OR oa.Merchandiser LIKE :merchandiser)
  ) w',
 '[{"name":"orderNum","label":"制单号","type":"text","required":false},
   {"name":"itemSkc","label":"款号","type":"text","required":false},
   {"name":"vdShortName","label":"工厂简称","type":"text","required":false},
   {"name":"merchandiser","label":"跟单员","type":"text","required":false}]',
 '[{"prop":"orderNum","label":"制单号","width":160},
   {"prop":"orderCategory","label":"订单类别","width":100},
   {"prop":"orderStatus","label":"制单状态","width":100},
   {"prop":"itemSkc","label":"款号","width":140},
   {"prop":"itemSpu","label":"SPU","width":140},
   {"prop":"colorName","label":"颜色","width":120},
   {"prop":"reqStorageDate","label":"要求入库日","width":130},
   {"prop":"vdShortName","label":"工厂","width":170},
   {"prop":"merchandiser","label":"跟单员","width":100},
   {"prop":"poDate","label":"下单日期","width":150},
   {"prop":"allotDate","label":"分配工厂日","width":150},
   {"prop":"vdConfirmDate","label":"工厂确认日","width":150},
   {"prop":"firstStorageDate","label":"首次入库日","width":150},
   {"prop":"mtrActualReadyDate","label":"面料实际齐备日","width":150},
   {"prop":"mtrToCheckDate","label":"面料送检日","width":150},
   {"prop":"actualCutDate","label":"实际开裁日","width":150},
   {"prop":"tailorDate","label":"车缝日","width":150},
   {"prop":"tailDate","label":"尾部日","width":150},
   {"prop":"mtrCheckStdDate","label":"送检标准日","width":150},
   {"prop":"mtrToCheckDiff","label":"送检偏差(天)","width":120,"summable":true},
   {"prop":"mtrToCheckColor","label":"送检预警色","width":120},
   {"prop":"tailorStdDate","label":"开裁标准日","width":150},
   {"prop":"tailorDiff","label":"开裁偏差(天)","width":120,"summable":true},
   {"prop":"tailorColor","label":"开裁预警色","width":120},
   {"prop":"orderInvStdDate","label":"预约入库标准日","width":160},
   {"prop":"orderInvDiff","label":"预约入库偏差(天)","width":140,"summable":true},
   {"prop":"orderInvColor","label":"预约入库预警色","width":140},
   {"prop":"tailStdDate","label":"尾部标准日","width":150},
   {"prop":"tailDiff","label":"尾部偏差(天)","width":120,"summable":true},
   {"prop":"tailColor","label":"尾部预警色","width":120},
   {"prop":"sewingStdDate","label":"车缝标准日","width":150},
   {"prop":"sewingDiff","label":"车缝偏差(天)","width":120,"summable":true},
   {"prop":"sewingColor","label":"车缝预警色","width":120},
   {"prop":"mtrAcceptStdDate","label":"面料到厂标准日","width":160},
   {"prop":"mtrAcceptDiff","label":"面料到厂偏差(天)","width":140,"summable":true},
   {"prop":"mtrAcceptColor","label":"面料到厂预警色","width":140},
   {"prop":"warnTop","label":"TOP款预警","width":120},
   {"prop":"warnPresell","label":"预售款预警","width":120}]',
 'poDate DESC', 1, 1,
 '原系统按 WARN_OrderStdDate 标准日与实际日之差分绿/黄/红；已丢失函数按 JOIN 重写',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 21. 设计开发看板明细  /Warn/DesignDevelopment/index
--     一款一行：齐料下板房取开发过程与纸样过程日期的最大者（原 SampleCut 口径）。
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'WARN_DESIGN_DEV_DETAIL';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-warn-design-dev-detail', 'WARN_DESIGN_DEV_DETAIL', '设计开发看板(明细)', 'warn', '/Warn/DesignDevelopment/index',
 'SELECT ds.DesignCode AS designCode,
         ds.DesignYear AS designYear,
         ds.DesignSeason AS designSeason,
         ds.OrganizationId AS organizationId,
         ds.Designer AS designer,
         ds.Merchandiser AS merchandiser,
         ds.ProcessCategory AS processCategory,
         ds.SecOperCategory AS secOperCategory,
         CASE WHEN ds.SecOperCategory LIKE ''%印花%'' OR ds.SecOperCategory LIKE ''%绣花%'' OR ds.SecOperCategory LIKE ''%植绒%'' OR ds.SecOperCategory LIKE ''%数码印花%'' OR ds.SecOperCategory LIKE ''%直喷%'' OR ds.SecOperCategory LIKE ''%烧花%'' OR ds.SecOperCategory LIKE ''%压折%'' OR ds.SecOperCategory LIKE ''%压褶%'' OR ds.SecOperCategory LIKE ''%打揽%'' OR ds.SecOperCategory LIKE ''%对丝%'' OR ds.SecOperCategory LIKE ''%人字车%'' OR ds.SecOperCategory LIKE ''%钉珠%'' THEN ''是'' ELSE ''否'' END AS isFlowers,
         DATE_FORMAT(ds.PlanNewDate, ''%Y-%m'') AS planNewDateS,
         band.DsBand AS dsBand,
         band.NewDate AS dsBandNewDate,
         w.EmSubmitDate AS emSubmitDate,
         w.PurchaseReadyDate AS purchaseReadyDate,
         sp.paperCompleteDate AS paperCompleteDate,
         CASE WHEN w.HomMtrToHouseDate IS NULL THEN sppd.HomMtrToHouseDate WHEN sppd.HomMtrToHouseDate IS NULL THEN w.HomMtrToHouseDate WHEN w.HomMtrToHouseDate > sppd.HomMtrToHouseDate THEN w.HomMtrToHouseDate ELSE sppd.HomMtrToHouseDate END AS homMtrToHouseDate,
         sp.cutCompleteDate AS cutCompleteDate,
         sp.tailorCompleteDate AS tailorCompleteDate,
         db.devBomFirstDate AS devBomFirstDate,
         sec.sendDate AS sendDate,
         sec.takeBackDate AS takeBackDate,
         w.ReceiveHeadSampleDate AS receiveHeadSampleDate,
         w.DevCheckComleteDate AS devCheckCompleteDate,
         IFNULL(w.IsDoubleSample, 0) AS isDoubleSample,
         COALESCE(sppd.CompleteDateOfXG, w.PaperReviseCompleteDate) AS paperReviseCompleteDate,
         w.SendHomColorSampleDate AS sendHomColorSampleDate,
         w.ReceiveHomColorSampleDate AS receiveHomColorSampleDate,
         w.ItemBomCompleteDate AS itemBomCompleteDate,
         db.devBomAuditDate AS devBomAuditDate,
         ib.itBomAuditDate AS itBomAuditDate
  FROM DS_Design ds
  JOIN WARN_Developmentprs w ON w.DsId = ds.Id
  LEFT JOIN DS_BandData band ON band.Id = ds.BandId
  LEFT JOIN WARN_SamplePaperProData sppd ON sppd.DsId = ds.Id
  LEFT JOIN (
      SELECT so.DsId AS dsId, MAX(spd.PaperCompleteDate) AS paperCompleteDate,
             MAX(spd.CutCompleteDate) AS cutCompleteDate, MAX(spd.TailorCompleteDate) AS tailorCompleteDate
      FROM DS_SampleOrder so
      JOIN DS_SampleProcessData spd ON spd.SampleOrderId = so.Id
      GROUP BY so.DsId
  ) sp ON sp.dsId = ds.Id
  LEFT JOIN (
      SELECT so.DsId AS dsId, MIN(ssp.SendDate) AS sendDate, MAX(ssp.TakeBackdDate) AS takeBackDate
      FROM DS_SampleOrder so
      JOIN DS_SampleSecProcess ssp ON ssp.SampleOrderId = so.Id
      GROUP BY so.DsId
  ) sec ON sec.dsId = ds.Id
  LEFT JOIN (
      SELECT DsId, MIN(CreateDate) AS devBomFirstDate,
             MAX(CASE WHEN AuditStatus = 3 THEN ModifyDate END) AS devBomAuditDate
      FROM DS_DevBomHeader GROUP BY DsId
  ) db ON db.DsId = ds.Id
  LEFT JOIN (
      SELECT sk.DsId AS dsId, MAX(CASE WHEN h.AuditStatus = 3 THEN h.ModifyDate END) AS itBomAuditDate
      FROM DS_ItemBomHeader h
      JOIN DS_ItemSkc sk ON sk.Id = h.ItemSkcId
      GROUP BY sk.DsId
  ) ib ON ib.dsId = ds.Id
  WHERE (:organizationId IS NULL OR ds.OrganizationId = :organizationId)
    AND (:designYear IS NULL OR ds.DesignYear = :designYear)
    AND (:designSeason IS NULL OR ds.DesignSeason LIKE :designSeason)
    AND (:designer IS NULL OR ds.Designer LIKE :designer)
    AND (:merchandiser IS NULL OR ds.Merchandiser LIKE :merchandiser)
    AND (:processCategory IS NULL OR ds.ProcessCategory = :processCategory)',
 '[{"name":"organizationId","label":"品牌/组织ID","type":"number","required":false},
   {"name":"designYear","label":"设计年份","type":"text","required":false},
   {"name":"designSeason","label":"设计季节","type":"text","required":false},
   {"name":"designer","label":"设计师","type":"text","required":false},
   {"name":"merchandiser","label":"跟单员","type":"text","required":false},
   {"name":"processCategory","label":"工艺类别","type":"text","required":false}]',
 '[{"prop":"designCode","label":"设计款号","width":150},
   {"prop":"designYear","label":"年份","width":80},
   {"prop":"designSeason","label":"季节","width":90},
   {"prop":"organizationId","label":"品牌ID","width":90},
   {"prop":"designer","label":"设计师","width":100},
   {"prop":"merchandiser","label":"跟单员","width":100},
   {"prop":"processCategory","label":"工艺类别","width":120},
   {"prop":"secOperCategory","label":"二次工艺","width":140},
   {"prop":"isFlowers","label":"有无绣印花","width":110},
   {"prop":"planNewDateS","label":"计划上新月份","width":130},
   {"prop":"dsBand","label":"设计波段","width":120},
   {"prop":"dsBandNewDate","label":"波段上新日期","width":150},
   {"prop":"emSubmitDate","label":"下设计稿日期","width":150},
   {"prop":"purchaseReadyDate","label":"物料齐备日","width":150},
   {"prop":"paperCompleteDate","label":"纸样完成日","width":150},
   {"prop":"homMtrToHouseDate","label":"齐料下板房日","width":150},
   {"prop":"cutCompleteDate","label":"裁版完成日","width":150},
   {"prop":"tailorCompleteDate","label":"车版完成日","width":150},
   {"prop":"devBomFirstDate","label":"排料(开发BOM首次)日","width":170},
   {"prop":"sendDate","label":"工艺发出日","width":150},
   {"prop":"takeBackDate","label":"工艺收回日","width":150},
   {"prop":"receiveHeadSampleDate","label":"收头样日","width":150},
   {"prop":"devCheckCompleteDate","label":"审版完成日","width":150},
   {"prop":"isDoubleSample","label":"双样衣标记","width":100},
   {"prop":"paperReviseCompleteDate","label":"纸样修改完成日","width":160},
   {"prop":"sendHomColorSampleDate","label":"发齐色样日","width":150},
   {"prop":"receiveHomColorSampleDate","label":"收齐色样日","width":150},
   {"prop":"itemBomCompleteDate","label":"大货资料下发日","width":160},
   {"prop":"devBomAuditDate","label":"开发BOM终审日","width":150},
   {"prop":"itBomAuditDate","label":"大货BOM终审日","width":150}]',
 'designCode ASC', 1, 1,
 '原系统明细查 V_WARN_DesignDevPro（视图已丢失）；齐料下板房取开发过程与纸样过程的最大日期',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 22. 设计开发看板汇总  /Warn/DesignDevelopment/DesignDevelopment
--     按工艺类别分组统计各节点完成/未完成数量（明细口径同上）。
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'WARN_DESIGN_DEV_SUMMARY';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-warn-design-dev-summary', 'WARN_DESIGN_DEV_SUMMARY', '设计开发看板', 'warn', '/Warn/DesignDevelopment/DesignDevelopment',
 'SELECT d.processCategory AS processCategory,
         COUNT(1) AS times,
         SUM(CASE WHEN d.purchaseReadyDate IS NOT NULL THEN 1 ELSE 0 END) AS purchaseReadyDate,
         COUNT(1) - SUM(CASE WHEN d.purchaseReadyDate IS NOT NULL THEN 1 ELSE 0 END) AS notPurchaseReadyDate,
         SUM(CASE WHEN d.purchaseReadyDate IS NOT NULL AND d.paperCompleteDate IS NOT NULL THEN 1 ELSE 0 END) AS paperCompleteDate,
         SUM(CASE WHEN d.purchaseReadyDate IS NOT NULL THEN 1 ELSE 0 END) - SUM(CASE WHEN d.purchaseReadyDate IS NOT NULL AND d.paperCompleteDate IS NOT NULL THEN 1 ELSE 0 END) AS notPaperCompleteDate,
         SUM(CASE WHEN d.homMtrToHouseDate IS NOT NULL THEN 1 ELSE 0 END) AS homMtrToHouseDate,
         COUNT(1) - SUM(CASE WHEN d.homMtrToHouseDate IS NOT NULL THEN 1 ELSE 0 END) AS notHomMtrToHouseDate,
         SUM(CASE WHEN d.homMtrToHouseDate IS NOT NULL AND d.cutCompleteDate IS NULL THEN 1 ELSE 0 END) AS notCutCompleteDate,
         SUM(CASE WHEN d.cutCompleteDate IS NOT NULL THEN 1 ELSE 0 END) AS cutCompleteDate,
         SUM(CASE WHEN d.homMtrToHouseDate IS NOT NULL AND d.tailorCompleteDate IS NULL THEN 1 ELSE 0 END) AS notTailorCompleteDate,
         SUM(CASE WHEN d.tailorCompleteDate IS NOT NULL THEN 1 ELSE 0 END) AS tailorCompleteDate,
         SUM(CASE WHEN d.tailorCompleteDate IS NOT NULL AND d.devBomFirstDate IS NULL THEN 1 ELSE 0 END) AS notDevBomFirstDate,
         SUM(CASE WHEN d.devBomFirstDate IS NOT NULL THEN 1 ELSE 0 END) AS devBomFirstDate,
         SUM(CASE WHEN d.isFlowers = ''是'' THEN 1 ELSE 0 END) AS secOperCategory,
         SUM(CASE WHEN d.isFlowers = ''是'' AND d.sendDate IS NOT NULL THEN 1 ELSE 0 END) AS sendDate,
         SUM(CASE WHEN d.isFlowers = ''是'' AND d.takeBackDate IS NOT NULL THEN 1 ELSE 0 END) AS takeBackDate,
         SUM(CASE WHEN d.isFlowers = ''是'' THEN 1 ELSE 0 END) - SUM(CASE WHEN d.isFlowers = ''是'' AND d.sendDate IS NOT NULL THEN 1 ELSE 0 END) AS notSecOperCategory,
         SUM(CASE WHEN d.isFlowers = ''是'' AND d.sendDate IS NOT NULL THEN 1 ELSE 0 END) - SUM(CASE WHEN d.isFlowers = ''是'' AND d.takeBackDate IS NOT NULL THEN 1 ELSE 0 END) AS notBack,
         SUM(CASE WHEN d.receiveHeadSampleDate IS NOT NULL THEN 1 ELSE 0 END) AS receiveHeadSampleDate,
         COUNT(1) - SUM(CASE WHEN d.receiveHeadSampleDate IS NOT NULL THEN 1 ELSE 0 END) AS notReceiveHeadSampleDate,
         SUM(CASE WHEN d.devCheckCompleteDate IS NOT NULL THEN 1 ELSE 0 END) AS devCheckCompleteDate,
         SUM(CASE WHEN d.isDoubleSample = 1 THEN 1 ELSE 0 END) AS isDoubleSample,
         SUM(CASE WHEN d.paperReviseCompleteDate IS NOT NULL THEN 1 ELSE 0 END) AS paperReviseCompleteDate,
         SUM(CASE WHEN d.isDoubleSample = 1 THEN 1 ELSE 0 END) - SUM(CASE WHEN d.paperReviseCompleteDate IS NOT NULL THEN 1 ELSE 0 END) AS notPaperReviseCompleteDate,
         SUM(CASE WHEN d.isDoubleSample = 1 AND d.sendHomColorSampleDate IS NOT NULL THEN 1 ELSE 0 END) AS sendHomColorSampleDate,
         SUM(CASE WHEN d.isDoubleSample = 1 AND d.receiveHomColorSampleDate IS NOT NULL THEN 1 ELSE 0 END) AS receiveHomColorSampleDate,
         SUM(CASE WHEN d.isDoubleSample = 1 THEN 1 ELSE 0 END) - SUM(CASE WHEN d.isDoubleSample = 1 AND d.receiveHomColorSampleDate IS NOT NULL THEN 1 ELSE 0 END) AS totals,
         SUM(CASE WHEN d.itemBomCompleteDate IS NOT NULL THEN 1 ELSE 0 END) AS itemBomCompleteDate,
         SUM(CASE WHEN d.devBomAuditDate IS NOT NULL THEN 1 ELSE 0 END) AS devBomAuditDate,
         SUM(CASE WHEN d.tailorCompleteDate IS NOT NULL AND d.devBomAuditDate IS NULL THEN 1 ELSE 0 END) AS notDevBomAuditDate,
         SUM(CASE WHEN d.itBomAuditDate IS NOT NULL THEN 1 ELSE 0 END) AS itBomAuditDate
  FROM (
    SELECT ds.DesignCode AS designCode,
           ds.ProcessCategory AS processCategory,
           CASE WHEN ds.SecOperCategory LIKE ''%印花%'' OR ds.SecOperCategory LIKE ''%绣花%'' OR ds.SecOperCategory LIKE ''%植绒%'' OR ds.SecOperCategory LIKE ''%数码印花%'' OR ds.SecOperCategory LIKE ''%直喷%'' OR ds.SecOperCategory LIKE ''%烧花%'' OR ds.SecOperCategory LIKE ''%压折%'' OR ds.SecOperCategory LIKE ''%压褶%'' OR ds.SecOperCategory LIKE ''%打揽%'' OR ds.SecOperCategory LIKE ''%对丝%'' OR ds.SecOperCategory LIKE ''%人字车%'' OR ds.SecOperCategory LIKE ''%钉珠%'' THEN ''是'' ELSE ''否'' END AS isFlowers,
           w.PurchaseReadyDate AS purchaseReadyDate,
           sp.paperCompleteDate AS paperCompleteDate,
           CASE WHEN w.HomMtrToHouseDate IS NULL THEN sppd.HomMtrToHouseDate WHEN sppd.HomMtrToHouseDate IS NULL THEN w.HomMtrToHouseDate WHEN w.HomMtrToHouseDate > sppd.HomMtrToHouseDate THEN w.HomMtrToHouseDate ELSE sppd.HomMtrToHouseDate END AS homMtrToHouseDate,
           sp.cutCompleteDate AS cutCompleteDate,
           sp.tailorCompleteDate AS tailorCompleteDate,
           db.devBomFirstDate AS devBomFirstDate,
           sec.sendDate AS sendDate,
           sec.takeBackDate AS takeBackDate,
           w.ReceiveHeadSampleDate AS receiveHeadSampleDate,
           w.DevCheckComleteDate AS devCheckCompleteDate,
           IFNULL(w.IsDoubleSample, 0) AS isDoubleSample,
           COALESCE(sppd.CompleteDateOfXG, w.PaperReviseCompleteDate) AS paperReviseCompleteDate,
           w.SendHomColorSampleDate AS sendHomColorSampleDate,
           w.ReceiveHomColorSampleDate AS receiveHomColorSampleDate,
           w.ItemBomCompleteDate AS itemBomCompleteDate,
           db.devBomAuditDate AS devBomAuditDate,
           ib.itBomAuditDate AS itBomAuditDate
    FROM DS_Design ds
    JOIN WARN_Developmentprs w ON w.DsId = ds.Id
    LEFT JOIN WARN_SamplePaperProData sppd ON sppd.DsId = ds.Id
    LEFT JOIN (
        SELECT so.DsId AS dsId, MAX(spd.PaperCompleteDate) AS paperCompleteDate,
               MAX(spd.CutCompleteDate) AS cutCompleteDate, MAX(spd.TailorCompleteDate) AS tailorCompleteDate
        FROM DS_SampleOrder so
        JOIN DS_SampleProcessData spd ON spd.SampleOrderId = so.Id
        GROUP BY so.DsId
    ) sp ON sp.dsId = ds.Id
    LEFT JOIN (
        SELECT so.DsId AS dsId, MIN(ssp.SendDate) AS sendDate, MAX(ssp.TakeBackdDate) AS takeBackDate
        FROM DS_SampleOrder so
        JOIN DS_SampleSecProcess ssp ON ssp.SampleOrderId = so.Id
        GROUP BY so.DsId
    ) sec ON sec.dsId = ds.Id
    LEFT JOIN (
        SELECT DsId, MIN(CreateDate) AS devBomFirstDate,
               MAX(CASE WHEN AuditStatus = 3 THEN ModifyDate END) AS devBomAuditDate
        FROM DS_DevBomHeader GROUP BY DsId
    ) db ON db.DsId = ds.Id
    LEFT JOIN (
        SELECT sk.DsId AS dsId, MAX(CASE WHEN h.AuditStatus = 3 THEN h.ModifyDate END) AS itBomAuditDate
        FROM DS_ItemBomHeader h
        JOIN DS_ItemSkc sk ON sk.Id = h.ItemSkcId
        GROUP BY sk.DsId
    ) ib ON ib.dsId = ds.Id
    WHERE (:organizationId IS NULL OR ds.OrganizationId = :organizationId)
      AND (:designYear IS NULL OR ds.DesignYear = :designYear)
      AND (:designSeason IS NULL OR ds.DesignSeason LIKE :designSeason)
      AND (:designer IS NULL OR ds.Designer LIKE :designer)
      AND (:merchandiser IS NULL OR ds.Merchandiser LIKE :merchandiser)
      AND (:processCategory IS NULL OR ds.ProcessCategory = :processCategory)
  ) d
  GROUP BY d.processCategory',
 '[{"name":"organizationId","label":"品牌/组织ID","type":"number","required":false},
   {"name":"designYear","label":"设计年份","type":"text","required":false},
   {"name":"designSeason","label":"设计季节","type":"text","required":false},
   {"name":"designer","label":"设计师","type":"text","required":false},
   {"name":"merchandiser","label":"跟单员","type":"text","required":false},
   {"name":"processCategory","label":"工艺类别","type":"text","required":false}]',
 '[{"prop":"processCategory","label":"工艺类别","width":130},
   {"prop":"times","label":"下设计稿数","width":110,"summable":true},
   {"prop":"purchaseReadyDate","label":"物料齐备","width":100,"summable":true},
   {"prop":"notPurchaseReadyDate","label":"物料未齐备","width":110,"summable":true},
   {"prop":"paperCompleteDate","label":"纸样完成","width":100,"summable":true},
   {"prop":"notPaperCompleteDate","label":"纸样未完成","width":110,"summable":true},
   {"prop":"homMtrToHouseDate","label":"齐料下板房","width":110,"summable":true},
   {"prop":"notHomMtrToHouseDate","label":"齐料未下板房","width":120,"summable":true},
   {"prop":"cutCompleteDate","label":"裁版完成","width":100,"summable":true},
   {"prop":"notCutCompleteDate","label":"裁版未完成","width":110,"summable":true},
   {"prop":"tailorCompleteDate","label":"车版完成","width":100,"summable":true},
   {"prop":"notTailorCompleteDate","label":"车版未完成","width":110,"summable":true},
   {"prop":"devBomFirstDate","label":"排料完成","width":100,"summable":true},
   {"prop":"notDevBomFirstDate","label":"排料未完成","width":110,"summable":true},
   {"prop":"secOperCategory","label":"有二次工艺","width":110,"summable":true},
   {"prop":"sendDate","label":"工艺发出","width":100,"summable":true},
   {"prop":"takeBackDate","label":"工艺收回","width":100,"summable":true},
   {"prop":"notSecOperCategory","label":"工艺未发出","width":110,"summable":true},
   {"prop":"notBack","label":"工艺未收回","width":110,"summable":true},
   {"prop":"receiveHeadSampleDate","label":"收头样","width":100,"summable":true},
   {"prop":"notReceiveHeadSampleDate","label":"未收头样","width":110,"summable":true},
   {"prop":"devCheckCompleteDate","label":"审版完成","width":100,"summable":true},
   {"prop":"isDoubleSample","label":"双样衣数","width":100,"summable":true},
   {"prop":"paperReviseCompleteDate","label":"纸样修改完成","width":130,"summable":true},
   {"prop":"notPaperReviseCompleteDate","label":"纸样修改未完成","width":140,"summable":true},
   {"prop":"sendHomColorSampleDate","label":"发齐色样","width":100,"summable":true},
   {"prop":"receiveHomColorSampleDate","label":"收齐色样","width":100,"summable":true},
   {"prop":"totals","label":"总未完成","width":100,"summable":true},
   {"prop":"itemBomCompleteDate","label":"大货资料下发","width":120,"summable":true},
   {"prop":"devBomAuditDate","label":"核价完成","width":100,"summable":true},
   {"prop":"notDevBomAuditDate","label":"核价未完成","width":110,"summable":true},
   {"prop":"itBomAuditDate","label":"大货BOM完成","width":120,"summable":true}]',
 'processCategory ASC', 1, 1,
 '原系统按工艺类别汇总各节点完成/未完成数；明细口径同 WARN_DESIGN_DEV_DETAIL',
 NOW(), NOW());

-- ------------------------------------------------------------
-- 23. 产能匹配报表  /WARN/WARNBaseCapacityPlan/Index
--     按品类×月份对比：采购计划量、实际下单量、规划产能、规划×系数(最大产能)。
--     过去月份：实际/规划产能、计划/规划产能；未来月份：计划/最大产能、计划/规划产能。
-- ------------------------------------------------------------
DELETE FROM Rpt_Definition WHERE DefCode = 'WARN_CAPACITY_MATCH';
INSERT INTO Rpt_Definition
(Id, DefCode, DefName, DomainCode, SourceMenuUrl, SqlText, ParamSchema, ColumnSchema,
 DefaultSort, SupportExport, Enabled, Remark, CreateBy, CreateDate)
VALUES (
 'rpt-def-warn-capacity-match', 'WARN_CAPACITY_MATCH', '产能匹配报表', 'warn', '/WARN/WARNBaseCapacityPlan/Index',
 'SELECT m.styleName AS styleName,
         m.planYear AS planYear,
         m.poMonth AS poMonth,
         m.plnQty AS plnQty,
         m.qtyTotal AS qtyTotal,
         m.mthCapacity AS mthCapacity,
         m.maxMthCapacity AS maxMthCapacity,
         CASE WHEN m.mthCapacity = 0 THEN NULL
              WHEN m.isPast = 1 AND m.plnQty = 0 AND m.qtyTotal <> 0 THEN NULL
              WHEN m.isPast = 1 AND m.plnQty = 0 AND m.qtyTotal = 0 THEN NULL
              ELSE CONCAT(ROUND(m.baseQty / NULLIF(m.mthCapacity, 0) * 100, 2), ''%'')
         END AS standardRatio,
         CASE WHEN m.isPast = 0 THEN NULL
              WHEN m.mthCapacity = 0 THEN NULL
              WHEN m.plnQty = 0 THEN NULL
              WHEN m.qtyTotal = 0 THEN NULL
              ELSE CONCAT(ROUND(m.qtyTotal / NULLIF(m.mthCapacity, 0) * 100, 2), ''%'')
         END AS actualRatio,
         CASE WHEN m.isPast = 1 THEN NULL
              WHEN m.mthCapacity = 0 THEN NULL
              WHEN m.plnQty = 0 THEN ''无计划''
              ELSE CONCAT(ROUND(m.plnQty / NULLIF(m.maxMthCapacity, 0) * 100, 2), ''%'')
         END AS maxRatio
  FROM (
    SELECT p.styleName, p.planYear, p.poMonth, p.plnQty,
           IFNULL(a.qtyTotal, 0) AS qtyTotal,
           IFNULL(c.mthCapacity, 0) AS mthCapacity,
           IFNULL(c.maxMthCapacity, 0) AS maxMthCapacity,
           CASE WHEN p.planYear < YEAR(CURDATE()) OR (p.planYear = YEAR(CURDATE()) AND p.poMonth <= MONTH(CURDATE())) THEN 1 ELSE 0 END AS isPast,
           CASE WHEN p.planYear < YEAR(CURDATE()) OR (p.planYear = YEAR(CURDATE()) AND p.poMonth <= MONTH(CURDATE())) THEN IFNULL(a.qtyTotal, 0) ELSE p.plnQty END AS baseQty
    FROM (
        SELECT st.Name AS styleName, ps.PlanYear AS planYear, 1 AS poMonth, IFNULL(ps.Mth1, 0) AS plnQty FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
        UNION ALL SELECT st.Name, ps.PlanYear, 2, IFNULL(ps.Mth2, 0) FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
        UNION ALL SELECT st.Name, ps.PlanYear, 3, IFNULL(ps.Mth3, 0) FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
        UNION ALL SELECT st.Name, ps.PlanYear, 4, IFNULL(ps.Mth4, 0) FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
        UNION ALL SELECT st.Name, ps.PlanYear, 5, IFNULL(ps.Mth5, 0) FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
        UNION ALL SELECT st.Name, ps.PlanYear, 6, IFNULL(ps.Mth6, 0) FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
        UNION ALL SELECT st.Name, ps.PlanYear, 7, IFNULL(ps.Mth7, 0) FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
        UNION ALL SELECT st.Name, ps.PlanYear, 8, IFNULL(ps.Mth8, 0) FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
        UNION ALL SELECT st.Name, ps.PlanYear, 9, IFNULL(ps.Mth9, 0) FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
        UNION ALL SELECT st.Name, ps.PlanYear, 10, IFNULL(ps.Mth10, 0) FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
        UNION ALL SELECT st.Name, ps.PlanYear, 11, IFNULL(ps.Mth11, 0) FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
        UNION ALL SELECT st.Name, ps.PlanYear, 12, IFNULL(ps.Mth12, 0) FROM PLN_ItemPoLimitStyle ps JOIN BASE_StyleType st ON st.Id = ps.StyleType
    ) p
    LEFT JOIN (
        SELECT st.Name AS styleName, SUM(w.MthCapacity) AS mthCapacity,
               SUM(IFNULL(w.MthCapacity, 0) * IFNULL(w.CapacityCoefficient, 0)) AS maxMthCapacity
        FROM WARN_BaseCapacityPlan w
        JOIN BASE_StyleType st ON st.Id = w.StyleType
        GROUP BY st.Name
    ) c ON c.styleName = p.styleName
    LEFT JOIN (
        SELECT st.Name AS styleName, YEAR(pl.CreateDate) AS planYear, MONTH(pl.CreateDate) AS poMonth,
               SUM(IFNULL(pl.Qty_Total, 0)) AS qtyTotal
        FROM PO_ProductLine pl
        LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
        LEFT JOIN DS_Design ds ON ds.Id = sk.DsId
        LEFT JOIN BASE_StyleType st ON st.Id = ds.StyleType1
        GROUP BY st.Name, YEAR(pl.CreateDate), MONTH(pl.CreateDate)
    ) a ON a.styleName = p.styleName AND a.planYear = p.planYear AND a.poMonth = p.poMonth
    WHERE (:planYear IS NULL OR p.planYear = :planYear)
      AND (:styleName IS NULL OR p.styleName LIKE :styleName)
  ) m',
 '[{"name":"planYear","label":"计划年份","type":"number","required":false},
   {"name":"styleName","label":"品类名称","type":"text","required":false}]',
 '[{"prop":"styleName","label":"品类","width":180},
   {"prop":"planYear","label":"计划年份","width":100},
   {"prop":"poMonth","label":"月份","width":80},
   {"prop":"plnQty","label":"计划下单量","width":120,"summable":true},
   {"prop":"qtyTotal","label":"实际下单量","width":120,"summable":true},
   {"prop":"mthCapacity","label":"规划月产能","width":130,"summable":true},
   {"prop":"maxMthCapacity","label":"最大月产能(×系数)","width":170,"summable":true},
   {"prop":"standardRatio","label":"标准产能比","width":120},
   {"prop":"actualRatio","label":"实际产能比","width":120},
   {"prop":"maxRatio","label":"最大产能比","width":120}]',
 'styleName ASC, planYear ASC, poMonth ASC', 1, 1,
 '原系统按品类×月份对比计划量/实际量/规划产能与最大产能；过去月份看实际比，未来月份看计划比',
 NOW(), NOW());
