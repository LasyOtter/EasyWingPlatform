-- ============================================================================
-- SCM 供应链管理系统 MySQL 建表脚本（自动生成，覆盖全部有效表）
-- 类型映射：UNIQUEIDENTIFIER->CHAR(36)、NVARCHAR->VARCHAR、BIT->TINYINT(1)、FLOAT->DOUBLE
-- MySQL 8 行大小限制：VARCHAR(200) 全量降级为 TEXT（列多的表如 DS_Design 超 65535 字节）
-- 无外键约束（与设计文档一致）。
-- ============================================================================

DROP TABLE IF EXISTS `BASE_Color`;
CREATE TABLE `BASE_Color` (
    `Id` CHAR(36) NOT NULL,
    `Name` TEXT NULL,
    `Code` TEXT NULL,
    `CnCode` TEXT NULL,
    `Color16` TEXT NULL,
    `ColorRGB` TEXT NULL,
    `RankNo` INT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `PoColorCategory` TEXT NULL,
    `PoRemark` TEXT NULL,
    `PoCreateDate` DATETIME NULL,
    `PoCreateBy` TEXT NULL,
    `PoModifyBy` TEXT NULL,
    `PoModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_ComDataHeader`;
CREATE TABLE `BASE_ComDataHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `Name` TEXT NULL,
    `Code` TEXT NULL,
    `Category` TEXT NULL,
    `RankNo` INT NULL,
    `AttVal1` TEXT NULL,
    `AttVal2` TEXT NULL,
    `Remark` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `LineId` CHAR(36) NULL,
    `HeadCode` TEXT NULL,
    `TaoName` TEXT NULL,
    `VipName` TEXT NULL,
    `BrandId` INT NULL,
    `IamgePath` TEXT NULL,
    `QueryKeyword` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_ComReqField`;
CREATE TABLE `BASE_ComReqField` (
    `Id` CHAR(36) NOT NULL,
    `CategoryName` TEXT NULL,
    `CategoryCode` TEXT NULL,
    `FieldName` TEXT NULL,
    `FieldDesc` TEXT NULL,
    `FieldFormName` TEXT NULL,
    `IsReq` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `RankNo` INT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_ComReqFieldCross`;
CREATE TABLE `BASE_ComReqFieldCross` (
    `Id` CHAR(36) NOT NULL,
    `SourceId` TEXT NULL,
    `ReqFieldId` CHAR(36) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_Flie`;
CREATE TABLE `BASE_Flie` (
    `Id` CHAR(36) NOT NULL,
    `FileName` TEXT NULL,
    `FilePath` TEXT NULL,
    `FileType` TEXT NULL,
    `Category` TEXT NULL,
    `Category2` TEXT NULL,
    `SourceId` CHAR(36) NULL,
    `SourceTable` TEXT NULL,
    `IsDeleted` TINYINT(1) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_MaterielType`;
CREATE TABLE `BASE_MaterielType` (
    `Id` CHAR(36) NOT NULL,
    `Name` TEXT NULL,
    `EnName` TEXT NULL,
    `Code` TEXT NULL,
    `Loss` DOUBLE NULL,
    `IsTesting` INT NULL,
    `Remark` TEXT NULL,
    `ParentId` CHAR(36) NULL,
    `RankNo` INT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_MtrCalcUnit`;
CREATE TABLE `BASE_MtrCalcUnit` (
    `Id` CHAR(36) NOT NULL,
    `Name` TEXT NULL,
    `CalcUnit` TEXT NULL,
    `CalcCategory` TEXT NULL,
    `RankNo` INT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_MtrItem`;
CREATE TABLE `BASE_MtrItem` (
    `Id` CHAR(36) NOT NULL,
    `Name` TEXT NULL,
    `Code` TEXT NULL,
    `CostCategory` TEXT NULL,
    `RankNo` INT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_MtrNum`;
CREATE TABLE `BASE_MtrNum` (
    `Id` CHAR(36) NOT NULL,
    `Catagory` TEXT NULL,
    `CatagorySub` TEXT NULL,
    `MtrYear` INT NULL,
    `MtrMonth` INT NULL,
    `MtrDay` INT NULL,
    `CurIndex` INT NULL,
    `MtrNum` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_OrderCategory`;
CREATE TABLE `BASE_OrderCategory` (
    `Id` CHAR(36) NOT NULL,
    `Name` TEXT NULL,
    `Code` TEXT NULL,
    `InvDay` INT NULL,
    `RankNo` INT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_OrderNum`;
CREATE TABLE `BASE_OrderNum` (
    `Id` CHAR(36) NOT NULL,
    `Catagory` TEXT NULL,
    `OrderYear` INT NULL,
    `OrderMonth` INT NULL,
    `OrderDay` INT NULL,
    `CurIndex` INT NULL,
    `OrderNum` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_QualityStandard`;
CREATE TABLE `BASE_QualityStandard` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `StandardNum` TEXT NULL,
    `StandardName` TEXT NULL,
    `Category` TEXT NULL,
    `Explain` TEXT NULL,
    `QualityGrade` TEXT NULL,
    `BillDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_Region`;
CREATE TABLE `BASE_Region` (
    `Id` INT NOT NULL AUTO_INCREMENT,
    `region_id` VARCHAR(255) NULL,
    `region_code` TEXT NULL,
    `region_name` TEXT NULL,
    `parent_id` VARCHAR(255) NULL,
    `region_level` VARCHAR(255) NULL,
    `region_order` VARCHAR(255) NULL,
    `region_name_en` TEXT NULL,
    `region_shortname_en` TEXT NULL,
    `region_area` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_SaleCategory`;
CREATE TABLE `BASE_SaleCategory` (
    `Id` CHAR(36) NOT NULL,
    `Name` TEXT NULL,
    `Code` TEXT NULL,
    `InvDay` INT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_SamplePattern`;
CREATE TABLE `BASE_SamplePattern` (
    `Id` CHAR(36) NOT NULL,
    `Name` TEXT NULL,
    `Code` TEXT NULL,
    `Category` TEXT NULL,
    `Describe` TEXT NULL,
    `Deduction` DOUBLE NULL,
    `RankNo` INT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_Size`;
CREATE TABLE `BASE_Size` (
    `Id` CHAR(36) NOT NULL,
    `RankNo` INT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `SizeCode` TEXT NULL,
    `SizeName` TEXT NULL,
    `XS_Size` TEXT NULL,
    `XS_ModelNum` TEXT NULL,
    `XS_Code` TEXT NULL,
    `S_Size` TEXT NULL,
    `S_ModelNum` TEXT NULL,
    `S_Code` TEXT NULL,
    `L_Size` TEXT NULL,
    `L_ModelNum` TEXT NULL,
    `L_Code` TEXT NULL,
    `M_Size` TEXT NULL,
    `M_ModelNum` TEXT NULL,
    `M_Code` TEXT NULL,
    `XL_Size` TEXT NULL,
    `XL_ModelNum` TEXT NULL,
    `XL_Code` TEXT NULL,
    `XXL_Size` TEXT NULL,
    `XXL_ModelNum` TEXT NULL,
    `XXL_Code` TEXT NULL,
    `XXXL_Size` TEXT NULL,
    `XXXL_ModelNum` TEXT NULL,
    `XXXL_Code` TEXT NULL,
    `XXXXL_Size` TEXT NULL,
    `XXXXL_ModelNum` TEXT NULL,
    `XXXXL_Code` TEXT NULL,
    `XXXXXL_Size` TEXT NULL,
    `XXXXXL_ModelNum` TEXT NULL,
    `XXXXXL_Code` TEXT NULL,
    `F_Size` TEXT NULL,
    `F_ModelNum` TEXT NULL,
    `F_Code` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_StyleType`;
CREATE TABLE `BASE_StyleType` (
    `Id` CHAR(36) NOT NULL,
    `Name` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `EnName` TEXT NULL,
    `ParentId` CHAR(36) NULL,
    `MtrSizeMaterielId` CHAR(36) NULL,
    `MtrSizeMaterielId2` CHAR(36) NULL,
    `MtrPackAccessoryId` CHAR(36) NULL,
    `BaseSizeId` CHAR(36) NULL,
    `DsMfgTplId` CHAR(36) NULL,
    `Code` TEXT NULL,
    `StyleCategory` TEXT NULL,
    `RankNo` INT NULL,
    `VipSizeTplName` TEXT NULL,
    `SizeTplToPicName` TEXT NULL,
    `VipStyle2Name` TEXT NULL,
    `VipStyle2Code` TEXT NULL,
    `VipStyle3Name` TEXT NULL,
    `VipStyle3Code` TEXT NULL,
    `ItemName` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `TagPriceMax` DOUBLE NULL,
    `DefDsSleeveLength` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_Wash`;
CREATE TABLE `BASE_Wash` (
    `Id` CHAR(36) NOT NULL,
    `Code` TEXT NULL,
    `WashName` TEXT NULL,
    `WashExplain` TEXT NULL,
    `MaintainExplain` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_WashIcon`;
CREATE TABLE `BASE_WashIcon` (
    `Id` CHAR(36) NOT NULL,
    `WashName` TEXT NULL,
    `WashImagePath` TEXT NULL,
    `WashExplain` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `RankNo` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `WashNameOfTryOnPic` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BASE_WashIconCross`;
CREATE TABLE `BASE_WashIconCross` (
    `Id` CHAR(36) NOT NULL,
    `WashId` CHAR(36) NULL,
    `WashIconId` CHAR(36) NULL,
    `IsEnabled` TINYINT(1) NULL,
    `RankNo` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BI_OPM_YearSeasonPlan`;
CREATE TABLE `BI_OPM_YearSeasonPlan` (
    `Id` INT NOT NULL,
    `BrandName` TEXT NULL,
    `PlanMth` DATETIME NULL,
    `Season` TEXT NULL,
    `SaleQty` INT NULL,
    `PoQty` INT NULL,
    `PoQtyOfSD` INT NULL,
    `PoQtyOfFD` INT NULL,
    `StorageQty` INT NULL,
    `TraQty` INT NULL,
    `InvQty` INT NULL,
    `RetInWhQty` INT NULL,
    `RetInWhRealQty` INT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `CptDate` DATETIME NULL,
    `PoQtyOfInc` INT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `BI_OPM_YearSeasonPlan_Inc`;
CREATE TABLE `BI_OPM_YearSeasonPlan_Inc` (
    `Id` CHAR(36) NOT NULL,
    `BrandName` TEXT NULL,
    `PlanMth` DATETIME NULL,
    `SpringInc` INT NULL,
    `SummerInc` INT NULL,
    `AutumnInc` INT NULL,
    `WinterInc` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `CST_BaseIngredients`;
CREATE TABLE `CST_BaseIngredients` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `VdCode` TEXT NULL,
    `Category` TEXT NULL,
    `ItemCategory` TEXT NULL,
    `ItemName` TEXT NULL,
    `MinStandard` TEXT NULL,
    `BaseStandard` TEXT NULL,
    `MtrUnit` TEXT NULL,
    `BasePrice` DOUBLE NULL,
    `IncreaseInch` DOUBLE NULL,
    `ReducingInch` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `CST_Ingredients`;
CREATE TABLE `CST_Ingredients` (
    `Id` CHAR(36) NOT NULL,
    `BiId` CHAR(36) NULL,
    `DsId` CHAR(36) NULL,
    `Category` TEXT NULL,
    `ItemName` TEXT NULL,
    `MtrStandard` TEXT NULL,
    `UserPart` TEXT NULL,
    `MtrUnit` TEXT NULL,
    `UnitQty` DOUBLE NULL,
    `VdCode` TEXT NULL,
    `CostAmt` DOUBLE NULL,
    `CreateFrom` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `ColorId` CHAR(36) NULL,
    `VdColorName` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `CST_IngredientsVdColor`;
CREATE TABLE `CST_IngredientsVdColor` (
    `Id` CHAR(36) NOT NULL,
    `Category` TEXT NULL,
    `DsId` CHAR(36) NULL,
    `ColorId` CHAR(36) NULL,
    `VdColorName` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `CST_ProcessCost`;
CREATE TABLE `CST_ProcessCost` (
    `Id` CHAR(36) NOT NULL,
    `Category` TEXT NULL,
    `ColorId` CHAR(36) NULL,
    `CostUnit` TEXT NULL,
    `UseNum` DOUBLE NULL,
    `Price` DOUBLE NULL,
    `DevPrice` DOUBLE NULL,
    `PriceLevel1` DOUBLE NULL,
    `PriceLevel2` DOUBLE NULL,
    `PriceLevel3` DOUBLE NULL,
    `PriceLevel4` DOUBLE NULL,
    `PriceLevel5` DOUBLE NULL,
    `TaxPoint` DOUBLE NULL,
    `CreateFrom` TEXT NULL,
    `Remark` TEXT NULL,
    `ProcessCategory` TEXT NULL,
    `ProcessVdId` CHAR(36) NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `IsContainTaxProfit` TINYINT(1) NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `CST_VdMtrPrice`;
CREATE TABLE `CST_VdMtrPrice` (
    `Id` CHAR(36) NOT NULL,
    `VdId` CHAR(36) NULL,
    `VdMtrId` CHAR(36) NULL,
    `ItemPrice` DOUBLE NULL,
    `TaxPoint` DOUBLE NULL,
    `StartDate` DATETIME NULL,
    `EndDate` DATETIME NULL,
    `OldStartDate` DATETIME NULL,
    `OldEndDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `MtrCardRemark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `ItemPriceCpt` DOUBLE NULL,
    `ItemPriceCptDesc` TEXT NULL,
    `IsCptItemPrice` TINYINT(1) NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_BandData`;
CREATE TABLE `DS_BandData` (
    `Id` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `BandYear` INT NULL,
    `DsBand` TEXT NULL,
    `ItemBand` TEXT NULL,
    `NewDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_BomCostHeader`;
CREATE TABLE `DS_BomCostHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `BomHeadId` CHAR(36) NULL,
    `BomCost1` DOUBLE NULL,
    `BomCost2` DOUBLE NULL,
    `BomCost3` DOUBLE NULL,
    `BomCost4` DOUBLE NULL,
    `BomCost5` DOUBLE NULL,
    `BomType` TEXT NULL,
    `DisText` TEXT NULL,
    `Tax` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_BomCostLine`;
CREATE TABLE `DS_BomCostLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MtrType` TEXT NULL,
    `IsCustom` INT NULL,
    `ItemCode` TEXT NULL,
    `VdShortName` TEXT NULL,
    `UsePart` TEXT NULL,
    `UseNum` DOUBLE NULL,
    `Level1` DOUBLE NULL,
    `Level2` DOUBLE NULL,
    `Level3` DOUBLE NULL,
    `Level4` DOUBLE NULL,
    `Level5` DOUBLE NULL,
    `MtrPrice` DOUBLE NULL,
    `CostAmt1` DOUBLE NULL,
    `CostAmt2` DOUBLE NULL,
    `CostAmt3` DOUBLE NULL,
    `CostAmt4` DOUBLE NULL,
    `CostAmt5` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_BomMtrOutCheck`;
CREATE TABLE `DS_BomMtrOutCheck` (
    `Id` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `DsId` CHAR(36) NULL,
    `ColorId` CHAR(36) NULL,
    `MtrCatagory` TEXT NULL,
    `MtrCodeId` CHAR(36) NULL,
    `VdMtrId` CHAR(36) NULL,
    `OldVdMtrId` CHAR(36) NULL,
    `DevBomLineId` CHAR(36) NULL,
    `IsNeedCheck` TINYINT(1) NULL,
    `IsEnabled` TINYINT(1) NULL,
    `ToCheckStatus` TEXT NULL,
    `ToCheckDate` DATETIME NULL,
    `ToCheckUser` TEXT NULL,
    `CheckModifyBy` TEXT NULL,
    `CheckModifyDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `OperateRemark` TEXT NULL,
    `CreateFrom` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `AuditStatus` INT NULL,
    `AuditUser` TEXT NULL,
    `AuditStep` TEXT NULL,
    `AuditStepNext` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_CostControl`;
CREATE TABLE `DS_CostControl` (
    `Id` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `MtrCost` DOUBLE NULL,
    `ProcCost` DOUBLE NULL,
    `SecProcTech` DOUBLE NULL,
    `Accessories` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_Design`;
CREATE TABLE `DS_Design` (
    `Id` CHAR(36) NOT NULL,
    `OldDsId` CHAR(36) NULL,
    `IsEnabled` TINYINT(1) NULL,
    `DesignStatus` VARCHAR(32) NULL,
    `PhyThicknessIndex` CHAR(36) NULL,
    `PhyElasticIndex` CHAR(36) NULL,
    `PhyTextureTouch` TEXT NULL,
    `DesignCode` TEXT NULL,
    `BrandCode` TEXT NULL,
    `DesignYear` INT NULL,
    `ItemSpu` TEXT NULL,
    `DesignSeason` TEXT NULL,
    `Band` TEXT NULL,
    `BandId` CHAR(36) NULL,
    `Merchandiser` TEXT NULL,
    `Platform` TEXT NULL,
    `SELevel` TEXT NULL,
    `ProductStyle` TEXT NULL,
    `Designer` TEXT NULL,
    `DesignerOrgId` INT NULL,
    `DesignDate` DATETIME NULL,
    `PlanNewDate` DATETIME NULL,
    `DevCategory` TEXT NULL,
    `Positioning` TEXT NULL,
    `StyleType1` CHAR(36) NULL,
    `ProcessCategory` TEXT NULL,
    `SecOperCategory` TEXT NULL,
    `SecOperCategoryFromProcessCost` TEXT NULL,
    `StyleDesc` TEXT NULL,
    `SellingPoint` TEXT NULL,
    `SizeGroup` TEXT NULL,
    `ItemNameRemark` TEXT NULL,
    `Remark` TEXT NULL,
    `DsTheme` TEXT NULL,
    `DsSeries` TEXT NULL,
    `DsPattern` TEXT NULL,
    `DsSleeveStyle` TEXT NULL,
    `DsSleeveLength` TEXT NULL,
    `DsGroupStyle` TEXT NULL,
    `DsStyle` TEXT NULL,
    `DsTmallStyle` TEXT NULL,
    `DsVipStyle` TEXT NULL,
    `DsPopularElement` TEXT NULL,
    `DsSilhouetteStyle` TEXT NULL,
    `DsProductMix` TEXT NULL,
    `DsProductStyle` TEXT NULL,
    `DsCuttingRequirement` TEXT NULL,
    `DsSpecialProcess` TEXT NULL,
    `DsRealPocket` TEXT NULL,
    `DsUnRealPocket` TEXT NULL,
    `DsDismountable` TEXT NULL,
    `DsWoolenSpecialProcess` TEXT NULL,
    `DsSkirtStyle` TEXT NULL,
    `DsPantsStyle` TEXT NULL,
    `DsElement` TEXT NULL,
    `DsDNA` TEXT NULL,
    `DsSuitPeople` TEXT NULL,
    `DsWaistStyle` TEXT NULL,
    `DsShoulderStyle` TEXT NULL,
    `DsTopFly` TEXT NULL,
    `DsFrontFly` TEXT NULL,
    `DsModel` TEXT NULL,
    `DsWoolSize` TEXT NULL,
    `DsLayoutScore` DOUBLE NULL,
    `DsTargetCost` DOUBLE NULL,
    `DsSex` TEXT NULL,
    `DsDress` TEXT NULL,
    `DsFun` TEXT NULL,
    `DsLining` TEXT NULL,
    `DsLiner` TEXT NULL,
    `DsSuitOcc` TEXT NULL,
    `DsSuitSeason` TEXT NULL,
    `DsSuitAge` TEXT NULL,
    `DsPatternCulture` TEXT NULL,
    `DsRemark` TEXT NULL,
    `WxDsZBKS` TEXT NULL,
    `WxDsDKPS` TEXT NULL,
    `WxDsZBHD` TEXT NULL,
    `WxDsCP` TEXT NULL,
    `WxDsYWGQ` TEXT NULL,
    `WxDsWXKS` TEXT NULL,
    `WxDsJDYS` TEXT NULL,
    `WxDsGN` TEXT NULL,
    `DsCompleteUser` TEXT NULL,
    `DsCompleteDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `SampleCategory` TEXT NULL,
    `DesignImagePath` TEXT NULL,
    `MtrSeri` TEXT NULL,
    `MtrShow` TEXT NULL,
    `DesignCodeNew` TEXT NULL,
    `TechBaseSizeName` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_DesignMfgOrder`;
CREATE TABLE `DS_DesignMfgOrder` (
    `Id` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `OrderNum` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_DesignMfgSizeHeader`;
CREATE TABLE `DS_DesignMfgSizeHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `GyfjtFilePath` TEXT NULL,
    `CrbFilePath` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_DesignMfgSizeLine`;
CREATE TABLE `DS_DesignMfgSizeLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MeasurePart` TEXT NULL,
    `MeasureMethod` TEXT NULL,
    `XS_Value` DOUBLE NULL,
    `S_Value` DOUBLE NULL,
    `M_Value` DOUBLE NULL,
    `L_Value` DOUBLE NULL,
    `XL_Value` DOUBLE NULL,
    `XXL_Value` DOUBLE NULL,
    `XXXL_Value` DOUBLE NULL,
    `XXXXL_Value` DOUBLE NULL,
    `XXXXXL_Value` DOUBLE NULL,
    `F_Value` DOUBLE NULL,
    `ErrorValue` DOUBLE NULL,
    `StepValue` DOUBLE NULL,
    `StepValue2` DOUBLE NULL,
    `RankNo` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `CreateFrom` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_DesignMfgTechReq`;
CREATE TABLE `DS_DesignMfgTechReq` (
    `Id` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `CutTechRequire` TEXT NULL,
    `SecProcessRequire` TEXT NULL,
    `ItemTechTplId` CHAR(36) NULL,
    `TailorRequire` TEXT NULL,
    `TailAndPackRequire` TEXT NULL,
    `TechRiskRemark` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_DesignMfgTplHeader`;
CREATE TABLE `DS_DesignMfgTplHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `Name` TEXT NULL,
    `Code` TEXT NULL,
    `RankNo` INT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `CutTechRequire` TEXT NULL,
    `SecProcessRequire` TEXT NULL,
    `TailorRequire` TEXT NULL,
    `TailAndPackRequire` TEXT NULL,
    `TechRiskRemark` TEXT NULL,
    `ItemTechTplId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_DesignMfgTplMeasureLine`;
CREATE TABLE `DS_DesignMfgTplMeasureLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MeasurePart` TEXT NULL,
    `MeasureMethod` TEXT NULL,
    `RankNo` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_DevBomHeader`;
CREATE TABLE `DS_DevBomHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `BomStatus` TEXT NULL,
    `MtrSizeMaterielId2` CHAR(36) NULL,
    `MtrPackAccessoryId` CHAR(36) NULL,
    `Category` TEXT NULL,
    `ColorId` CHAR(36) NULL,
    `CreateFrom` TEXT NULL,
    `OrderStatus` TEXT NULL,
    `ConfirmOrderBy` TEXT NULL,
    `ConfirmOrderDate` DATETIME NULL,
    `CancelOrderBy` TEXT NULL,
    `CancelOrderDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `BillCostOfToDhLevel1` DOUBLE NULL,
    `BillCostOfToDhLevel2` DOUBLE NULL,
    `BillCostOfToDhLevel3` DOUBLE NULL,
    `BillCostOfToDhLevel4` DOUBLE NULL,
    `DisperseQtyOfToDh` DOUBLE NULL,
    `ProcessCostAmtOfToDh` DOUBLE NULL,
    `NoPriceMtrOfToDh` TEXT NULL,
    `BillCostOfToDhDate` DATETIME NULL,
    `BillCostOfToDhBy` TEXT NULL,
    `BillCostOfSd` DOUBLE NULL,
    `AuditStatus` INT NULL DEFAULT 0,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_DevBomLine`;
CREATE TABLE `DS_DevBomLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MtrCatagory` TEXT NULL,
    `IsCustom` INT NULL,
    `MtrCodeId` CHAR(36) NULL,
    `VdMtrId` CHAR(36) NULL,
    `UsePart` TEXT NULL,
    `UseNum` DOUBLE NULL,
    `ItemUseNum` DOUBLE NULL,
    `NewUseNum` DOUBLE NULL,
    `EffectiveMtrWidth` DOUBLE NULL,
    `IsCountDis` TINYINT(1) NULL,
    `IsEnabled` TINYINT(1) NULL,
    `ExpirationDate` DATETIME NULL,
    `Wastage` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `WashingShrinkage_Z` DOUBLE NULL,
    `WashingShrinkage_H` DOUBLE NULL,
    `WashingShrinkage_Z_Y` DOUBLE NULL,
    `WashingShrinkage_H_Y` DOUBLE NULL,
    `WashingShrinkage_Z_H` DOUBLE NULL,
    `WashingShrinkage_H_H` DOUBLE NULL,
    `WashingShrinkageModifyBy` TEXT NULL,
    `WashingShrinkageModifyDate` DATETIME NULL,
    `FromBomLineId` CHAR(36) NULL,
    `CreateFrom` TEXT NULL,
    `MtrChangeLogHis` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_ItemBarCode`;
CREATE TABLE `DS_ItemBarCode` (
    `Id` CHAR(36) NOT NULL,
    `ItemSkc` TEXT NULL,
    `ItemSku` TEXT NULL,
    `ItemBarCode` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `GuiGe` TEXT NULL,
    `Msg` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_ItemBomHeader`;
CREATE TABLE `DS_ItemBomHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `ItemSkcId` CHAR(36) NULL,
    `MtrSizeMaterielId` CHAR(36) NULL,
    `MtrSizeMaterielId2` CHAR(36) NULL,
    `MtrPackAccessoryId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_ItemBomLine`;
CREATE TABLE `DS_ItemBomLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MtrCatagory` TEXT NULL,
    `IsCustom` INT NULL,
    `MtrCodeId` CHAR(36) NULL,
    `VdMtrId` CHAR(36) NULL,
    `EffectiveMtrWidth` DOUBLE NULL,
    `UsePart` TEXT NULL,
    `BevUseNum` DOUBLE NULL,
    `ItemUseNum` DOUBLE NULL,
    `NewUseNum` DOUBLE NULL,
    `Wastage` DOUBLE NULL,
    `IsCountDis` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_ItemCertificate`;
CREATE TABLE `DS_ItemCertificate` (
    `Id` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `ItemSkc` TEXT NULL,
    `ItemSku` TEXT NULL,
    `SizeCode` TEXT NULL,
    `SizeName` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_ItemPaper`;
CREATE TABLE `DS_ItemPaper` (
    `Id` CHAR(36) NOT NULL,
    `ItemSpu` TEXT NULL,
    `ColorId` CHAR(36) NULL,
    `ItemPaperFilePath` TEXT NULL,
    `ItemPaperFileName` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_ItemProp`;
CREATE TABLE `DS_ItemProp` (
    `Id` CHAR(36) NOT NULL,
    `PropName` TEXT NULL,
    `PropCode` TEXT NULL,
    `PropNameOfTM` TEXT NULL,
    `PropNameOfVIP` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `UpdRemark` TEXT NULL,
    `Remark` TEXT NULL,
    `RankNo` INT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_ItemPropItemClassCross`;
CREATE TABLE `DS_ItemPropItemClassCross` (
    `Id` CHAR(36) NOT NULL,
    `StyleType2` CHAR(36) NULL,
    `ItemClass` TEXT NULL,
    `ItemClassOfTM` TEXT NULL,
    `ItemClassOfVIP` TEXT NULL,
    `ItemPropId` CHAR(36) NULL,
    `ItemPropName` TEXT NULL,
    `ItemPropNameOfTM` TEXT NULL,
    `ItemPropNameOfVIP` TEXT NULL,
    `IsReq` TINYINT(1) NULL,
    `IsReqOfTM` TINYINT(1) NULL,
    `IsReqOfVIP` TINYINT(1) NULL,
    `DataType` TEXT NULL,
    `DataTypeOfTM` TEXT NULL,
    `DataTypeOfVIP` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `RankNo` INT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `UpdRemark` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_ItemPropItemClassCrossVal`;
CREATE TABLE `DS_ItemPropItemClassCrossVal` (
    `Id` CHAR(36) NOT NULL,
    `ItemPropItemClassCrossId` CHAR(36) NULL,
    `PropValue` TEXT NULL,
    `QueryKeyword` TEXT NULL,
    `Platform` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `RankNo` INT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `UpdRemark` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_ItemSkc`;
CREATE TABLE `DS_ItemSkc` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `ItemStatus` VARCHAR(32) NULL,
    `ItemSpu` TEXT NULL,
    `ItemSkc` TEXT NULL,
    `ItemName` TEXT NULL,
    `ItemTitle` TEXT NULL,
    `Positioning` TEXT NULL,
    `NewDate` DATETIME NULL,
    `StandardPrice` DOUBLE NULL,
    `StandardPrice2` DOUBLE NULL,
    `OnePrice` DOUBLE NULL,
    `TagPrice` DOUBLE NULL,
    `TagPriceUnder` DOUBLE NULL,
    `SizeGroup` TEXT NULL,
    `SeasonPreAttr` TEXT NULL,
    `SeasonMidAttr` TEXT NULL,
    `NewDateChange` DATETIME NULL,
    `NewDateActual` DATETIME NULL,
    `ChannelCategory` TEXT NULL,
    `ItemUnit` TEXT NULL,
    `OutsideItemSpu` TEXT NULL,
    `PoYear` TEXT NULL,
    `Remark` TEXT NULL,
    `ItemSkcImagePath` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `S_SecProcessVd` TEXT NULL,
    `S_ItemClass` TEXT NULL,
    `DsId` CHAR(36) NULL,
    `ColorId` CHAR(36) NULL,
    PRIMARY KEY (`Id`),
    KEY `idx_itemskc_ds_color` (`DsId`, `ColorId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_ItemSkcPrice`;
CREATE TABLE `DS_ItemSkcPrice` (
    `Id` CHAR(36) NOT NULL,
    `ItemSkcId` VARCHAR(36) NULL,
    `ItemSkc` TEXT NULL,
    `StandardPrice` DOUBLE NULL,
    `StandardPrice2` DOUBLE NULL,
    `OnePrice` DOUBLE NULL,
    `TagPrice` DOUBLE NULL,
    `TagPriceUnder` DOUBLE NULL,
    `Reason` VARCHAR(500) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `Remark` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_ItemSkcUnderLine`;
CREATE TABLE `DS_ItemSkcUnderLine` (
    `Id` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `DsId` CHAR(36) NULL,
    `ColorId` CHAR(36) NULL,
    `ItemSpu` TEXT NULL,
    `ItemSkc` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_OutItemTechAttr`;
CREATE TABLE `DS_OutItemTechAttr` (
    `Id` CHAR(36) NOT NULL,
    `BrandName` TEXT NULL,
    `ItemCode` TEXT NULL,
    `SizeGroup` TEXT NULL,
    `ItemName` TEXT NULL,
    `QcCode` TEXT NULL,
    `ColorId` CHAR(36) NULL,
    `TechGPerMeter` DOUBLE NULL,
    `TechStyle` TEXT NULL,
    `TechBWHStyle` TEXT NULL,
    `TechCollarStyle` TEXT NULL,
    `TechTechnology` TEXT NULL,
    `TechClothesLength` TEXT NULL,
    `TechQualityStandard` TEXT NULL,
    `TechQualityStandard2` TEXT NULL,
    `TechQualityStandard3` TEXT NULL,
    `TechSafetyStyle` TEXT NULL,
    `TechJean` TEXT NULL,
    `TechQualityGrade` TEXT NULL,
    `TechWashCareLabel` TEXT NULL,
    `TechModelStyle` TEXT NULL,
    `TechBasis` TEXT NULL,
    `TechBasis2` TEXT NULL,
    `TechBasis3` TEXT NULL,
    `TechBasisIsCheck` TINYINT(1) NULL,
    `TechBasisCheckMsg` TEXT NULL,
    `TechBasisContent` TEXT NULL,
    `TechTrouserLen` TEXT NULL,
    `TechSkirtLen` TEXT NULL,
    `TechBaseSizeId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_OutsideItem`;
CREATE TABLE `DS_OutsideItem` (
    `Id` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `DesignCode` TEXT NULL,
    `DsId` CHAR(36) NULL,
    `BrandName` TEXT NULL,
    `ColorId` CHAR(36) NULL,
    `ColorName` TEXT NULL,
    `ItemSkc` TEXT NULL,
    `DesignYear` INT NULL,
    `DesignSeason` TEXT NULL,
    `StyleType1` CHAR(36) NULL,
    `StyleType2` CHAR(36) NULL,
    `StyleType3` CHAR(36) NULL,
    `StyleType1Name` TEXT NULL,
    `StyleType2Name` TEXT NULL,
    `StyleType3Name` TEXT NULL,
    `ProcessCategory` TEXT NULL,
    `DevCategory` TEXT NULL,
    `DsRemark` TEXT NULL,
    `Platform` TEXT NULL,
    `Remark` TEXT NULL,
    `StandardPrice` DOUBLE NULL,
    `TagPrice` DOUBLE NULL,
    `VdId` CHAR(36) NULL,
    `VdShortName` TEXT NULL,
    `TechQualityGrade` TEXT NULL,
    `TechSafetyStyle` TEXT NULL,
    `TechWashCareLabel` TEXT NULL,
    `TechBaseSizeId` CHAR(36) NULL,
    `TechBaseSizeName` TEXT NULL,
    `TechQualityStandard` TEXT NULL,
    `TechQualityStandard2` TEXT NULL,
    `TechSxwnCategory` TEXT NULL,
    `TechSxwnCategory2` TEXT NULL,
    `TechBasis` TEXT NULL,
    `TechBasis2` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_Sample`;
CREATE TABLE `DS_Sample` (
    `Id` CHAR(36) NOT NULL,
    `SampleNo` TEXT NULL,
    `SampleSource` TEXT NULL,
    `SampleCategory` TEXT NULL,
    `SampleOrderId` CHAR(36) NULL,
    `DesignCode` TEXT NULL,
    `ColorId` CHAR(36) NULL,
    `StyleType1` CHAR(36) NULL,
    `StyleType2` CHAR(36) NULL,
    `StyleType3` CHAR(36) NULL,
    `WarehouseId` CHAR(36) NULL,
    `SampleStatus` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_SampleCut`;
CREATE TABLE `DS_SampleCut` (
    `Id` CHAR(36) NOT NULL,
    `SampleOrderId` CHAR(36) NULL,
    `MtrCompleteDate` DATETIME NULL,
    `DosingCompleteDate` DATETIME NULL,
    `DosingUser` TEXT NULL,
    `CutUser` TEXT NULL,
    `CutNum` INT NULL,
    `CutUnitPrice` DOUBLE NULL,
    `DelayReason` TEXT NULL,
    `CutCompleteDate` DATETIME NULL,
    `ReceiveEmbroiderDate` DATETIME NULL,
    `CutRemark` TEXT NULL,
    `ComleteStatus` VARCHAR(255) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `JxMonth` DATETIME NULL,
    `JxAmt` DOUBLE NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_SampleDesignerCheck`;
CREATE TABLE `DS_SampleDesignerCheck` (
    `Id` CHAR(36) NOT NULL,
    `SampleOrderId` CHAR(36) NULL,
    `ReceiveSampleDate` DATETIME NULL,
    `ReceiveSampleNum` INT NULL,
    `SampleScore` DOUBLE NULL,
    `PairCompleteDate` DATETIME NULL,
    `ShotCompleteDate` DATETIME NULL,
    `CheckCompleteDate` DATETIME NULL,
    `DesignerOpinion` TEXT NULL,
    `ComleteStatus` VARCHAR(255) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_SampleDevelopCheck`;
CREATE TABLE `DS_SampleDevelopCheck` (
    `Id` CHAR(36) NOT NULL,
    `SampleOrderId` CHAR(36) NULL,
    `CheckDate` DATETIME NULL,
    `CheckMan` TEXT NULL,
    `PaperOpinion` TEXT NULL,
    `TechOpinion` TEXT NULL,
    `CheckResultCategory` TEXT NULL,
    `CheckResultDate` DATETIME NULL,
    `CheckRemark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_SampleLoan`;
CREATE TABLE `DS_SampleLoan` (
    `Id` CHAR(36) NOT NULL,
    `SampleId` CHAR(36) NULL,
    `LoanWarehouseId` CHAR(36) NULL,
    `LoanUser` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_SampleOrder`;
CREATE TABLE `DS_SampleOrder` (
    `Id` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `DsId` CHAR(36) NULL,
    `Status` TEXT NULL,
    `Category` TEXT NULL,
    `Reason` TEXT NULL,
    `SampleTime` INT NULL,
    `SampleNum` INT NULL,
    `IsMtrReady` TINYINT(1) NULL,
    `DevelopType` TEXT NULL,
    `DevelopVdId` CHAR(36) NULL,
    `CompleteDate` DATETIME NULL,
    `SampleRemark` TEXT NULL,
    `DoSampleRemark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_SampleOutProcess`;
CREATE TABLE `DS_SampleOutProcess` (
    `Id` CHAR(36) NOT NULL,
    `SampleOrderId` CHAR(36) NULL,
    `ReceiveDraftDesignDate` DATETIME NULL,
    `Merchandiser` TEXT NULL,
    `ProcessVdId` CHAR(36) NULL,
    `ProcessPrice` DOUBLE NULL,
    `ProcessCategory` TEXT NULL,
    `SendDate` DATETIME NULL,
    `CompleteDate` DATETIME NULL,
    `ProcessRemark` TEXT NULL,
    `ComleteStatus` VARCHAR(255) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_SamplePaper`;
CREATE TABLE `DS_SamplePaper` (
    `Id` CHAR(36) NOT NULL,
    `SampleOrderId` CHAR(36) NULL,
    `ReceiveLayoutDate` DATETIME NULL,
    `PaperUser` TEXT NULL,
    `PaperCategory` TEXT NULL,
    `PaperNum` INT NULL,
    `PaparCoefficient` DOUBLE NULL,
    `CompleteDate` DATETIME NULL,
    `PaperRemark` TEXT NULL,
    `ComleteStatus` INT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_SampleProcessData`;
CREATE TABLE `DS_SampleProcessData` (
    `Id` CHAR(36) NOT NULL,
    `SampleOrderId` CHAR(36) NULL,
    `ReceiveLayoutDate` DATETIME NULL,
    `PaperDownDate` DATETIME NULL,
    `PaperUser` TEXT NULL,
    `PaperCategory` TEXT NULL,
    `PaperNum` INT NULL,
    `PaparCoefficient` DOUBLE NULL,
    `PaperCompleteDate` DATETIME NULL,
    `PaperRemark` TEXT NULL,
    `CutCompleteDate` DATETIME NULL,
    `CutUser` TEXT NULL,
    `CutNum` INT NULL,
    `TailorCompleteDate` DATETIME NULL,
    `TailorNum` INT NULL,
    `TailorUser` TEXT NULL,
    `CheckPriceCompleteDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` TEXT NULL,
    `Att2` TEXT NULL,
    `Att3` TEXT NULL,
    `Att4` DOUBLE NULL,
    `Att5` DOUBLE NULL,
    `Att6` DOUBLE NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_SampleReturn`;
CREATE TABLE `DS_SampleReturn` (
    `Id` CHAR(36) NOT NULL,
    `SampleId` CHAR(36) NULL,
    `SampleLoanId` CHAR(36) NULL,
    `ReturnWarehouseId` CHAR(36) NULL,
    `ReturnUser` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_SampleSecProcess`;
CREATE TABLE `DS_SampleSecProcess` (
    `Id` CHAR(36) NOT NULL,
    `SampleOrderId` CHAR(36) NULL,
    `ReceiveDraftDesignDate` DATETIME NULL,
    `Merchandiser` TEXT NULL,
    `ProcessVdId` CHAR(36) NULL,
    `ProcessPrice2` DOUBLE NULL,
    `ProcessCategory` TEXT NULL,
    `SendDate` DATETIME NULL,
    `SendDate2` DATETIME NULL,
    `TakeBackdDate` DATETIME NULL,
    `TakeBackdDate2` DATETIME NULL,
    `CompleteDate` DATETIME NULL,
    `SetCompleteDate` DATETIME NULL,
    `MerchandiserPrice` DOUBLE NULL,
    `MerchandiserPrice2` DOUBLE NULL,
    `ProcessRemark` TEXT NULL,
    `ComleteStatus` VARCHAR(255) NULL,
    `SetCompleteBy` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_SampleTailor`;
CREATE TABLE `DS_SampleTailor` (
    `Id` CHAR(36) NOT NULL,
    `SampleOrderId` CHAR(36) NULL,
    `ReceiveEmbroiderDate` DATETIME NULL,
    `TailorDate` DATETIME NULL,
    `TailorUser` TEXT NULL,
    `CompleteNum` INT NULL,
    `TailorUnitPrice` DOUBLE NULL,
    `ToCostDate` DATETIME NULL,
    `ToDesignDate` DATETIME NULL,
    `CompleteDate` DATETIME NULL,
    `TailorRemark` TEXT NULL,
    `ComleteStatus` INT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `JxMonth` DATETIME NULL,
    `JxAmt` DOUBLE NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_TechAttr`;
CREATE TABLE `DS_TechAttr` (
    `Id` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `TechGPerMeter` DOUBLE NULL,
    `TechStyle` TEXT NULL,
    `TechBWHStyle` TEXT NULL,
    `TechCollarStyle` TEXT NULL,
    `TechTechnology` TEXT NULL,
    `TechClothesLength` TEXT NULL,
    `TechQualityStandard` TEXT NULL,
    `TechQualityStandard2` TEXT NULL,
    `TechQualityStandard3` TEXT NULL,
    `TechSxwnCategory` TEXT NULL,
    `TechSxwnCategory2` TEXT NULL,
    `TechSxwnCategory3` TEXT NULL,
    `TechSafetyStyle` TEXT NULL,
    `TechJean` TEXT NULL,
    `TechQualityGrade` TEXT NULL,
    `TechWashCareLabel` TEXT NULL,
    `TechModelStyle` TEXT NULL,
    `TechBasis` TEXT NULL,
    `TechBasis2` TEXT NULL,
    `TechBasis3` TEXT NULL,
    `TechBasisIsCheck` TINYINT(1) NULL,
    `TechBasisCheckMsg` TEXT NULL,
    `TechBasisContent` TEXT NULL,
    `TechTrouserLen` TEXT NULL,
    `TechSkirtLen` TEXT NULL,
    `TechBaseSizeId` CHAR(36) NULL,
    `CreateFrom` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `VdMtrId` CHAR(36) NULL,
    `MtrCatagory` TEXT NULL,
    `MtrCodeId` CHAR(36) NULL,
    `DevBomLineId` CHAR(36) NULL,
    `IsEnabled` TINYINT(1) NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_TryOnData`;
CREATE TABLE `DS_TryOnData` (
    `Id` CHAR(36) NOT NULL,
    `TryOnUser` TEXT NULL,
    `Weight` TEXT NULL,
    `Height` TEXT NULL,
    `BWH` TEXT NULL,
    `ShoulderWidth` TEXT NULL,
    `UsualSize` TEXT NULL,
    `TryOnSize` TEXT NULL,
    `RecommendSize` TEXT NULL,
    `TryOnEffect` TEXT NULL,
    `TryOnExperience` TEXT NULL,
    `Physique` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_TryOnUser`;
CREATE TABLE `DS_TryOnUser` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `TryOnUser` TEXT NULL,
    `Weight` TEXT NULL,
    `Height` TEXT NULL,
    `BWH` TEXT NULL,
    `ShoulderWidth` TEXT NULL,
    `UsualSize` TEXT NULL,
    `TryOnSize` TEXT NULL,
    `TryOnEffect` TEXT NULL,
    `TryOnExperience` TEXT NULL,
    `Physique` TEXT NULL,
    `HeadPicUrl` TEXT NULL,
    `RankNo` INT NULL,
    `PriorityRankNo` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemDesignElem`;
CREATE TABLE `EXT_ItemDesignElem` (
    `Id` CHAR(36) NOT NULL,
    `ElemName` TEXT NULL,
    `ElemCategory` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemPartData`;
CREATE TABLE `EXT_ItemPartData` (
    `Id` CHAR(36) NOT NULL,
    `PartName` TEXT NULL,
    `PartCode` TEXT NULL,
    `PartDesc` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemProcCostHeader`;
CREATE TABLE `EXT_ItemProcCostHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `MtrCoefficient` DOUBLE NULL,
    `PriceCoefficient` DOUBLE NULL,
    `MtrCoefficientName` TEXT NULL,
    `MtrCoefficientValue` DOUBLE NULL,
    `ProcessCostMulit` DOUBLE NULL,
    `TotalPrice` DOUBLE NULL,
    `TotalCost` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemProcCostLine`;
CREATE TABLE `EXT_ItemProcCostLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `CheckProcGradeId` CHAR(36) NULL,
    `IsRelMtrCoefficient` TINYINT(1) NULL,
    `StandardTaskTime` DOUBLE NULL,
    `CheckTaskTime` DOUBLE NULL,
    `ProcPrice` DOUBLE NULL,
    `Equipment` TEXT NULL,
    `ProcDesc` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `HourlySalaryCpt` DOUBLE NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemProcData`;
CREATE TABLE `EXT_ItemProcData` (
    `Id` CHAR(36) NOT NULL,
    `ProcCode` VARCHAR(100) NULL,
    `PartId` CHAR(36) NULL,
    `PartName` VARCHAR(255) NULL,
    `PartCode` VARCHAR(100) NULL,
    `ProcName` TEXT NULL,
    `ProcDesc` TEXT NULL,
    `ProcGradeId` CHAR(36) NULL,
    `TaskTime` DOUBLE NULL,
    `Equipment` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemProcGrade`;
CREATE TABLE `EXT_ItemProcGrade` (
    `Id` CHAR(36) NOT NULL,
    `ProcGrade` TEXT NULL,
    `HourlySalary` DOUBLE NULL,
    `ProcRequire` TEXT NULL,
    `ProcDesc` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `AuditStatus` INT NULL,
    `AuditUser` TEXT NULL,
    `AuditStep` TEXT NULL,
    `AuditStepNext` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemProcTplHeader`;
CREATE TABLE `EXT_ItemProcTplHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `StyleTypeDataId` CHAR(36) NULL,
    `TplName` VARCHAR(255) NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `LineId` CHAR(36) NULL,
    `ProcDataId` CHAR(36) NULL,
    `ProcDesc` TEXT NULL,
    `RankNo` INT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemProduceProc`;
CREATE TABLE `EXT_ItemProduceProc` (
    `Id` CHAR(36) NOT NULL,
    `ProcName` TEXT NULL,
    `Complexity` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemSecTech`;
CREATE TABLE `EXT_ItemSecTech` (
    `Id` CHAR(36) NOT NULL,
    `TechName` TEXT NULL,
    `Complexity` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemStyleType`;
CREATE TABLE `EXT_ItemStyleType` (
    `Id` CHAR(36) NOT NULL,
    `MtrName` TEXT NULL,
    `StyleName1` TEXT NULL,
    `StyleName2` TEXT NULL,
    `StyleName3` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemStyleTypeData`;
CREATE TABLE `EXT_ItemStyleTypeData` (
    `Id` CHAR(36) NOT NULL,
    `StyleType` CHAR(36) NULL,
    `StyleTypeDesc` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemTailorProc`;
CREATE TABLE `EXT_ItemTailorProc` (
    `Id` CHAR(36) NOT NULL,
    `ProcName` TEXT NULL,
    `Complexity` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemTailorTech`;
CREATE TABLE `EXT_ItemTailorTech` (
    `Id` CHAR(36) NOT NULL,
    `TechName` TEXT NULL,
    `Complexity` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemTechData`;
CREATE TABLE `EXT_ItemTechData` (
    `Id` CHAR(36) NOT NULL,
    `ProcName` TEXT NULL,
    `ProcDesc` TEXT NULL,
    `TechDesc` TEXT NULL,
    `ProcGradeId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemTechTpl`;
CREATE TABLE `EXT_ItemTechTpl` (
    `Id` CHAR(36) NOT NULL,
    `StyleTypeDataId` CHAR(36) NULL,
    `StyleTypeDesc` VARCHAR(255) NULL,
    `TechDataId` CHAR(36) NULL,
    `TechDesc` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `HeadId` CHAR(36) NULL,
    `LineId` CHAR(36) NULL,
    `RankNo` INT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `FNC_AccountHeader`;
CREATE TABLE `FNC_AccountHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `PeriodName` TEXT NULL,
    `CheckNo` TEXT NULL,
    `VdCode` TEXT NULL,
    `CheckAmt` TEXT NULL,
    `ClearDiffAmt` DECIMAL(18,2) NULL,
    `IsContainTax` TINYINT(1) NULL,
    `ActualInvoiceTitle` TEXT NULL,
    `ActualInvoiceTitleDef` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `FNC_AccountLine`;
CREATE TABLE `FNC_AccountLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `TransactionType` TEXT NULL,
    `OrderNum` TEXT NULL,
    `BillNo` TEXT NULL,
    `ReqDate` DATETIME NULL,
    `BillDate` DATETIME NULL,
    `ItemSkcId` TEXT NULL,
    `UnitPrice` DOUBLE NULL,
    `TotalAmt` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `FNC_AccountManualLog`;
CREATE TABLE `FNC_AccountManualLog` (
    `Id` CHAR(36) NOT NULL,
    `VdCode` TEXT NULL,
    `CheckNo` TEXT NULL,
    `OrderNum` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `Att1` TEXT NULL,
    `Att2` TEXT NULL,
    `Att3` TEXT NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `FNC_CostAccountHeader`;
CREATE TABLE `FNC_CostAccountHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `BillNo` TEXT NULL,
    `BillType` TEXT NULL,
    `DesignCode` TEXT NULL,
    `SkcCode` TEXT NULL,
    `ColorName` TEXT NULL,
    `BillQty` INT NULL,
    `BillQtyActual` INT NULL,
    `BillQtyActualSkc` INT NULL,
    `BillCostNet` DOUBLE NULL,
    `BillCostOfODM` DOUBLE NULL,
    `FirstCost` DOUBLE NULL,
    `BillCost` DOUBLE NULL,
    `NewCost` DOUBLE NULL,
    `AcctAmt` DOUBLE NULL,
    `IsBom` TINYINT(1) NULL,
    `IsContainTax` TINYINT(1) NULL,
    `Tax` DOUBLE NULL,
    `Profit` DOUBLE NULL,
    `Profit1` DOUBLE NULL,
    `Profit2` DOUBLE NULL,
    `Profit3` DOUBLE NULL,
    `Profit4` DOUBLE NULL,
    `Profit5` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `ProcessCategorys` TEXT NULL,
    `CreateFrom` TEXT NULL,
    `AuditFrom` TEXT NULL,
    `PoProductLineId` CHAR(36) NULL,
    `AuditStatus` INT NULL DEFAULT 0,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `FNC_CostAccountLine`;
CREATE TABLE `FNC_CostAccountLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `CostCategory` TEXT NULL,
    `MtrType` TEXT NULL,
    `MtrType2` TEXT NULL,
    `ProcessCategory` TEXT NULL,
    `IsCustmMtr` TINYINT(1) NULL,
    `IsCountDis` TINYINT(1) NULL,
    `ItemName` TEXT NULL,
    `ColorName` TEXT NULL,
    `MtrStandard` TEXT NULL,
    `MtrUnit` TEXT NULL,
    `MtrWidth` DOUBLE NULL,
    `Ingredient` TEXT NULL,
    `UsePart` TEXT NULL,
    `UnitQty` DOUBLE NULL,
    `Wastage` DOUBLE NULL,
    `Level1` DOUBLE NULL,
    `Level2` DOUBLE NULL,
    `Level3` DOUBLE NULL,
    `Level4` DOUBLE NULL,
    `Level5` DOUBLE NULL,
    `UnitPrice` DOUBLE NULL,
    `NewUnitPrice` DOUBLE NULL,
    `NewUnitQty` DOUBLE NULL,
    `DispersePrice` DOUBLE NULL,
    `DisperseAmt` DOUBLE NULL,
    `VdName` TEXT NULL,
    `VdMtrId` CHAR(36) NULL,
    `OldVdMtrId` CHAR(36) NULL,
    `OldVdName` TEXT NULL,
    `OldItemCode` TEXT NULL,
    `VdMtrCode` TEXT NULL,
    `VdColorCode` TEXT NULL,
    `CostAmt` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `DisperseQty` DOUBLE NULL,
    `NewDisperseQty` DOUBLE NULL,
    `NewDispersePrice` DOUBLE NULL,
    `NewDisperseAmt` DOUBLE NULL,
    `IsUseDispersePriceCpt` TINYINT(1) NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `FNC_Payment`;
CREATE TABLE `FNC_Payment` (
    `Id` CHAR(36) NOT NULL,
    `PaymentNo` TEXT NULL,
    `CheckNo` TEXT NULL,
    `PayAmt` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `FNC_PreCostAccountHeader`;
CREATE TABLE `FNC_PreCostAccountHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `BillNo` TEXT NULL,
    `SkcCode` TEXT NULL,
    `CreateFrom` TEXT NULL,
    `AuditFrom` TEXT NULL,
    `PoProductLineId` CHAR(36) NULL,
    `BillQty` INT NULL,
    `BillQtySkc` INT NULL,
    `BillCostNet` DOUBLE NULL,
    `BillCostOfODM` DOUBLE NULL,
    `FirstCost` DOUBLE NULL,
    `BillCost` DOUBLE NULL,
    `IsContainTax` TINYINT(1) NULL,
    `Tax` DOUBLE NULL,
    `Profit` DOUBLE NULL,
    `Profit1` DOUBLE NULL,
    `Profit2` DOUBLE NULL,
    `Profit3` DOUBLE NULL,
    `Profit4` DOUBLE NULL,
    `Profit5` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `FNC_PreCostAccountLine`;
CREATE TABLE `FNC_PreCostAccountLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `CostCategory` TEXT NULL,
    `MtrType` TEXT NULL,
    `MtrType2` TEXT NULL,
    `ProcessCategory` TEXT NULL,
    `IsCustmMtr` TINYINT(1) NULL,
    `ItemCode` TEXT NULL,
    `ItemName` TEXT NULL,
    `ColorName` TEXT NULL,
    `MtrStandard` TEXT NULL,
    `MtrUnit` TEXT NULL,
    `MtrWidth` DOUBLE NULL,
    `Ingredient` TEXT NULL,
    `UsePart` TEXT NULL,
    `UnitQty` DOUBLE NULL,
    `Wastage` DOUBLE NULL,
    `Level1` DOUBLE NULL,
    `Level2` DOUBLE NULL,
    `Level3` DOUBLE NULL,
    `Level4` DOUBLE NULL,
    `Level5` DOUBLE NULL,
    `UnitPrice` DOUBLE NULL,
    `DispersePrice` DOUBLE NULL,
    `DisperseQty` DOUBLE NULL,
    `IsUseDispersePriceCpt` TINYINT(1) NULL,
    `DisperseAmt` DOUBLE NULL,
    `VdName` TEXT NULL,
    `VdMtrId` CHAR(36) NULL,
    `VdMtrCode` TEXT NULL,
    `VdColorCode` TEXT NULL,
    `CostAmt` DOUBLE NULL,
    `Remark` TEXT NULL,
    `EffectiveMtrWidth` DOUBLE NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `FNC_PrePayHeader`;
CREATE TABLE `FNC_PrePayHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `NumNo` TEXT NULL,
    `VdCode` TEXT NULL,
    `ReturnId` CHAR(36) NULL,
    `RefundAccount` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `FNC_PrePayLine`;
CREATE TABLE `FNC_PrePayLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `PreStyle` TEXT NULL,
    `OrderNum` TEXT NULL,
    `SkcCode` TEXT NULL,
    `PrePayPer` DECIMAL(18,2) NULL,
    `PrePayAmt` DECIMAL(18,2) NULL,
    `Remark` TEXT NULL,
    `IsHandSettle` TINYINT(1) NULL,
    `HandSettleRemark` TEXT NULL,
    `HandSettleModifyBy` TEXT NULL,
    `HandSettleModifyDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `LOG_OmsCall`;
CREATE TABLE `LOG_OmsCall` (
    `Id` CHAR(36) NOT NULL,
    `Method` TEXT NULL,
    `RequestContent` TEXT NULL,
    `ReturnContent` TEXT NULL,
    `IsSuccess` TINYINT(1) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CustomFlag` TEXT NULL,
    `Version` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `LOG_PosCall`;
CREATE TABLE `LOG_PosCall` (
    `Id` CHAR(36) NOT NULL,
    `Method` TEXT NULL,
    `RequestContent` TEXT NULL,
    `ReturnContent` TEXT NULL,
    `IsSuccess` TINYINT(1) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `LOG_PosItemHeader`;
CREATE TABLE `LOG_PosItemHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `ItemSpu` TEXT NULL,
    `PosContent` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `IsDelete` TINYINT(1) NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `LOG_PosItemLine`;
CREATE TABLE `LOG_PosItemLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `ItemSpu` TEXT NULL,
    `ColorCode` TEXT NULL,
    `ColorName` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `IsDelete` TINYINT(1) NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `LOG_ToOmsProductHeader`;
CREATE TABLE `LOG_ToOmsProductHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `Flag` TEXT NULL,
    `Status` INT NULL,
    `ToOmsContent` TEXT NULL,
    `OmsReturnContent` TEXT NULL,
    `SynLog` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `Version` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `LOG_ToOmsProductLine`;
CREATE TABLE `LOG_ToOmsProductLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `ItemSpu` TEXT NULL,
    `ColorCode` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `LOG_ToPosProductHeader`;
CREATE TABLE `LOG_ToPosProductHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `Flag` TEXT NULL,
    `Status` INT NULL,
    `ToContent` TEXT NULL,
    `ReturnContent` TEXT NULL,
    `SynLog` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `LOG_ToPosProductLine`;
CREATE TABLE `LOG_ToPosProductLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `ItemSpu` TEXT NULL,
    `ColorCode` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `LOG_ToPosProductPic`;
CREATE TABLE `LOG_ToPosProductPic` (
    `Id` CHAR(36) NOT NULL,
    `Flag` TEXT NULL,
    `Status` INT NULL,
    `ToContent` TEXT NULL,
    `ReturnContent` TEXT NULL,
    `SynLog` TEXT NULL,
    `ItemSpu` TEXT NULL,
    `ColorCode` TEXT NULL,
    `PicUrl` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `LOG_TransitSynToOms`;
CREATE TABLE `LOG_TransitSynToOms` (
    `Id` CHAR(36) NOT NULL,
    `SynStatus` TEXT NULL,
    `SynLog` TEXT NULL,
    `SynUser` TEXT NULL,
    `SynDate` DATETIME NULL,
    `DsId` CHAR(36) NULL,
    `ItemSpu` TEXT NULL,
    `SynSource` TEXT NULL,
    `SynSourceRelId` TEXT NULL,
    `Remark` TEXT NULL,
    `ToOmsContent` TEXT NULL,
    `OmsReturnContent` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `Version` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_InnerCheck`;
CREATE TABLE `MTR_InnerCheck` (
    `Id` CHAR(36) NOT NULL,
    `VdId` CHAR(36) NULL,
    `VdMtrCode` TEXT NULL,
    `InnerIngredient` TEXT NULL,
    `InnerCheckDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `IsNeedOutCheck` TINYINT(1) NULL,
    `IsEnabled` TINYINT(1) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_Inventory`;
CREATE TABLE `MTR_Inventory` (
    `Id` CHAR(36) NOT NULL,
    `WarehouseLocationId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `LotNumber` TEXT NULL,
    `Quantity` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_InvTransferHeader`;
CREATE TABLE `MTR_InvTransferHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `Category` TEXT NULL,
    `WarehouseIdOut` CHAR(36) NULL,
    `WarehouseIdIn` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_InvTransferLine`;
CREATE TABLE `MTR_InvTransferLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `TransferQty` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_Materiel`;
CREATE TABLE `MTR_Materiel` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `MtrCode` TEXT NULL,
    `MtrOldCode` TEXT NULL,
    `MtrUnit` TEXT NULL,
    `MtrStandard` TEXT NULL,
    `MtrName` TEXT NULL,
    `MtrType1` CHAR(36) NULL,
    `S_MtrType1Name` TEXT NULL,
    `MtrType2` CHAR(36) NULL,
    `S_MtrType2Name` TEXT NULL,
    `MtrType3` CHAR(36) NULL,
    `S_MtrType3Name` TEXT NULL,
    `Developer` TEXT NULL,
    `Buyer` TEXT NULL,
    `GPerMeter` DOUBLE NULL,
    `Year` TEXT NULL,
    `Season` TEXT NULL,
    `IsReserve` TINYINT(1) NULL,
    `Warehouse` TEXT NULL,
    `MtrCodeImagePath` TEXT NULL,
    `Remark` TEXT NULL,
    `MtrWidth` DOUBLE NULL,
    `DefaultWastage` DOUBLE NULL,
    `ShrinkLatitude` DOUBLE NULL,
    `ShrinkLongitude` DOUBLE NULL,
    `MtrCategory` CHAR(36) NULL,
    `ThicknessIndex` CHAR(36) NULL,
    `ElasticIndex` CHAR(36) NULL,
    `SoftIndex` CHAR(36) NULL,
    `TextureTouch` TEXT NULL,
    `MeterPerKg` DOUBLE NULL,
    `Ingredient` TEXT NULL,
    `RiskAssessment` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `MtrQualityLevel` TEXT NULL,
    `MtrPriceLevel` TEXT NULL,
    `MtrDeliveryTime` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_MaterielCode`;
CREATE TABLE `MTR_MaterielCode` (
    `Id` CHAR(36) NOT NULL,
    `MtrId` CHAR(36) NULL,
    `ColorId` CHAR(36) NULL,
    `ItemName` TEXT NULL,
    `Remark` TEXT NULL,
    `DefaultVdMtrId` CHAR(36) NULL,
    `IsEnabled` TINYINT(1) NULL,
    `MtrOldCode` TEXT NULL,
    `IsReserveMtr` TINYINT(1) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `S_DevPrice` DOUBLE NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_MtrChangeHeader`;
CREATE TABLE `MTR_MtrChangeHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `ChangeCategory` TEXT NULL,
    `NewMtrCodeId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `OldVdMtrId` CHAR(36) NULL,
    `NewVdMtrId` CHAR(36) NULL,
    `OldItemPrice` DOUBLE NULL,
    `NewItemPrice` DOUBLE NULL,
    `ChangeType` TEXT NULL,
    `ChangeMode` TEXT NULL,
    `ItemSkcId` CHAR(36) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `OldEffectiveMtrWidth` DOUBLE NULL,
    `NewMtrWidth` DOUBLE NULL,
    `ConfirmEffectiveMtrWidth` DOUBLE NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `OldDispersePrice` DOUBLE NULL,
    `NewDispersePrice` DOUBLE NULL,
    `OldDisperseQty` INT NULL,
    `NewDisperseQty` INT NULL,
    `ChangeMtrType` TEXT NULL,
    `ChangeReason` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_MtrChangeLine`;
CREATE TABLE `MTR_MtrChangeLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeaderId` CHAR(36) NULL,
    `OrderNum` TEXT NULL,
    `ItemSkc` TEXT NULL,
    `Remark` TEXT NULL,
    `OldItemPrice` DOUBLE NULL,
    `NewItemPrice` DOUBLE NULL,
    `OldBillCost` DOUBLE NULL,
    `NewBillCost` DOUBLE NULL,
    `OldDispersePrice` DOUBLE NULL,
    `NewDispersePrice` DOUBLE NULL,
    `OldDisperseQty` DOUBLE NULL,
    `NewDisperseQty` DOUBLE NULL,
    `OldIsUseDispersePriceCpt` TINYINT(1) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_MtrCodeSafeInv`;
CREATE TABLE `MTR_MtrCodeSafeInv` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `SafeInvQty` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_OddMtrInHeader`;
CREATE TABLE `MTR_OddMtrInHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `VdId` CHAR(36) NULL,
    `OrderNum` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_OddMtrInLine`;
CREATE TABLE `MTR_OddMtrInLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MtrOutOrderNum` TEXT NULL,
    `MtrCodeId` CHAR(36) NULL,
    `InQty` DOUBLE NULL,
    `WarehouseId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_PackAccessoryHeader`;
CREATE TABLE `MTR_PackAccessoryHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `Name` TEXT NULL,
    `Code` TEXT NULL,
    `RankNo` INT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `CopyFromHeadeId` CHAR(36) NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_PackAccessoryLine`;
CREATE TABLE `MTR_PackAccessoryLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `UseNum` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_QtyCheckHeader`;
CREATE TABLE `MTR_QtyCheckHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `Category` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_QtyCheckLine`;
CREATE TABLE `MTR_QtyCheckLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `InQty` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_QualityCheck`;
CREATE TABLE `MTR_QualityCheck` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `VdMtrId` CHAR(36) NULL,
    `CheckCategory` TEXT NULL,
    `ApplyDate` DATETIME NULL,
    `ResultDate` DATETIME NULL,
    `CheckEnt` TEXT NULL,
    `DeliverDate` DATETIME NULL,
    `DeliverResultDate` DATETIME NULL,
    `MtrIngredient` TEXT NULL,
    `KgPerMeter` DOUBLE NULL,
    `MultipleJudge` TEXT NULL,
    `CheckResult` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `IsLastAddOrEdit` TINYINT(1) NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_QualityCheckItem`;
CREATE TABLE `MTR_QualityCheckItem` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `RankNo` INT NULL,
    `MtrType` CHAR(36) NULL,
    `CheckItem` TEXT NULL,
    `CheckMethod` TEXT NULL,
    `CheckCategory` TEXT NULL,
    `ElasticAttr` TEXT NULL,
    `CheckStandard` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_QualityCheckItemResult`;
CREATE TABLE `MTR_QualityCheckItemResult` (
    `Id` CHAR(36) NOT NULL,
    `QualityCheckId` CHAR(36) NULL,
    `QualityCheckItemId` CHAR(36) NULL,
    `CheckVaule` TEXT NULL,
    `CheckResult` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_SizeMateriel`;
CREATE TABLE `MTR_SizeMateriel` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `Name` TEXT NULL,
    `MtrItem` TEXT NULL,
    `MtrUnit` TEXT NULL,
    `XS_MtrCodeId` CHAR(36) NULL,
    `S_MtrCodeId` CHAR(36) NULL,
    `M_MtrCodeId` CHAR(36) NULL,
    `L_MtrCodeId` CHAR(36) NULL,
    `XL_MtrCodeId` CHAR(36) NULL,
    `XXL_MtrCodeId` CHAR(36) NULL,
    `XXXL_MtrCodeId` CHAR(36) NULL,
    `XXXXL_MtrCodeId` CHAR(36) NULL,
    `XXXXXL_MtrCodeId` CHAR(36) NULL,
    `FreeSize_MtrCodeId` CHAR(36) NULL,
    `UsePart` TEXT NULL,
    `Wastage` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_TakeMtrHeader`;
CREATE TABLE `MTR_TakeMtrHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `VdId` CHAR(36) NULL,
    `OrderNum` TEXT NULL,
    `OrderCatagory` TEXT NULL,
    `RelOrderNum` TEXT NULL,
    `ItemSpu` TEXT NULL,
    `TakeUser` TEXT NULL,
    `TakeCatagory` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_TakeMtrLine`;
CREATE TABLE `MTR_TakeMtrLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `PoLineId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `Status` TEXT NULL,
    `WarehouseId` CHAR(36) NULL,
    `ReqQty` DOUBLE NULL,
    `TakeQty` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_TakeMtrOutHeader`;
CREATE TABLE `MTR_TakeMtrOutHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `TakeMtrId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_TakeMtrOutLine`;
CREATE TABLE `MTR_TakeMtrOutLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `TakeLineId` CHAR(36) NULL,
    `WarehouseId` CHAR(36) NULL,
    `TakeOutQty` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_Transaction`;
CREATE TABLE `MTR_Transaction` (
    `Id` CHAR(36) NOT NULL,
    `TransactionType` TEXT NULL,
    `MtrCodeId` TEXT NULL,
    `TransactionQty` DOUBLE NULL,
    `SourceHeadId` TEXT NULL,
    `SourceLineId` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_VdMateriel`;
CREATE TABLE `MTR_VdMateriel` (
    `Id` CHAR(36) NOT NULL,
    `VdId` CHAR(36) NULL,
    `VdColorCode` TEXT NULL,
    `MtrStandard` TEXT NULL,
    `MtrWidth` TEXT NULL,
    `VdMtrType1` CHAR(36) NULL,
    `GPerMeter` DOUBLE NULL,
    `OrderCycle` INT NULL,
    `OrderMinQty` INT NULL,
    `DisperseQty` INT NULL,
    `Remark` TEXT NULL,
    `CheckStatus` TEXT NULL,
    `CheckMultipleJudge` TEXT NULL,
    `CheckRemark` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `IsNoReqCheck` TINYINT(1) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `S_MtrCodeId` CHAR(36) NULL,
    `S_DevPrice` DOUBLE NULL,
    `MtrLossLen` DOUBLE NULL,
    `MtrErrorWt` DOUBLE NULL,
    `MtrPaperTubeWt` DOUBLE NULL,
    `MtrSalesPrice` DOUBLE NULL,
    `MtrNetWeight` DOUBLE NULL,
    `LastItemPrice` DOUBLE NULL,
    `LastItemPriceCpt` DOUBLE NULL,
    `LastItemPriceCptDesc` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_VdMaterielCross`;
CREATE TABLE `MTR_VdMaterielCross` (
    `Id` CHAR(36) NOT NULL,
    `MtrCodeId` CHAR(36) NULL,
    `VdMtrId` CHAR(36) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `MTR_Warehouse`;
CREATE TABLE `MTR_Warehouse` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `WarehouseCategory` TEXT NULL,
    `WarehouseName` TEXT NULL,
    `Warehousemark` TEXT NULL,
    `WarehouseCode` TEXT NULL,
    `DayTakeMaxQty` DOUBLE NULL,
    `ParentId` CHAR(36) NULL,
    `VdId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_AccidentOrderHeader`;
CREATE TABLE `PDC_AccidentOrderHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `RelOrderNum` TEXT NULL,
    `DeductQty` DOUBLE NULL,
    `DeductAmt` DOUBLE NULL,
    `DeductReason` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_AccidentOrderLine`;
CREATE TABLE `PDC_AccidentOrderLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `PoProductLineId` CHAR(36) NULL,
    `PoItemSkcId` TEXT NULL,
    `DeductCategory` TEXT NULL,
    `DeductQty` DOUBLE NULL,
    `DeductAmt` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_ApplyPoCloseDate`;
CREATE TABLE `PDC_ApplyPoCloseDate` (
    `Id` CHAR(36) NOT NULL,
    `PoProductHeadId` CHAR(36) NULL,
    `ApplyCloseDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_ApplyStorageDate`;
CREATE TABLE `PDC_ApplyStorageDate` (
    `Id` CHAR(36) NOT NULL,
    `PoProductLineId` CHAR(36) NULL,
    `ApplyStorageDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_CutOrder`;
CREATE TABLE `PDC_CutOrder` (
    `Id` CHAR(36) NOT NULL,
    `PoProductLineId` CHAR(36) NULL,
    `PoItemSkcId` CHAR(36) NULL,
    `Qty_S` DOUBLE NULL,
    `Qty_M` DOUBLE NULL,
    `Qty_L` DOUBLE NULL,
    `Qty_XL` DOUBLE NULL,
    `Qty_XXL` DOUBLE NULL,
    `Qty_XXXL` DOUBLE NULL,
    `Qty_XXXXL` DOUBLE NULL,
    `Qty_XXXXXL` DOUBLE NULL,
    `Qty_FreeSize` DOUBLE NULL,
    `Qty_Total` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `ActualCutDate` DATETIME NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_DelayApplyHeader`;
CREATE TABLE `PDC_DelayApplyHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `Category` TEXT NULL,
    `RelOrderNum` TEXT NULL,
    `DutyDept` TEXT NULL,
    `DutyUser` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_DelayApplyLine`;
CREATE TABLE `PDC_DelayApplyLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `IsEffective` TINYINT(1) NULL,
    `PoProductLineId` CHAR(36) NULL,
    `PoItemSkcId` TEXT NULL,
    `NewReqStorageDate` DATETIME NULL,
    `FncNewReqStorageDate` DATETIME NULL,
    `DelayReason` TEXT NULL,
    `DelayRemark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_Exception`;
CREATE TABLE `PDC_Exception` (
    `Id` CHAR(36) NOT NULL,
    `PoProductLineId` CHAR(36) NULL,
    `ExceptionStatus` TEXT NULL,
    `ExceptionDate` DATETIME NULL,
    `ExceptionType` TEXT NULL,
    `MtrCodeId` CHAR(36) NULL,
    `VdMtrId` CHAR(36) NULL,
    `OrderNumEpCount` INT NULL,
    `OrderNumSkcEpCount` INT NULL,
    `ExceptionDesc` TEXT NULL,
    `ExceptionManage1` TEXT NULL,
    `ExceptionManage2` TEXT NULL,
    `ExceptionManage3` TEXT NULL,
    `ExceptionManage4` TEXT NULL,
    `ExceptionManage5` TEXT NULL,
    `CompleteUser` TEXT NULL,
    `CompleteDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_FOB`;
CREATE TABLE `PDC_FOB` (
    `Id` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_MarkupApplyHeader`;
CREATE TABLE `PDC_MarkupApplyHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `PoItemSkcId` CHAR(36) NULL,
    `PoProductLineId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_MarkupApplyLine`;
CREATE TABLE `PDC_MarkupApplyLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `IsPermanentPrice` TINYINT(1) NULL,
    `OrderCatagory` TEXT NULL,
    `OrderNum` TEXT NULL,
    `OrderName` TEXT NULL,
    `VdShortName` TEXT NULL,
    `VdMtrId` CHAR(36) NULL,
    `OldPrice` DOUBLE NULL,
    `UnitQty` DOUBLE NULL,
    `NewPrice` DOUBLE NULL,
    `PriceLevel1` DOUBLE NULL,
    `PriceLevel2` DOUBLE NULL,
    `PriceLevel3` DOUBLE NULL,
    `PriceLevel4` DOUBLE NULL,
    `PriceLevel5` DOUBLE NULL,
    `MarkupReason` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `UpDownCategory` TEXT NULL,
    `Wastage` DOUBLE NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_MerchandiserInfo`;
CREATE TABLE `PDC_MerchandiserInfo` (
    `Id` CHAR(36) NOT NULL,
    `PoItemSkcId` CHAR(36) NULL,
    `PoProductLineId` CHAR(36) NULL,
    `DataToFtyDate` DATETIME NULL,
    `DataToFtyDate_D` DATETIME NULL,
    `DataToFtyDate_U` TEXT NULL,
    `FtyContractSealDate` DATETIME NULL,
    `FtyContractSealDate_D` DATETIME NULL,
    `FtyContractSealDate_U` TEXT NULL,
    `MtrOrderDate` DATETIME NULL,
    `MtrOrderDate_D` DATETIME NULL,
    `MtrOrderDate_U` TEXT NULL,
    `MtrToCheckDate` DATETIME NULL,
    `MtrToCheckDate_D` DATETIME NULL,
    `MtrToCheckDate_U` TEXT NULL,
    `MtrCheckQualityDate` DATETIME NULL,
    `MtrCheckQualityDate_D` DATETIME NULL,
    `MtrCheckQualityDate_U` TEXT NULL,
    `MtrEstimatedReadyDate` DATETIME NULL,
    `MtrEstimatedReadyDate_D` DATETIME NULL,
    `MtrEstimatedReadyDate_U` TEXT NULL,
    `MtrActualReadyDate` DATETIME NULL,
    `MtrActualReadyDate_D` DATETIME NULL,
    `MtrActualReadyDate_U` TEXT NULL,
    `SendSampleDate` DATETIME NULL,
    `SendSampleDate_D` DATETIME NULL,
    `SendSampleDate_U` TEXT NULL,
    `CutDate` DATETIME NULL,
    `CutDate_D` DATETIME NULL,
    `CutDate_U` TEXT NULL,
    `TailorDate` DATETIME NULL,
    `TailorDate_D` DATETIME NULL,
    `TailorDate_U` TEXT NULL,
    `ToSecProcessDate` DATETIME NULL,
    `ToSecProcessDate_D` DATETIME NULL,
    `ToSecProcessDate_U` TEXT NULL,
    `SecProcessBackDate` DATETIME NULL,
    `SecProcessBackDate_D` DATETIME NULL,
    `SecProcessBackDate_U` TEXT NULL,
    `EstimatedDeliveryDate` DATETIME NULL,
    `EstimatedDeliveryDate_D` DATETIME NULL,
    `EstimatedDeliveryDate_U` TEXT NULL,
    `TailDate` DATETIME NULL,
    `TailDate_D` DATETIME NULL,
    `TailDate_U` TEXT NULL,
    `ExceptionDesc` TEXT NULL,
    `ExceptionDesc_D` DATETIME NULL,
    `ExceptionDesc_U` TEXT NULL,
    `OutVdId` CHAR(36) NULL,
    `OutVdId_D` DATETIME NULL,
    `OutVdId_U` TEXT NULL,
    `MtrRemark` TEXT NULL,
    `MtrRemark_D` DATETIME NULL,
    `MtrRemark_U` TEXT NULL,
    `MerchandiserRemark` TEXT NULL,
    `MerchandiserRemark_D` DATETIME NULL,
    `MerchandiserRemark_U` TEXT NULL,
    `RandomCheckDate` DATETIME NULL,
    `RandomCheckDate_D` DATETIME NULL,
    `RandomCheckDate_U` TEXT NULL,
    `RandomCheckUser` TEXT NULL,
    `RandomCheckUser_D` DATETIME NULL,
    `RandomCheckUser_U` TEXT NULL,
    `RandomCheckResult` TEXT NULL,
    `RandomCheckResult_D` DATETIME NULL,
    `RandomCheckResult_U` TEXT NULL,
    `RandomCheckRemark` TEXT NULL,
    `RandomCheckRemark_D` DATETIME NULL,
    `RandomCheckRemark_U` TEXT NULL,
    `DataAuditDate` DATETIME NULL,
    `DataAuditDate_D` DATETIME NULL,
    `DataAuditDate_U` TEXT NULL,
    `EstimatedTailorDate` DATETIME NULL,
    `EstimatedTailorDate_D` DATETIME NULL,
    `EstimatedTailorDate_U` TEXT NULL,
    `EstimatedCutDate` DATETIME NULL,
    `EstimatedCutDate_D` DATETIME NULL,
    `EstimatedCutDate_U` TEXT NULL,
    `GetProductData` DATETIME NULL,
    `GetProductData_D` DATETIME NULL,
    `GetProductData_U` TEXT NULL,
    `MtrAcceptDate` DATETIME NULL,
    `MtrAcceptDate_D` DATETIME NULL,
    `MtrAcceptDate_U` TEXT NULL,
    `MtrBadReason` TEXT NULL,
    `MtrBadReason_U` TEXT NULL,
    `MtrBadReason_D` DATETIME NULL,
    `MtrCheckResult` TEXT NULL,
    `MtrCheckResult_D` DATETIME NULL,
    `MtrCheckResult_U` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `ProduceSchedule` TEXT NULL,
    `ProduceSchedule_U` TEXT NULL,
    `ProduceSchedule_D` DATETIME NULL,
    `RequireReturnDate` DATETIME NULL,
    `RequireReturnDate_U` TEXT NULL,
    `RequireReturnDate_D` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_MtrNumChange`;
CREATE TABLE `PDC_MtrNumChange` (
    `Id` CHAR(36) NOT NULL,
    `CostAccountHeadId` CHAR(36) NULL,
    `CostAccountLineId` CHAR(36) NULL,
    `IsSyncItemBom` TINYINT(1) NULL,
    `NewUseNum` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_MtrOutCheck`;
CREATE TABLE `PDC_MtrOutCheck` (
    `Id` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `DsId` CHAR(36) NULL,
    `ColorId` CHAR(36) NULL,
    `RelOrderNum` TEXT NULL,
    `MtrCodeId` CHAR(36) NULL,
    `VdMtrId` CHAR(36) NULL,
    `CheckEnt` TEXT NULL,
    `RptNum` TEXT NULL,
    `IngredientShow` TEXT NULL,
    `IngredientSeri` TEXT NULL,
    `IngredientAdd` TEXT NULL,
    `ToCheckStatus` TEXT NULL,
    `ToCheckDate` DATETIME NULL,
    `ToCheckUser` TEXT NULL,
    `ReceiveDate` DATETIME NULL,
    `IngredientResult` TEXT NULL,
    `PhResult` TEXT NULL,
    `HchoResult` TEXT NULL,
    `Remark` TEXT NULL,
    `OperateRemark` TEXT NULL,
    `CreateFrom` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_MtrOutCheckMerge`;
CREATE TABLE `PDC_MtrOutCheckMerge` (
    `Id` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `MtrCodeId` CHAR(36) NULL,
    `VdMtrId` CHAR(36) NULL,
    `MtrOutCheckCount` INT NULL,
    `RptNums` TEXT NULL,
    `MtrOutCheckIds` TEXT NULL,
    `IngredientShow` TEXT NULL,
    `IngredientSeri` TEXT NULL,
    `IngredientAdd` TEXT NULL,
    `Status` TEXT NULL,
    `EffBeginDate` DATETIME NULL,
    `EffEndDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_OrderAllot`;
CREATE TABLE `PDC_OrderAllot` (
    `Id` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `ProcessCatagory` TEXT NULL,
    `VdId` CHAR(36) NULL,
    `Merchandiser` TEXT NULL,
    `QC` TEXT NULL,
    `IsVdConfirm` TINYINT(1) NULL,
    `VdConfirmUser` TEXT NULL,
    `VdConfirmDate` DATETIME NULL,
    `IsVdConfirmFirst` TINYINT(1) NULL,
    `VdConfirmUserFirst` TEXT NULL,
    `VdConfirmDateFirst` DATETIME NULL,
    `IsPrintFlag` TINYINT(1) NULL,
    `PrintFlagUser` TEXT NULL,
    `PrintFlagDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_PreOrderAllot`;
CREATE TABLE `PDC_PreOrderAllot` (
    `Id` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `ProcessCatagory` TEXT NULL,
    `VdId` CHAR(36) NULL,
    `Merchandiser` TEXT NULL,
    `Status` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_PrepareMateriel`;
CREATE TABLE `PDC_PrepareMateriel` (
    `Id` CHAR(36) NOT NULL,
    `PoItemSkcId` CHAR(36) NULL,
    `PoProductLineId` CHAR(36) NULL,
    `OrderNum` TEXT NULL,
    `PrepareStatus` TEXT NULL,
    `IsMtrTimeValid` TINYINT(1) NULL,
    `IsMtrPriceValid` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_PreparePaperMarker`;
CREATE TABLE `PDC_PreparePaperMarker` (
    `Id` CHAR(36) NOT NULL,
    `PoItemSkcId` CHAR(36) NULL,
    `PoProductLineId` CHAR(36) NULL,
    `ItemSkcId` CHAR(36) NULL,
    `PrepareStatus` TEXT NULL,
    `CheckDate` DATETIME NULL,
    `PaperUser` TEXT NULL,
    `Grader` TEXT NULL,
    `GradingCompleteDate` DATETIME NULL,
    `MarkerUser` TEXT NULL,
    `MarkerCompleteDate` DATETIME NULL,
    `ToMarkerDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_PrepareTechData`;
CREATE TABLE `PDC_PrepareTechData` (
    `Id` CHAR(36) NOT NULL,
    `PoItemSkcId` CHAR(36) NULL,
    `PoProductLineId` CHAR(36) NULL,
    `OrderNum` TEXT NULL,
    `ItemSkcId` CHAR(36) NULL,
    `PrepareStatus` TEXT NULL,
    `ReceiveDataDate` DATETIME NULL,
    `SampleWeight` DOUBLE NULL,
    `TechUser` TEXT NULL,
    `PdcSampleDate` DATETIME NULL,
    `PdcSampleNum` TEXT NULL,
    `TakeOutDataDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_ReserveStorageHeader`;
CREATE TABLE `PDC_ReserveStorageHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `RelOrderNum` TEXT NULL,
    `Remark` TEXT NULL,
    `QualityCheckRemark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `RsCheckRptImagePath` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_ReserveStorageLine`;
CREATE TABLE `PDC_ReserveStorageLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `PoProductLineId` CHAR(36) NULL,
    `PoItemSkcId` CHAR(36) NULL,
    `IsUrgent` TINYINT(1) NULL,
    `IsExceed` TINYINT(1) NULL,
    `ReserveQty` INT NULL,
    `ReserveReturnDate` DATETIME NULL,
    `ReserveReturnTime` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_SampleCheck`;
CREATE TABLE `PDC_SampleCheck` (
    `Id` CHAR(36) NOT NULL,
    `PoItemSkcId` CHAR(36) NULL,
    `PoProductLineId` CHAR(36) NULL,
    `SampleStatus` TEXT NULL,
    `SampleDate` DATETIME NULL,
    `SampleNum` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `SampleIamgePath` TEXT NULL,
    `SampleDateZq` DATETIME NULL,
    `SampleIamgePathZq` TEXT NULL,
    `SampleDateWq` DATETIME NULL,
    `SampleIamgePathWq` TEXT NULL,
    `SampleIamgePathWqFirst` TEXT NULL,
    `SampleSldCheckResult` TEXT NULL,
    `SampleIamgePathSldCheck` TEXT NULL,
    `SampleDateWq2` DATETIME NULL,
    `SampleDateWq3` DATETIME NULL,
    `SampleIamgePathWq2` TEXT NULL,
    `SampleIamgePathWq3` TEXT NULL,
    `SampleDateWqResult1` TEXT NULL,
    `SampleDateWqResult2` TEXT NULL,
    `SampleDateWqResult3` TEXT NULL,
    `SampleResult` TEXT NULL,
    `SampleDateWqRemark1` TEXT NULL,
    `SampleDateWqRemark2` TEXT NULL,
    `SampleDateWqRemark3` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_StorageOrderHeader`;
CREATE TABLE `PDC_StorageOrderHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `PdcReserveStorageId` CHAR(36) NULL,
    `PoProductHeadId` CHAR(36) NULL,
    `OrderNum` TEXT NULL,
    `StorageCategory` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `IsFirstCreate` TINYINT(1) NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_StorageOrderLine`;
CREATE TABLE `PDC_StorageOrderLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `PdcReserveStorageLineId` CHAR(36) NULL,
    `PoProductLineId` CHAR(36) NULL,
    `Qty_XS` DOUBLE NULL,
    `Qty_S` DOUBLE NULL,
    `Qty_M` DOUBLE NULL,
    `Qty_L` DOUBLE NULL,
    `Qty_XL` DOUBLE NULL,
    `Qty_XXL` DOUBLE NULL,
    `Qty_XXXL` DOUBLE NULL,
    `Qty_XXXXL` DOUBLE NULL,
    `Qty_XXXXXL` DOUBLE NULL,
    `Qty_FreeSize` DOUBLE NULL,
    `Qty_Total` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_StorageOrderScanInHis`;
CREATE TABLE `PDC_StorageOrderScanInHis` (
    `Id` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `PdcReserveStorageLineId` CHAR(36) NULL,
    `PackageCode` TEXT NULL,
    `Qty_XS` DOUBLE NULL,
    `Qty_S` DOUBLE NULL,
    `Qty_M` DOUBLE NULL,
    `Qty_L` DOUBLE NULL,
    `Qty_XL` DOUBLE NULL,
    `Qty_XXL` DOUBLE NULL,
    `Qty_XXXL` DOUBLE NULL,
    `Qty_XXXXL` DOUBLE NULL,
    `Qty_FreeSize` DOUBLE NULL,
    `Qty_Total` DOUBLE NULL,
    `Details` TEXT NULL,
    `ScanStartDate` DATETIME NULL,
    `ScanEndDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_StorageReturnHeader`;
CREATE TABLE `PDC_StorageReturnHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `PdcReserveStorageId` CHAR(36) NULL,
    `OrderNum` TEXT NULL,
    `TotalReturnAmt` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_StorageReturnLine`;
CREATE TABLE `PDC_StorageReturnLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `PdcReserveStorageLineId` CHAR(36) NULL,
    `Qty_XS` DOUBLE NULL,
    `Qty_S` DOUBLE NULL,
    `Qty_M` DOUBLE NULL,
    `Qty_L` DOUBLE NULL,
    `Qty_XL` DOUBLE NULL,
    `Qty_XXL` DOUBLE NULL,
    `Qty_XXXL` DOUBLE NULL,
    `Qty_XXXXL` DOUBLE NULL,
    `Qty_XXXXXL` DOUBLE NULL,
    `Qty_FreeSize` DOUBLE NULL,
    `Qty_Total` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_StorageSynToOms`;
CREATE TABLE `PDC_StorageSynToOms` (
    `Id` CHAR(36) NOT NULL,
    `SynStatus` TEXT NULL,
    `SynLog` TEXT NULL,
    `SynUser` TEXT NULL,
    `SynDate` DATETIME NULL,
    `PdcStorageOrderId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `ToOmsContent` TEXT NULL,
    `OmsReturnContent` TEXT NULL,
    `ToSystem` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_TakeDelivery`;
CREATE TABLE `PDC_TakeDelivery` (
    `Id` CHAR(36) NOT NULL,
    `PdcReserveStorageHeadId` CHAR(36) NULL,
    `PdcReserveStorageLineId` CHAR(36) NULL,
    `TakeDeliveryUser` TEXT NULL,
    `Qty_XS` DOUBLE NULL,
    `Qty_S` DOUBLE NULL,
    `Qty_M` DOUBLE NULL,
    `Qty_L` DOUBLE NULL,
    `Qty_XL` DOUBLE NULL,
    `Qty_XXL` DOUBLE NULL,
    `Qty_XXXL` DOUBLE NULL,
    `Qty_XXXXL` DOUBLE NULL,
    `Qty_XXXXXL` DOUBLE NULL,
    `Qty_FreeSize` DOUBLE NULL,
    `Qty_Total` DOUBLE NULL,
    `TakeDeliveryDate` DATETIME NULL,
    `CreateFrom` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_TakeDeliveryQualityCheck`;
CREATE TABLE `PDC_TakeDeliveryQualityCheck` (
    `Id` CHAR(36) NOT NULL,
    `PdcTakeDeliveryId` CHAR(36) NULL,
    `CheckCatagory` TEXT NULL,
    `CheckResult` TEXT NULL,
    `CheckMode` TEXT NULL,
    `LotNum` INT NULL,
    `CheckUser` TEXT NULL,
    `CheckDate` DATETIME NULL,
    `CheckQty` INT NULL,
    `DefectiveQty` INT NULL,
    `MtrDefectiveQty` INT NULL,
    `TechDefectiveQty` INT NULL,
    `TailorDefectiveQty` INT NULL,
    `PackDefectiveQty` INT NULL,
    `QuestionDesc` TEXT NULL,
    `ReturnRepairDesc` TEXT NULL,
    `CreateFrom` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PDC_TakeDeliveryQualityCheckRD`;
CREATE TABLE `PDC_TakeDeliveryQualityCheckRD` (
    `Id` CHAR(36) NOT NULL,
    `PdcTakeDeliveryId` CHAR(36) NULL,
    `CheckResult` TEXT NULL,
    `CheckUser` TEXT NULL,
    `CheckDate` DATETIME NULL,
    `CheckQty` INT NULL,
    `DefectiveQty` INT NULL,
    `QuestionDesc` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `AuditStatus` INT NULL,
    `AuditUser` TEXT NULL,
    `AuditStep` TEXT NULL,
    `AuditStepNext` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PLN_Band`;
CREATE TABLE `PLN_Band` (
    `Id` CHAR(36) NOT NULL,
    `PlanSource` TEXT NULL,
    `PlanYear` INT NULL,
    `PlanSeason` TEXT NULL,
    `Band` TEXT NULL,
    `Platform` TEXT NULL,
    `PlanQty` INT NULL,
    `PlanDevQty` INT NULL,
    `PlanColorQty` INT NULL,
    `FirstAuditDate` DATETIME NULL,
    `EndAuditDate` DATETIME NULL,
    `OrderDate` DATETIME NULL,
    `ShotCompleteDate` DATETIME NULL,
    `LinkCompleteDate` DATETIME NULL,
    `NewDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PLN_ItemPoLimit`;
CREATE TABLE `PLN_ItemPoLimit` (
    `Id` CHAR(36) NOT NULL,
    `PlanCategory` TEXT NULL,
    `PlanDate` DATETIME NULL,
    `PlanLimit` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PLN_ItemPoLimitRoll`;
CREATE TABLE `PLN_ItemPoLimitRoll` (
    `Id` CHAR(36) NOT NULL,
    `OrderCategory` TEXT NULL,
    `StyleType` CHAR(36) NULL,
    `PlanYear` INT NULL,
    `WeekIndex` INT NULL,
    `PoQty` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` TEXT NULL,
    `Att2` TEXT NULL,
    `Att3` TEXT NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PLN_ItemPoLimitStyle`;
CREATE TABLE `PLN_ItemPoLimitStyle` (
    `Id` CHAR(36) NOT NULL,
    `PlanYear` INT NULL,
    `OrderCategory` TEXT NULL,
    `StyleType` CHAR(36) NULL,
    `Mth1` INT NULL,
    `Mth2` INT NULL,
    `Mth3` INT NULL,
    `Mth4` INT NULL,
    `Mth5` INT NULL,
    `Mth6` INT NULL,
    `Mth7` INT NULL,
    `Mth8` INT NULL,
    `Mth9` INT NULL,
    `Mth10` INT NULL,
    `Mth11` INT NULL,
    `Mth12` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PLN_ItemPoVd`;
CREATE TABLE `PLN_ItemPoVd` (
    `Id` CHAR(36) NOT NULL,
    `BrandName` VARCHAR(255) NULL,
    `VdId` CHAR(36) NULL,
    `VdShortName` VARCHAR(255) NULL,
    `PlanDate` DATETIME NULL,
    `PlanQty` INT NULL,
    `MthCapacityQty` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PLN_Materiel`;
CREATE TABLE `PLN_Materiel` (
    `Id` CHAR(36) NOT NULL,
    `ApplyStyleType` TEXT NULL,
    `ApplyYear` INT NULL,
    `ApplySeason` TEXT NULL,
    `Price` DOUBLE NULL,
    `StyleQty` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PLN_Style`;
CREATE TABLE `PLN_Style` (
    `Id` CHAR(36) NOT NULL,
    `PlanSource` TEXT NULL,
    `PlanYear` INT NULL,
    `PlanSeason` TEXT NULL,
    `Band` TEXT NULL,
    `BandId` CHAR(36) NULL,
    `Platform` TEXT NULL,
    `Positioning` TEXT NULL,
    `Frequency` TEXT NULL,
    `ApplySex` TEXT NULL,
    `StyleType1` CHAR(36) NULL,
    `CostLowerLimit` DOUBLE NULL,
    `CostStandardPrice` DOUBLE NULL,
    `CostUpperLimit` DOUBLE NULL,
    `PlanNewUpperLimit` DOUBLE NULL,
    `PlanNewLowerLimit` DOUBLE NULL,
    `PlanQty` INT NULL,
    `PlanDevQty` INT NULL,
    `SELevel` TEXT NULL,
    `OutUpperLimit` TEXT NULL,
    `OutputVal` DOUBLE NULL,
    `OutLowerLimit` TEXT NULL,
    `OutputNum` DOUBLE NULL,
    `PlnNewPrice` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_ApplyMaterielHeader`;
CREATE TABLE `PO_ApplyMaterielHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `OrderCatagory` TEXT NULL,
    `DsId` CHAR(36) NULL,
    `DesignYear` INT NULL,
    `DesignSeason` TEXT NULL,
    `Designer` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_ApplyMaterielLine`;
CREATE TABLE `PO_ApplyMaterielLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `PoMaterielId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `OrderNum` TEXT NULL,
    `DesignCode` TEXT NULL,
    `IsUrgent` TINYINT(1) NULL,
    `Status` TEXT NULL,
    `ReqQty` DOUBLE NULL,
    `UnitPrice` DOUBLE NULL,
    `PurchaseQty` DOUBLE NULL,
    `ReqStorageDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_AutoProduct`;
CREATE TABLE `PO_AutoProduct` (
    `Id` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `SizeGroup` TEXT NULL,
    `Status` TEXT NULL,
    `OrderNum` TEXT NULL,
    `SaleCatagory` TEXT NULL,
    `TaoPer` DOUBLE NULL,
    `ReqStorageDate` DATETIME NULL,
    `HandTotal` DOUBLE NULL,
    `Qty_XS` DOUBLE NULL,
    `Qty_S` DOUBLE NULL,
    `Qty_M` DOUBLE NULL,
    `Qty_L` DOUBLE NULL,
    `Qty_XL` DOUBLE NULL,
    `Qty_XXL` DOUBLE NULL,
    `Qty_XXXL` DOUBLE NULL,
    `Qty_XXXXL` DOUBLE NULL,
    `Qty_XXXXXL` DOUBLE NULL,
    `Qty_FreeSize` DOUBLE NULL,
    `Qty_Total` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_AutoProduct1`;
CREATE TABLE `PO_AutoProduct1` (
    `Id` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `ChannelCategory` TEXT NULL,
    `ItemName` TEXT NULL,
    `Positioning` TEXT NULL,
    `SELevel` TEXT NULL,
    `SizeGroup` TEXT NULL,
    `StandardPriceCpt` DOUBLE NULL,
    `StandardPrice` DOUBLE NULL,
    `StandardPrice2` DOUBLE NULL,
    `OnePrice` DOUBLE NULL,
    `TagPrice` DOUBLE NULL,
    `TagPriceCpt` DOUBLE NULL,
    `TagPriceMax` DOUBLE NULL,
    `NewDate` DATETIME NULL,
    `ProcessCost` DOUBLE NULL,
    `PriceLevel1` DOUBLE NULL,
    `PriceLevel2` DOUBLE NULL,
    `PriceLevel3` DOUBLE NULL,
    `PriceLevel4` DOUBLE NULL,
    `PriceLevel5` DOUBLE NULL,
    `DisperseQty` INT NULL,
    `ChangeStatus` TEXT NULL,
    `DefTotal` DOUBLE NULL,
    `HandTotal` DOUBLE NULL,
    `Qty_XS` DOUBLE NULL,
    `Qty_S` DOUBLE NULL,
    `Qty_M` DOUBLE NULL,
    `Qty_L` DOUBLE NULL,
    `Qty_XL` DOUBLE NULL,
    `Qty_XXL` DOUBLE NULL,
    `Qty_XXXL` DOUBLE NULL,
    `Qty_XXXXL` DOUBLE NULL,
    `Qty_XXXXXL` DOUBLE NULL,
    `Qty_FreeSize` DOUBLE NULL,
    `TaoPer` DOUBLE NULL,
    `Qty_Total` DOUBLE NULL,
    `SpuTotal` DOUBLE NULL,
    `SpuCountAvg` DOUBLE NULL,
    `OrderNum` TEXT NULL,
    `SaleCatagory` TEXT NULL,
    `WarehouseId` CHAR(36) NULL,
    `ReqStorageDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateFrom` TEXT NULL,
    `NoPriceMtr` TEXT NULL,
    `DataVerifyTips` TEXT NULL,
    `ChangeBy` TEXT NULL,
    `ChangeDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_AutoProductDefPoQty`;
CREATE TABLE `PO_AutoProductDefPoQty` (
    `Id` CHAR(36) NOT NULL,
    `ItemClass` TEXT NULL,
    `ItemClassDesc` TEXT NULL,
    `Season` TEXT NULL,
    `NewDateBegin` DATETIME NULL,
    `NewDateEnd` DATETIME NULL,
    `NewDateBeginNum` INT NULL,
    `NewDateEndNum` INT NULL,
    `NewPriceBegin` DOUBLE NULL,
    `NewPriceEnd` DOUBLE NULL,
    `CostPriceBegin` DOUBLE NULL,
    `CostPriceEnd` DOUBLE NULL,
    `PoQty` INT NULL,
    `IsDef` TINYINT(1) NULL,
    `FromSourceText` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `品类` TEXT NULL,
    `品类说明` TEXT NULL,
    `春1` TEXT NULL,
    `春2` TEXT NULL,
    `春3` TEXT NULL,
    `春4` TEXT NULL,
    `春款价格指导` TEXT NULL,
    `夏1` TEXT NULL,
    `夏2` TEXT NULL,
    `夏3` TEXT NULL,
    `夏4` TEXT NULL,
    `夏款价格指导` TEXT NULL,
    `秋1` TEXT NULL,
    `秋2` TEXT NULL,
    `秋3` TEXT NULL,
    `秋4` TEXT NULL,
    `秋款价格指导` TEXT NULL,
    `冬1` TEXT NULL,
    `冬2` TEXT NULL,
    `冬3` TEXT NULL,
    `冬4` TEXT NULL,
    `冬款价格指导` TEXT NULL,
    `成本价限制` TEXT NULL,
    `季节` TEXT NULL,
    `上新日期` TEXT NULL,
    `默认下单量` TEXT NULL,
    `季节排除` TEXT NULL,
    `季节款价格指导` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_AutoStyleTypeSizePer`;
CREATE TABLE `PO_AutoStyleTypeSizePer` (
    `Id` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `ChannelCategory` TEXT NULL,
    `PoColorCategory` TEXT NULL,
    `Per_XS` DOUBLE NULL,
    `Per_S` DOUBLE NULL,
    `Per_M` DOUBLE NULL,
    `Per_L` DOUBLE NULL,
    `Per_XL` DOUBLE NULL,
    `Per_XXL` DOUBLE NULL,
    `Per_XXXL` DOUBLE NULL,
    `Per_XXXXL` DOUBLE NULL,
    `Per_XXXXXL` DOUBLE NULL,
    `Per_FreeSize` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_ItemMaterielHeader`;
CREATE TABLE `PO_ItemMaterielHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `Status` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_ItemMaterielLine`;
CREATE TABLE `PO_ItemMaterielLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `ItemSkcId` CHAR(36) NULL,
    `Quantity` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_ItemSkc`;
CREATE TABLE `PO_ItemSkc` (
    `Id` CHAR(36) NOT NULL,
    `OrderStatus` INT NULL,
    `ItemSkcId` CHAR(36) NULL,
    `OrderCategory` TEXT NULL,
    `SaleCatagory` TEXT NULL,
    `NewDate` DATETIME NULL,
    `ReqStorageDate` DATETIME NULL,
    `Warehouse` TEXT NULL,
    `Qty_XS` DOUBLE NULL,
    `Qty_S` DOUBLE NULL,
    `Qty_M` DOUBLE NULL,
    `Qty_L` DOUBLE NULL,
    `Qty_XL` DOUBLE NULL,
    `Qty_XXL` DOUBLE NULL,
    `Qty_XXXL` DOUBLE NULL,
    `Qty_XXXXL` DOUBLE NULL,
    `Qty_FreeSize` DOUBLE NULL,
    `Qty_Total` DOUBLE NULL,
    `TaoPer` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_MaterielHeader`;
CREATE TABLE `PO_MaterielHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `VdId` CHAR(36) NULL,
    `DsId` CHAR(36) NULL,
    `OrderStatus` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_MaterielLine`;
CREATE TABLE `PO_MaterielLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `IsUrgent` TINYINT(1) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `VdMtrId` TEXT NULL,
    `OrderNum` TEXT NULL,
    `ReqQty` DOUBLE NULL,
    `UnitPrice` DOUBLE NULL,
    `PurchaseQty` DOUBLE NULL,
    `ReqStorageDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `RealUnitPrice` DOUBLE NULL,
    `RealPurchaseQty` DOUBLE NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `IsFirstPo` TINYINT(1) NULL,
    `IsFirstPoOfVd` TINYINT(1) NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_MtrReceiveHeader`;
CREATE TABLE `PO_MtrReceiveHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `PoMtrId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_MtrReceiveLine`;
CREATE TABLE `PO_MtrReceiveLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `PurchaseQty` DOUBLE NULL,
    `TakeQty` DOUBLE NULL,
    `UnitPrice` DOUBLE NULL,
    `GiveQty` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_ProductHeader`;
CREATE TABLE `PO_ProductHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderStatus` INT NULL,
    `ItemSpu` TEXT NULL,
    `OrderCategory` TEXT NULL,
    `SaleCatagory` TEXT NULL,
    `PutawayDate` DATETIME NULL,
    `CompleteDate` DATETIME NULL,
    `CompleteUser` TEXT NULL,
    `CompleteCategory` TEXT NULL,
    `StorageOntimeDate` DATETIME NULL,
    `StorageOntimePer` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `CloseOrderDate` DATETIME NULL,
    `CloseRemark` TEXT NULL,
    `AcctStatus` TINYINT(1) NULL,
    `PoQtyTotal` DOUBLE NULL,
    `CutQtyTotal` DOUBLE NULL,
    `ReqStorageDateMax` DATETIME NULL,
    `ReqStorageDateMin` DATETIME NULL,
    `NewReqStorageDateMax` DATETIME NULL,
    `NewReqStorageDateMin` DATETIME NULL,
    `HqRtReqStorageDateMax` DATETIME NULL,
    `HqRtReqStorageDateMin` DATETIME NULL,
    `ItemSkcIdMax` CHAR(36) NULL,
    `SkcCountTotal` INT NULL,
    `ItemColors` TEXT NULL,
    `ItemColorNames` TEXT NULL,
    `ItemColorCodes` TEXT NULL,
    `CheckPoQtyLimitTips` TEXT NULL,
    `PoVdId` CHAR(36) NULL,
    `ProcessCategory` TEXT NULL,
    `IsAutoStorage` TINYINT(1) NULL,
    `Merchandiser` TEXT NULL,
    `DsId` CHAR(36) NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `OrderNum` VARCHAR(200) NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_ProductLine`;
CREATE TABLE `PO_ProductLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `PoStatus` TEXT NULL,
    `HqRtScheduleStatus` TEXT NULL,
    `HqRtExceptionBeginDate` DATETIME NULL,
    `HqRtExceptionCompleteDate` DATETIME NULL,
    `HqRtExceptionTimeSpent` DOUBLE NULL,
    `HqRtExceptionReason` TEXT NULL,
    `HqRtSampleScheduleStatus` TEXT NULL,
    `HqRtSampleExceptionBeginDate` DATETIME NULL,
    `HqRtSampleExceptionCompleteDate` DATETIME NULL,
    `HqRtSampleExceptionTimeSpent` DOUBLE NULL,
    `HqRtSampleExceptionReason` TEXT NULL,
    `ItemSkcId` CHAR(36) NULL,
    `Qty_XS` DOUBLE NULL,
    `Qty_S` DOUBLE NULL,
    `Qty_M` DOUBLE NULL,
    `Qty_L` DOUBLE NULL,
    `Qty_XL` DOUBLE NULL,
    `Qty_XXL` DOUBLE NULL,
    `Qty_XXXL` DOUBLE NULL,
    `Qty_XXXXL` DOUBLE NULL,
    `Qty_XXXXXL` DOUBLE NULL,
    `Qty_FreeSize` DOUBLE NULL,
    `Qty_Total` DOUBLE NULL,
    `TaoPer` DOUBLE NULL,
    `NewReqStorageDate` DATETIME NULL,
    `StorageOntimeDate` DATETIME NULL,
    `StorageOntimePer` DOUBLE NULL,
    `CancelDate` DATETIME NULL,
    `CancelUser` TEXT NULL,
    `CancelCategory` TEXT NULL,
    `CancelRemark` TEXT NULL,
    `Remark` TEXT NULL,
    `HqRtOutCheckResultDesc` TEXT NULL,
    `HqRtOutCheckResultLastDate` DATETIME NULL,
    `ContractRemark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    `HqRtReqStorageDate` DATETIME NULL,
    `HqRtReqStorageDateHis` TEXT NULL,
    `HqRtRemark` TEXT NULL,
    `HqRtModifyDate` DATETIME NULL,
    `HqRtModifyBy` TEXT NULL,
    `ApplyStorageDateRemark` TEXT NULL,
    `CstDataVerifyTips` TEXT NULL,
    `CstDataVerifyDate` DATETIME NULL,
    `CstDataVerifyBy` TEXT NULL,
    `S_InvQty_Kxb` INT NULL,
    `S_TraQty_Kxb` INT NULL,
    `S_SaleQty15D_Kxb` INT NULL,
    `S_InvSaleRatio15D_Limit` DOUBLE NULL,
    `S_InvTraSaleRatio15D_Limit` DOUBLE NULL,
    `S_InvTraPoSaleRatio15D_Limit` DOUBLE NULL,
    `S_SetDate_Kxb` DATETIME NULL,
    `S_ItemClassRankNoSaleQtyDay7_Kxb` INT NULL,
    `S_RankNoSaleQtyDay7_Kxb` INT NULL,
    `PoUnitPrice` DOUBLE NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_ProductMtrReg`;
CREATE TABLE `PO_ProductMtrReg` (
    `Id` CHAR(36) NOT NULL,
    `PoProductLineId` CHAR(36) NULL,
    `MtrType` TEXT NULL,
    `MtrTypeNodigit` TEXT NULL,
    `VdMtrId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `PoCptCatetory` TEXT NULL,
    `PoTaxRate` DOUBLE NULL,
    `PoQty` DECIMAL(18,2) NULL,
    `PoUnitPrice` DECIMAL(18,2) NULL,
    `PoAmt` DECIMAL(18,2) NULL,
    `PoStatus` TEXT NULL,
    `OrderDate` DATETIME NULL,
    `ReturnDate` DATETIME NULL,
    `CreateFrom` TEXT NULL,
    `CreateSource` TEXT NULL,
    `IsCostMtr` TINYINT(1) NULL,
    `IsOnlyBomMtr` TINYINT(1) NULL,
    `LastUpdDate` DATETIME NULL,
    `CostIsUseDispersePriceCpt` TINYINT(1) NULL,
    `CostUnitPrice` DOUBLE NULL,
    `CostNewUnitPrice` DOUBLE NULL,
    `CostDispersePrice` DOUBLE NULL,
    `CostNewDispersePrice` DOUBLE NULL,
    `CostUnitQty` DOUBLE NULL,
    `CostNewUnitQty` DOUBLE NULL,
    `CostWastage` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_StorageQualityCheckHeader`;
CREATE TABLE `PO_StorageQualityCheckHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `PoMtrReceiveId` CHAR(36) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_StorageQualityCheckLine`;
CREATE TABLE `PO_StorageQualityCheckLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `CheckCatagory` TEXT NULL,
    `CheckDate` DATETIME NULL,
    `CheckQty` DOUBLE NULL,
    `DefectiveQty` DOUBLE NULL,
    `CheckStatus` TEXT NULL,
    `Question` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_StorageQualityHeader`;
CREATE TABLE `PO_StorageQualityHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `PoMtrReceiveId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `PO_StorageQualityLine`;
CREATE TABLE `PO_StorageQualityLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `StorageQty` DOUBLE NULL,
    `UnitPrice` DOUBLE NULL,
    `WarehouseId` CHAR(36) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_AuditHis`;
CREATE TABLE `SYS_AuditHis` (
    `Id` CHAR(36) NOT NULL,
    `BsnId` CHAR(36) NULL,
    `PageId` INT NULL,
    `AuditFlag` TEXT NULL,
    `AuditFlagSub` TEXT NULL,
    `CurActionId` INT NULL,
    `CurPermissionId` INT NULL,
    `CurPermissionActionCode` TEXT NULL,
    `ToActionId` INT NULL,
    `ToPermissionId` INT NULL,
    `ToPermissionActionCode` TEXT NULL,
    `Opinion` TEXT NULL,
    `IsLastStep` TINYINT(1) NULL,
    `IsFirstStep` TINYINT(1) NULL,
    `IsAutoStep` TINYINT(1) NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `Remark` TEXT NULL,
    `Att1` TEXT NULL,
    `Att2` TEXT NULL,
    `Att3` TEXT NULL,
    `PermissionId` INT NULL,
    `ActionId` INT NULL,
    `PageName` TEXT NULL,
    `PageUrl` TEXT NULL,
    `ActionName` TEXT NULL,
    `ActionAlias` TEXT NULL,
    `ActionCode` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `Sys_Config`;
CREATE TABLE `Sys_Config` (
    `Id` INT NOT NULL,
    `IsEnable` TINYINT(1) NULL,
    `ParaType` INT NULL,
    `ParaDesc` TEXT NULL,
    `ParaCode` TEXT NULL,
    `ParaValue` TEXT NULL,
    `ParaValue2` TEXT NULL,
    `ParaValue3` TEXT NULL,
    `ParaValue4` TEXT NULL,
    `ParaValue5` TEXT NULL,
    `ParaValue6` TEXT NULL,
    `ParaValue7` TEXT NULL,
    `RankNo` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_ErrLog`;
CREATE TABLE `SYS_ErrLog` (
    `Id` INT NOT NULL,
    `UserId` INT NULL,
    `UserName` TEXT NULL,
    `Url` TEXT NULL,
    `UrlRef` TEXT NULL,
    `Flag` TEXT NULL,
    `Message` TEXT NULL,
    `Details` TEXT NULL,
    `OtherMsg` TEXT NULL,
    `CreatedOn` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_ExcelImportLog`;
CREATE TABLE `SYS_ExcelImportLog` (
    `Id` INT NOT NULL,
    `UserId` INT NULL,
    `UserName` TEXT NULL,
    `ImportType` TEXT NULL,
    `ImportName` TEXT NULL,
    `ImportQty` INT NULL,
    `ModifyCount` INT NULL,
    `IgnoreCount` INT NULL,
    `Result` TEXT NULL,
    `IsSuccess` TINYINT(1) NULL,
    `FileName` TEXT NULL,
    `FilePath` TEXT NULL,
    `CreatedOn` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_FlowConfig`;
CREATE TABLE `SYS_FlowConfig` (
    `Id` INT NOT NULL AUTO_INCREMENT,
    `Name` TEXT NULL,
    `Flag` TEXT NULL,
    `Desc` TEXT NULL,
    `Level` INT NULL,
    `Level1User` TEXT NULL,
    `Level1Name` TEXT NULL,
    `Level2User` TEXT NULL,
    `Level2Name` TEXT NULL,
    `Level3User` TEXT NULL,
    `Level3Name` TEXT NULL,
    `Level4User` TEXT NULL,
    `Level4Name` TEXT NULL,
    `CreatedOn` DATETIME NULL,
    `CreatedBy` TEXT NULL,
    `UpdatedOn` DATETIME NULL,
    `UpdatedBy` TEXT NULL,
    `FlowFlag` TEXT NULL,
    `CurLevel` INT NULL,
    `TotalLevel` INT NULL,
    `AuditStatus` INT NULL,
    `FlowInstanceId` INT NULL,
    `ToLevel` INT NULL,
    `Opinion` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_HelpDoc`;
CREATE TABLE `SYS_HelpDoc` (
    `Id` CHAR(36) NOT NULL,
    `PageCode` TEXT NULL,
    `DocCategory` TEXT NULL,
    `DocTitle` TEXT NULL,
    `DocContent` TEXT NULL,
    `DocContentEdit` TEXT NULL,
    `IsPublish` TINYINT(1) NULL,
    `PageView` INT NULL,
    `PublishDate` DATETIME NULL,
    `PublishBy` TEXT NULL,
    `PublishDateLast` DATETIME NULL,
    `PublishByLast` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `DocRemark` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_HelpDocViewLog`;
CREATE TABLE `SYS_HelpDocViewLog` (
    `Id` INT NOT NULL,
    `DocId` CHAR(36) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_Holiday`;
CREATE TABLE `SYS_Holiday` (
    `Id` INT NOT NULL,
    `HolidayDate` DATETIME NULL,
    `HolidayName` TEXT NULL,
    `ChangeType` INT NULL,
    `Eid` INT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_LoginLog`;
CREATE TABLE `SYS_LoginLog` (
    `Id` INT NOT NULL,
    `UserId` INT NULL,
    `UserName` TEXT NULL,
    `LoginDate` DATETIME NULL,
    `LoginIP` TEXT NULL,
    `Browser` TEXT NULL,
    `BrowserVer` TEXT NULL,
    `HostName` TEXT NULL,
    `OSName` TEXT NULL,
    `UserAgent` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_Member`;
CREATE TABLE `SYS_Member` (
    `Id` INT NOT NULL,
    `UserName` TEXT NULL,
    `Password` TEXT NULL,
    `FullName` TEXT NULL,
    `FullNameShort` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `IsSuper` TINYINT(1) NULL,
    `CreatedBy` INT NULL,
    `CreatedOn` DATETIME NULL,
    `UpdatedBy` INT NULL,
    `UpdatedOn` DATETIME NULL,
    `IsModifyPwd` TINYINT(1) NULL,
    `OrgId` INT NULL,
    `OrgName` TEXT NULL,
    `Remark` TEXT NULL,
    `DefaultLoginOrgId` INT NULL,
    `VdId` CHAR(36) NULL,
    `LastLoginDate` DATETIME NULL,
    `LastLoginFlag` TEXT NULL,
    `LastPsnFlag` TEXT NULL,
    `DesignerIdtfCode` TEXT NULL,
    `DesignerIdtfCode2` TEXT NULL,
    `UserId` INT NULL,
    `RoleId` TEXT NULL,
    `RoleName` TEXT NULL,
    `PermissionId` INT NULL,
    `ActionId` INT NULL,
    `ActionAlias` TEXT NULL,
    `ActionCode` TEXT NULL,
    `Url` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_MemberAction`;
CREATE TABLE `SYS_MemberAction` (
    `Id` INT NOT NULL,
    `UserId` INT NULL,
    `PermissionId` INT NULL,
    `CreatedBy` INT NULL,
    `CreatedOn` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_MemberOrganization`;
CREATE TABLE `SYS_MemberOrganization` (
    `Id` INT NOT NULL,
    `UserId` INT NULL,
    `OrganizationId` INT NULL,
    `WarehouseId` INT NULL,
    `CreateBy` INT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_MemberRole`;
CREATE TABLE `SYS_MemberRole` (
    `Id` INT NOT NULL,
    `UserId` INT NULL,
    `RoleId` INT NULL,
    `CreatedBy` INT NULL,
    `CreatedOn` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_MenuVisitLog`;
CREATE TABLE `SYS_MenuVisitLog` (
    `Id` INT NOT NULL,
    `MenuId` INT NULL,
    `MenuName` TEXT NULL,
    `UserId` INT NULL,
    `UserName` TEXT NULL,
    `CreatedOn` DATETIME NULL,
    `IP` TEXT NULL,
    `HostName` TEXT NULL,
    `MenuName_RT` TEXT NULL,
    `MenuName_Parent` TEXT NULL,
    `MenuName_Parent_Top` TEXT NULL,
    `Count` INT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_Notice`;
CREATE TABLE `SYS_Notice` (
    `Id` INT NOT NULL,
    `NoticeTitle` TEXT NULL,
    `NoticeContent` TEXT NULL,
    `NoticeContentEdit` TEXT NULL,
    `IsPublish` TINYINT(1) NULL,
    `Pageview` INT NULL,
    `PublishDate` DATETIME NULL,
    `PublishBy` TEXT NULL,
    `PublishDateLast` DATETIME NULL,
    `PublishByLast` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_NoticeViewLog`;
CREATE TABLE `SYS_NoticeViewLog` (
    `Id` INT NOT NULL,
    `NoticeId` INT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_OperateLog`;
CREATE TABLE `SYS_OperateLog` (
    `Id` INT NOT NULL,
    `UserId` INT NULL,
    `UserName` TEXT NULL,
    `Type` TEXT NULL,
    `Content` TEXT NULL,
    `CreatedOn` DATETIME NULL,
    `Details` TEXT NULL,
    `GroupCategory` TEXT NULL,
    `SourceId` TEXT NULL,
    `SourceTable` TEXT NULL,
    `OperCategory` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_Org`;
CREATE TABLE `SYS_Org` (
    `OrgId` INT NOT NULL,
    `OrgCategory` INT NULL,
    `OrgName` TEXT NULL,
    `ParentId` INT NULL,
    `Level` INT NULL,
    `Rank` INT NULL,
    `Remark` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `CreateBy` INT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` INT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`OrgId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_Organization`;
CREATE TABLE `SYS_Organization` (
    `OrganizationId` INT NOT NULL,
    `OrganizationName` TEXT NULL,
    `OrganizationEnName` TEXT NULL,
    `OrganizationVipSN` TEXT NULL,
    `OrganizationTagName` TEXT NULL,
    `OrganizationCode` TEXT NULL,
    `OrganizationDesignIdtfCode` TEXT NULL,
    `OrgId` INT NULL,
    `Rank` INT NULL,
    `Remark` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `CreateBy` INT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` INT NULL,
    `ModifyDate` DATETIME NULL,
    `OrgName` TEXT NULL,
    PRIMARY KEY (`OrganizationId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_PageAction`;
CREATE TABLE `SYS_PageAction` (
    `Id` INT NOT NULL,
    `Name` TEXT NULL,
    `ActionCode` TEXT NULL,
    `IsShow` TINYINT(1) NULL,
    `ActionType` INT NULL,
    `PageId` INT NULL,
    `Rank` INT NULL,
    `Remark` TEXT NULL,
    `CreatedBy` INT NULL,
    `CreatedOn` DATETIME NULL,
    `UpdatedBy` INT NULL,
    `UpdatedOn` DATETIME NULL,
    `PageName` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_PageMenu`;
CREATE TABLE `SYS_PageMenu` (
    `Id` INT NOT NULL,
    `Name` TEXT NULL,
    `Code` TEXT NULL,
    `Url` TEXT NULL,
    `ParentId` INT NULL,
    `Icon` TEXT NULL,
    `Level` INT NULL,
    `Rank` INT NULL,
    `Remark` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `CreatedBy` INT NULL,
    `CreatedOn` DATETIME NULL,
    `UpdatedBy` INT NULL,
    `UpdatedOn` DATETIME NULL,
    `QueryKeyword` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_PageMenu_Action`;
CREATE TABLE `SYS_PageMenu_Action` (
    `Id` INT NOT NULL,
    `PageId` INT NULL,
    `ActionId` INT NULL,
    `ActionAlias` TEXT NULL,
    `CreatedBy` INT NULL,
    `CreatedOn` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `Sys_Parameter`;
CREATE TABLE `Sys_Parameter` (
    `ID` INT NOT NULL,
    `ParaType` VARCHAR(255) NULL,
    `ParaCode` TEXT NULL,
    `ParaValue` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`ID`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_PerformanceMonitor`;
CREATE TABLE `SYS_PerformanceMonitor` (
    `Id` INT NOT NULL,
    `UserId` INT NULL,
    `UserName` TEXT NULL,
    `Url` TEXT NULL,
    `Url2` TEXT NULL,
    `UrlRef` TEXT NULL,
    `MenuId` INT NULL,
    `MenuName` TEXT NULL,
    `IP` TEXT NULL,
    `HostName` TEXT NULL,
    `Browser` TEXT NULL,
    `BrowserVer` TEXT NULL,
    `OSName` TEXT NULL,
    `UserAgent` TEXT NULL,
    `BeginDate` DATETIME NULL,
    `EndDate` DATETIME NULL,
    `CreatedOn` DATETIME NULL,
    `SpendMillisecond` VARCHAR(255) NULL,
    `Params` TEXT NULL,
    `RequestType` TEXT NULL,
    `IsAjax` TINYINT(1) NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_Permission`;
CREATE TABLE `SYS_Permission` (
    `Id` INT NOT NULL,
    `Name` TEXT NULL,
    `Code` TEXT NULL,
    `Remark` TEXT NULL,
    `Rank` INT NULL,
    `CreatedBy` INT NULL,
    `CreatedOn` DATETIME NULL,
    `UpdatedBy` INT NULL,
    `UpdatedOn` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `Sys_ProcessLog`;
CREATE TABLE `Sys_ProcessLog` (
    `Id` INT NOT NULL,
    `Log_Content` TEXT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_Role`;
CREATE TABLE `SYS_Role` (
    `Id` INT NOT NULL,
    `Name` TEXT NULL,
    `Remark` TEXT NULL,
    `Rank` INT NULL,
    `CreatedBy` INT NULL,
    `CreatedOn` DATETIME NULL,
    `UpdatedBy` INT NULL,
    `UpdatedOn` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_RoleAction`;
CREATE TABLE `SYS_RoleAction` (
    `Id` INT NOT NULL,
    `RoleId` INT NULL,
    `PermissionId` INT NULL,
    `CreatedBy` INT NULL,
    `CreatedOn` DATETIME NULL,
    `PageId` INT NULL,
    `ActionId` INT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_RolePermission`;
CREATE TABLE `SYS_RolePermission` (
    `Id` INT NOT NULL,
    `RoleId` INT NULL,
    `PermissionId` INT NULL,
    `CreatedBy` INT NULL,
    `CreatedOn` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SYS_Warehouse`;
CREATE TABLE `SYS_Warehouse` (
    `WarehouseId` INT NOT NULL,
    `WarehouseName` TEXT NULL,
    `WarehouseCode` TEXT NULL,
    `OrganizationId` INT NULL,
    `Rank` INT NULL,
    `Remark` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `CreateBy` INT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` INT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`WarehouseId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `TIP_ComContent`;
CREATE TABLE `TIP_ComContent` (
    `Id` CHAR(36) NOT NULL,
    `TipCategroy` TEXT NULL,
    `TipContent` TEXT NULL,
    `TipDate` DATETIME NULL,
    `VdShortName` TEXT NULL,
    `LinkUrl` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `USER_MenuFavorite`;
CREATE TABLE `USER_MenuFavorite` (
    `Id` INT NOT NULL,
    `MenuId` INT NULL,
    `Name` TEXT NULL,
    `Rank` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `VD_InvoiceInfo`;
CREATE TABLE `VD_InvoiceInfo` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `VdId` CHAR(36) NULL,
    `InvoiceTitle` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `VD_MtrVdReview`;
CREATE TABLE `VD_MtrVdReview` (
    `Id` CHAR(36) NOT NULL,
    `VdId` CHAR(36) NULL,
    `CurRevCycle` TEXT NULL,
    `CurRevStatus` TEXT NULL,
    `CurValidityStart` DATETIME NULL,
    `CurValidityEnd` DATETIME NULL,
    `ReviewHis` TEXT NULL,
    `NewRevCycle` TEXT NULL,
    `NewValidityStart` DATETIME NULL,
    `NewValidityEnd` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `CycleStatusUpdDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `VD_QcCode`;
CREATE TABLE `VD_QcCode` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `VdId` CHAR(36) NULL,
    `QcNo` TEXT NULL,
    `QcCode` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `VD_Vendor`;
CREATE TABLE `VD_Vendor` (
    `Id` CHAR(36) NOT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `QcNo` TEXT NULL,
    `QcCode` TEXT NULL,
    `IngredientPhCheckBy` TEXT NULL,
    `VdCodeOld` TEXT NULL,
    `VdName` TEXT NULL,
    `VdShortName` TEXT NULL,
    `VdCnName` TEXT NULL,
    `VdType` CHAR(36) NULL,
    `VdCategory` TEXT NULL,
    `VdGrade` TEXT NULL,
    `ProvinceId` INT NULL,
    `CityId` INT NULL,
    `Addr` TEXT NULL,
    `BsnRange` TEXT NULL,
    `Salesman` TEXT NULL,
    `Position` TEXT NULL,
    `MobilePhone` TEXT NULL,
    `Phone` TEXT NULL,
    `Buyer` TEXT NULL,
    `Merchandiser` TEXT NULL,
    `Developer` TEXT NULL,
    `QC` TEXT NULL,
    `EmployeeCount` INT NULL,
    `ProductLineNum` INT NULL,
    `MthCapacityAvg` INT NULL,
    `DayCapacityAvg` INT NULL,
    `DayCapacityAvgUpRatio` DOUBLE NULL,
    `MthCapacityAvgOfMtrPoAmt` INT NULL,
    `MthCapacityAvgOfMtrPoAmtRemark` TEXT NULL,
    `MthCapacityAvgOfMtrPoAmtUpRatio` DOUBLE NULL,
    `ResourceType` TEXT NULL,
    `AdvCategory` TEXT NULL,
    `CoverCateGory` TEXT NULL,
    `MajorCustomer` TEXT NULL,
    `DevelopCapacity` TEXT NULL,
    `TechnicalSupport` TEXT NULL,
    `BsnLicenseCode` TEXT NULL,
    `Corporate` TEXT NULL,
    `RegisteredCapital` DOUBLE NULL,
    `MthSettleType` TEXT NULL,
    `FncTaxPoint` DOUBLE NULL,
    `FncTaxPointDesc` TEXT NULL,
    `FncCharge` TEXT NULL,
    `FncPhone` TEXT NULL,
    `FncFax` TEXT NULL,
    `FncEmail` TEXT NULL,
    `FncBankName1` TEXT NULL,
    `FncBankAccountName1` TEXT NULL,
    `FncBankAccount1` TEXT NULL,
    `FncBankName2` TEXT NULL,
    `FncBankAccountName2` TEXT NULL,
    `FncBankAccount2` TEXT NULL,
    `FncVdName` TEXT NULL,
    `MainProduct` TEXT NULL,
    `Remark` TEXT NULL,
    `BeginYueJieDate` DATETIME NULL,
    `BeginKaiPiaoDate` DATETIME NULL,
    `MtrVdLevel` TEXT NULL,
    `LicenseExpireDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `VD_VendorSum`;
CREATE TABLE `VD_VendorSum` (
    `Id` CHAR(36) NOT NULL,
    `VdId` CHAR(36) NULL,
    `MtrPoAmtTotal` DOUBLE NULL,
    `MtrPoAmtTotalCurM` DOUBLE NULL,
    `MtrPoAmtTotal1M` DOUBLE NULL,
    `MtrPoAmtTotal1Y` DOUBLE NULL,
    `MtrPoMtrSpuCountTotal` INT NULL,
    `MtrPoAmtTotalPre1stM` DOUBLE NULL,
    `MtrPoMtrSkcCountTotal` INT NULL,
    `MtrPoFirstDate` DATETIME NULL,
    `MtrPoAmtTotal6M` DOUBLE NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `WARN_BaseCapacityPlan`;
CREATE TABLE `WARN_BaseCapacityPlan` (
    `Id` CHAR(36) NOT NULL,
    `VdId` CHAR(36) NULL,
    `Season` TEXT NULL,
    `StyleType` CHAR(36) NULL,
    `MthCapacity` INT NULL,
    `CapacityCoefficient` DOUBLE NULL,
    `AllotPer` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` TEXT NULL,
    `Att2` TEXT NULL,
    `Att3` TEXT NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `Warn_BaseProduceCycle`;
CREATE TABLE `Warn_BaseProduceCycle` (
    `Id` CHAR(36) NOT NULL,
    `Season` TEXT NULL,
    `StyleType` CHAR(36) NULL,
    `FirstCycle` INT NULL,
    `ReorderCycle` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `Warn_Developmentprs`;
CREATE TABLE `Warn_Developmentprs` (
    `Id` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `EmSubmitDate` DATETIME NULL,
    `HomMtrToHouseDate` DATETIME NULL,
    `PaperReviseCompleteDate` DATETIME NULL,
    `PaperReviseDate` DATETIME NULL,
    `DubCompleteDate` DATETIME NULL,
    `HomColorUnSendReason` TEXT NULL,
    `CostAuditDate` DATETIME NULL,
    `ReceiveHeadSampleDate` DATETIME NULL,
    `ReceiveReproductionSampleDate` DATETIME NULL,
    `SendReproductionSampleDate` DATETIME NULL,
    `ReceiveAddColorSampleDate` DATETIME NULL,
    `SendAddColorSampleDate` DATETIME NULL,
    `SendModelSampleDate` DATETIME NULL,
    `ReceiveModelSampleDate` DATETIME NULL,
    `ReceiveHomColorSampleDate` DATETIME NULL,
    `SendHomColorSampleDate` DATETIME NULL,
    `ItemBomCompleteDate` DATETIME NULL,
    `DevCheckComleteDate` DATETIME NULL,
    `HomColorQty` INT NULL,
    `DoubleSampleDubVdId` CHAR(36) NULL,
    `DoubleSampleDubVdId2` CHAR(36) NULL,
    `AllotUser` TEXT NULL,
    `AllotDate` DATETIME NULL,
    `TakeBackDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` TEXT NULL,
    `Att2` TEXT NULL,
    `Att3` TEXT NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `WARN_DevProcess`;
CREATE TABLE `WARN_DevProcess` (
    `Id` CHAR(36) NOT NULL,
    `NodeName` TEXT NULL,
    `NodeDate` DATETIME NULL,
    `PlanQty` INT NULL,
    `ActualQty` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `WARN_LuoWenProData`;
CREATE TABLE `WARN_LuoWenProData` (
    `Id` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `LuoWenSendDate` DATETIME NULL,
    `LuoWenCompleteDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` TEXT NULL,
    `Att2` TEXT NULL,
    `Att3` TEXT NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `WARN_NewAdvance`;
CREATE TABLE `WARN_NewAdvance` (
    `Id` CHAR(36) NOT NULL,
    `NewDeliveryDate` DATETIME NULL,
    `OrderQty` INT NULL,
    `ModPicCompleteDate` DATETIME NULL,
    `DetailCompleteDate` DATETIME NULL,
    `LinkCompleteDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `Remark` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `WARN_SamplePaperProData`;
CREATE TABLE `WARN_SamplePaperProData` (
    `Id` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `PaperUserOfTY` TEXT NULL,
    `PaperNum` VARCHAR(255) NULL,
    `PaparCoefficient` DOUBLE NULL,
    `CompleteDateOfTY` DATETIME NULL,
    `HomMtrToHouseDate` DATETIME NULL,
    `CompleteDateOfXG` DATETIME NULL,
    `PaperUserOfXG` TEXT NULL,
    `SendHomColorSampleDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` TEXT NULL,
    `Att2` TEXT NULL,
    `Att3` TEXT NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `WARN_SkcPoTrace`;
CREATE TABLE `WARN_SkcPoTrace` (
    `Id` CHAR(36) NOT NULL,
    `OrgId` INT NULL,
    `OrganizationId` INT NULL,
    `DsId` CHAR(36) NULL,
    `ColorId` CHAR(36) NULL,
    `TecSampleReceiveDate` DATETIME NULL,
    `TecSampleReceiveDate_D` DATETIME NULL,
    `TecSampleReceiveDate_U` TEXT NULL,
    `CreateFrom` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `WARN_WzDevProcess`;
CREATE TABLE `WARN_WzDevProcess` (
    `Id` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `SupplierName` TEXT NULL,
    `SupplierItemCode` TEXT NULL,
    `ItemDesc` TEXT NULL,
    `SizeAndQtyInfo` TEXT NULL,
    `PoUnitPrice` DOUBLE NULL,
    `WzStandardPrice` DOUBLE NULL,
    `DrawPicDate` DATETIME NULL,
    `TakePicDate` DATETIME NULL,
    `ReTakePicDate` DATETIME NULL,
    `ToNewDate` DATETIME NULL,
    `ItemTitle` TEXT NULL,
    `ItemSellingPoint` TEXT NULL,
    `FabricNarrate` TEXT NULL,
    `MainItemInfo` TEXT NULL,
    `Remark1` TEXT NULL,
    `Remark2` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `CreateFrom` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SO_Header`;
CREATE TABLE `SO_Header` (
    `HeadId` CHAR(36) NOT NULL,
    `OrderNum` TEXT NULL,
    `CustomerId` CHAR(36) NULL,
    `OrderStatus` TEXT NULL,
    `OrderDate` DATETIME NULL,
    `DeliveryDate` DATETIME NULL,
    `Currency` TEXT NULL,
    `TaxRate` DOUBLE NULL,
    `TotalQty` DOUBLE NULL,
    `TotalAmount` DOUBLE NULL,
    `SourceOrderNum` TEXT NULL,
    `SignDate` DATETIME NULL,
    `CompleteDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `SO_Line`;
CREATE TABLE `SO_Line` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `ItemSkcId` CHAR(36) NULL,
    `ItemSpu` TEXT NULL,
    `ColorId` CHAR(36) NULL,
    `SizeId` CHAR(36) NULL,
    `Qty` DOUBLE NULL,
    `UnitPrice` DOUBLE NULL,
    `Amount` DOUBLE NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `Customer`;
CREATE TABLE `Customer` (
    `Id` CHAR(36) NOT NULL,
    `CustomerCode` TEXT NULL,
    `CustomerName` TEXT NULL,
    `CustomerType` TEXT NULL,
    `IsEnabled` TINYINT(1) NULL,
    `CreditLimit` DOUBLE NULL,
    `Region` TEXT NULL,
    `Address` TEXT NULL,
    `OwnerUserId` CHAR(36) NULL,
    `OrgId` INT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `CustomerContact`;
CREATE TABLE `CustomerContact` (
    `Id` CHAR(36) NOT NULL,
    `CustomerId` CHAR(36) NULL,
    `ContactName` TEXT NULL,
    `Position` TEXT NULL,
    `Phone` TEXT NULL,
    `Email` TEXT NULL,
    `IsDefault` TINYINT(1) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `CustomerSettlement`;
CREATE TABLE `CustomerSettlement` (
    `Id` CHAR(36) NOT NULL,
    `CustomerId` CHAR(36) NULL,
    `CreditDays` INT NULL,
    `Currency` TEXT NULL,
    `TaxRate` DOUBLE NULL,
    `SettlementType` TEXT NULL,
    `BankName` TEXT NULL,
    `BankAccount` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `Logistics`;
CREATE TABLE `Logistics` (
    `Id` CHAR(36) NOT NULL,
    `LogisticsNum` TEXT NULL,
    `OrderId` CHAR(36) NULL,
    `DeliveryId` CHAR(36) NULL,
    `Carrier` TEXT NULL,
    `CarrierNum` TEXT NULL,
    `Status` TEXT NULL,
    `ShipDate` DATETIME NULL,
    `SignDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `LogisticsTrack`;
CREATE TABLE `LogisticsTrack` (
    `Id` CHAR(36) NOT NULL,
    `LogisticsId` CHAR(36) NULL,
    `TrackTime` DATETIME NULL,
    `Location` TEXT NULL,
    `TrackStatus` TEXT NULL,
    `Description` TEXT NULL,
    `Source` TEXT NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `AfterSales`;
CREATE TABLE `AfterSales` (
    `Id` CHAR(36) NOT NULL,
    `AfterSalesNum` TEXT NULL,
    `OrderId` CHAR(36) NULL,
    `ExceptionType` TEXT NULL,
    `Status` TEXT NULL,
    `ResponsibleParty` TEXT NULL,
    `Conclusion` TEXT NULL,
    `ApplyUserId` CHAR(36) NULL,
    `ApplyDate` DATETIME NULL,
    `CloseDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `AfterSalesHandle`;
CREATE TABLE `AfterSalesHandle` (
    `Id` CHAR(36) NOT NULL,
    `AfterSalesId` CHAR(36) NULL,
    `HandleContent` TEXT NULL,
    `HandleUserId` CHAR(36) NULL,
    `HandleTime` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;



-- ==================== 库存预警（Task 62） ====================
DROP TABLE IF EXISTS `WARN_InvWarning`;
CREATE TABLE `WARN_InvWarning` (
    `Id` CHAR(36) NOT NULL,
    `WarehouseId` CHAR(36) NULL,
    `MtrCodeId` CHAR(36) NULL,
    `WarningType` TEXT NULL,
    `WarningLevel` TEXT NULL,
    `CurrentQty` DOUBLE NULL,
    `SafeInvQty` DOUBLE NULL,
    `Status` TEXT NULL,
    `HandleMethod` TEXT NULL,
    `HandleDesc` VARCHAR(500) NULL,
    `HandleDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ==================== 设计版本（Task 23） ====================
DROP TABLE IF EXISTS `DS_DesignVersion`;
CREATE TABLE `DS_DesignVersion` (
    `Id` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `VersionNo` TEXT NULL,
    `ChangeDesc` VARCHAR(500) NULL,
    `ChangeBy` TEXT NULL,
    `ChangeDate` DATETIME NULL,
    `Snapshot` LONGTEXT NULL,
    `IsCurrent` TINYINT(1) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ==================== BOM版本（Task 25） ====================
DROP TABLE IF EXISTS `DS_DevBomVersion`;
CREATE TABLE `DS_DevBomVersion` (
    `Id` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `VersionNo` TEXT NULL,
    `ChangeReason` VARCHAR(500) NULL,
    `LineSnapshot` LONGTEXT NULL,
    `IsCurrent` TINYINT(1) NULL,
    `Status` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ==================== 设计协同（Task 30） ====================
DROP TABLE IF EXISTS `DS_DesignCollaboration`;
CREATE TABLE `DS_DesignCollaboration` (
    `Id` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `MemberCode` TEXT NULL,
    `MemberName` TEXT NULL,
    `Content` VARCHAR(1000) NULL,
    `ReplyToId` CHAR(36) NULL,
    `MentionUser` TEXT NULL,
    `IsRead` TINYINT(1) NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `DS_DesignTask`;
CREATE TABLE `DS_DesignTask` (
    `Id` CHAR(36) NOT NULL,
    `DsId` CHAR(36) NULL,
    `TaskName` VARCHAR(200) NULL,
    `Assignee` TEXT NULL,
    `AssigneeName` TEXT NULL,
    `DueDate` DATETIME NULL,
    `Priority` TEXT NULL,
    `Status` TEXT NULL,
    `CompleteDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ==================== 补齐审计与扩展列（ScmAuditBase 对齐：CreateBy/CreateDate/ModifyBy/ModifyDate/Att1-6/Remark） ====================
ALTER TABLE aftersaleshandle ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_color ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_comreqfieldcross ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE base_flie ADD COLUMN Remark TEXT NULL;
ALTER TABLE base_materieltype ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_mtrcalcunit ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_mtritem ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_mtrnum ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE base_ordercategory ADD COLUMN CreateBy TEXT NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_ordernum ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE base_qualitystandard ADD COLUMN CreateBy TEXT NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_region ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE base_salecategory ADD COLUMN CreateBy TEXT NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_samplepattern ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_size ADD COLUMN CreateBy TEXT NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_styletype ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_wash ADD COLUMN CreateBy TEXT NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE base_washicon ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE bi_opm_yearseasonplan ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE cst_ingredientsvdcolor ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE cst_processcost ADD COLUMN CreateBy TEXT NULL;
ALTER TABLE customercontact ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE customersettlement ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE ds_bomcostheader ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL;
ALTER TABLE ds_bomcostline ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL;
ALTER TABLE ds_costcontrol ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE ds_designcollaboration ADD COLUMN Remark TEXT NULL;
ALTER TABLE ds_designtask ADD COLUMN Remark TEXT NULL;
ALTER TABLE ds_designversion ADD COLUMN Remark TEXT NULL;
ALTER TABLE ds_devbomversion ADD COLUMN Remark TEXT NULL;
ALTER TABLE ds_outsideitem ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE ds_samplecut ADD COLUMN Remark TEXT NULL;
ALTER TABLE ds_sampledesignercheck ADD COLUMN Remark TEXT NULL;
ALTER TABLE ds_sampledevelopcheck ADD COLUMN Remark TEXT NULL;
ALTER TABLE ds_sampleorder ADD COLUMN Remark TEXT NULL;
ALTER TABLE ds_sampleoutprocess ADD COLUMN Remark TEXT NULL;
ALTER TABLE ds_samplepaper ADD COLUMN Remark TEXT NULL;
ALTER TABLE ds_samplesecprocess ADD COLUMN Remark TEXT NULL;
ALTER TABLE ds_sampletailor ADD COLUMN Remark TEXT NULL;
ALTER TABLE ext_itemproccostheader ADD COLUMN Att1 DOUBLE NULL;
ALTER TABLE fnc_accountmanuallog ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE log_omscall ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE log_poscall ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE log_positemheader ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE log_positemline ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE log_toomsproductheader ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE log_toomsproductline ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE log_toposproductheader ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE log_toposproductline ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE log_toposproductpic ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE logisticstrack ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE mtr_mtrchangeheader ADD COLUMN Remark TEXT NULL;
ALTER TABLE mtr_qualitycheckitemresult ADD COLUMN Remark TEXT NULL;
ALTER TABLE mtr_vdmaterielcross ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE pdc_delayapplyline ADD COLUMN Remark TEXT NULL;
ALTER TABLE pdc_merchandiserinfo ADD COLUMN Remark TEXT NULL;
ALTER TABLE pdc_reservestorageline ADD COLUMN Remark TEXT NULL;
ALTER TABLE po_autoproductdefpoqty ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE po_productheader ADD COLUMN CreateBy TEXT NULL;
ALTER TABLE po_storagequalitycheckheader ADD COLUMN Remark TEXT NULL;
ALTER TABLE po_storagequalitycheckline ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_audithis ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE sys_config ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE sys_errlog ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_excelimportlog ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_flowconfig ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_helpdoc ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_helpdocviewlog ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_holiday ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_loginlog ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_member ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE sys_memberaction ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_memberorganization ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_memberrole ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_menuvisitlog ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_notice ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_noticeviewlog ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_operatelog ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_org ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE sys_organization ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE sys_pageaction ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE sys_pagemenu ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE sys_pagemenu_action ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_parameter ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE sys_performancemonitor ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_permission ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE sys_processlog ADD COLUMN CreateBy TEXT NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_role ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE sys_roleaction ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_rolepermission ADD COLUMN CreateBy TEXT NULL, ADD COLUMN CreateDate DATETIME NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE sys_warehouse ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE tip_comcontent ADD COLUMN CreateBy TEXT NULL, ADD COLUMN ModifyBy TEXT NULL, ADD COLUMN ModifyDate DATETIME NULL, ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE user_menufavorite ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE vd_mtrvdreview ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE vd_vendorsum ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;
ALTER TABLE warn_baseproducecycle ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL;
ALTER TABLE warn_wzdevprocess ADD COLUMN Att1 DOUBLE NULL, ADD COLUMN Att2 DOUBLE NULL, ADD COLUMN Att3 DOUBLE NULL, ADD COLUMN Att4 TEXT NULL, ADD COLUMN Att5 TEXT NULL, ADD COLUMN Att6 TEXT NULL, ADD COLUMN Remark TEXT NULL;

-- ========== SYS_FlowConfig 流程定义种子（审批映射用，flowCode = Name） ==========
INSERT INTO SYS_FlowConfig (Name,Flag,`Desc`,`Level`,Level1User,Level1Name,FlowFlag,CurLevel,TotalLevel,AuditStatus,CreatedOn,CreatedBy)
VALUES ('BOM_VERSION','PUBLISHED','BOM版本审批',1,'admin','管理员','V1',0,1,0,NOW(),'seed');
INSERT INTO SYS_FlowConfig (Name,Flag,`Desc`,`Level`,Level1User,Level1Name,FlowFlag,CurLevel,TotalLevel,AuditStatus,CreatedOn,CreatedBy)
VALUES ('PURCHASE_REQUISITION','PUBLISHED','采购申请审批',1,'admin','管理员','V1',0,1,0,NOW(),'seed');
INSERT INTO SYS_FlowConfig (Name,Flag,`Desc`,`Level`,Level1User,Level1Name,FlowFlag,CurLevel,TotalLevel,AuditStatus,CreatedOn,CreatedBy)
VALUES ('PRODUCT_ORDER','PUBLISHED','采购订单审核',1,'admin','管理员','V1',0,1,0,NOW(),'seed');
INSERT INTO SYS_FlowConfig (Name,Flag,`Desc`,`Level`,Level1User,Level1Name,FlowFlag,CurLevel,TotalLevel,AuditStatus,CreatedOn,CreatedBy)
VALUES ('TECH_ATTR_DISABLE','PUBLISHED','工艺属性停用审批',1,'admin','管理员','V1',0,1,0,NOW(),'seed');

-- ========== 用户/角色/权限 种子（登录鉴权用） ==========
-- 1. 主键自增（实体 IdType.AUTO，DDL 原为 INT NOT NULL 无 AUTO_INCREMENT，INSERT 不带 Id 会报错）
ALTER TABLE SYS_Member MODIFY Id INT NOT NULL AUTO_INCREMENT;
ALTER TABLE SYS_Role MODIFY Id INT NOT NULL AUTO_INCREMENT;
ALTER TABLE SYS_Permission MODIFY Id INT NOT NULL AUTO_INCREMENT;
ALTER TABLE SYS_MemberRole MODIFY Id INT NOT NULL AUTO_INCREMENT;
-- SYS_Notice 主键改为自增（实体为 ScmIntIdEntity，站内通知/报表推送需自增 Id）
ALTER TABLE SYS_Notice MODIFY Id INT NOT NULL AUTO_INCREMENT;
ALTER TABLE SYS_RolePermission MODIFY Id INT NOT NULL AUTO_INCREMENT;

-- 2. 角色
INSERT INTO SYS_Role (Id,Name,Remark,Rank,CreatedOn,CreatedBy)
VALUES (1,'ADMIN','超级管理员',1,NOW(),'seed');

-- 3. 权限码（system 管理类接口细粒度鉴权，Code 供 JWT permissions claim 与 @PreAuthorize 校验）
INSERT INTO SYS_Permission (Id,Name,Code,Remark,Rank,CreatedOn,CreatedBy) VALUES
(1,'新建用户','system:user:create','用户管理-新建',1,NOW(),'seed'),
(2,'编辑用户','system:user:update','用户管理-编辑',1,NOW(),'seed'),
(3,'删除用户','system:user:delete','用户管理-删除',1,NOW(),'seed'),
(4,'新建角色','system:role:create','角色管理-新建',1,NOW(),'seed'),
(5,'编辑角色','system:role:update','角色管理-编辑',1,NOW(),'seed'),
(6,'删除角色','system:role:delete','角色管理-删除',1,NOW(),'seed'),
(7,'新建权限','system:permission:create','权限管理-新建',1,NOW(),'seed'),
(8,'删除权限','system:permission:delete','权限管理-删除',1,NOW(),'seed'),
(9,'新建菜单','system:menu:create','菜单管理-新建',1,NOW(),'seed'),
(10,'编辑菜单','system:menu:update','菜单管理-编辑',1,NOW(),'seed'),
(11,'删除菜单','system:menu:delete','菜单管理-删除',1,NOW(),'seed'),
(12,'系统配置','system:config:update','系统配置-修改',1,NOW(),'seed'),
(13,'发布工作流','system:workflow:publish','审批流-发布',1,NOW(),'seed'),
(14,'审批工作流','system:workflow:approve','审批流-审批',1,NOW(),'seed');

-- 4. 用户 admin / admin123（BCrypt hash），超管 IsSuper=1（服务层 authz 跳过细粒度鉴权）
INSERT INTO SYS_Member (Id,UserName,Password,FullName,IsEnabled,IsSuper,IsModifyPwd,CreatedOn,CreatedBy)
VALUES (1,'admin','$2a$10$ytK2KoIKiQa2MZa45BCtVuEdNufwRPnypEZcVvrI/V9LAbkpd/qzu','管理员',1,1,0,NOW(),'seed');

-- 5. 用户-角色关联（admin ↔ ADMIN）
INSERT INTO SYS_MemberRole (Id,UserId,RoleId,CreatedOn,CreatedBy)
VALUES (1,1,1,NOW(),'seed');

-- 6. 角色-权限关联（ADMIN 关联全部 14 权限码；超管 IsSuper 实际跳过，关联供非超管角色测试）
INSERT INTO SYS_RolePermission (Id,RoleId,PermissionId,CreatedOn,CreatedBy) VALUES
(1,1,1,NOW(),'seed'),(2,1,2,NOW(),'seed'),(3,1,3,NOW(),'seed'),(4,1,4,NOW(),'seed'),
(5,1,5,NOW(),'seed'),(6,1,6,NOW(),'seed'),(7,1,7,NOW(),'seed'),(8,1,8,NOW(),'seed'),
(9,1,9,NOW(),'seed'),(10,1,10,NOW(),'seed'),(11,1,11,NOW(),'seed'),(12,1,12,NOW(),'seed'),
(13,1,13,NOW(),'seed'),(14,1,14,NOW(),'seed');

-- ===== 视图表建模补充 (2026-12-11) =====

-- 已有库若不重导，请按下方 DDL 手工建表。

DROP TABLE IF EXISTS `BASE_Week`;
CREATE TABLE `BASE_Week` (
  `BeginDate` DATETIME NULL,
  `EndDate` DATETIME NULL,
  `WeekIndex` INT NULL,
  `WeekName` VARCHAR(200) NULL,
  `WeekName2` VARCHAR(200) NULL,
  `WeekMonth` INT NULL,
  `WeekYear` INT NULL,
  `DayNum` INT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='只读视图/无主键对照表';

DROP TABLE IF EXISTS `BASE_YearWeek`;
CREATE TABLE `BASE_YearWeek` (
  `BeginDate` DATETIME NULL,
  `EndDate` DATETIME NULL,
  `WeekIndex` INT NULL,
  `WeekName` VARCHAR(200) NULL,
  `WeekName2` VARCHAR(200) NULL,
  `WeekName3` VARCHAR(200) NULL,
  `WeekYear` INT NULL,
  `DayNum` INT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='只读视图/无主键对照表';

DROP TABLE IF EXISTS `OMS_BaseDateCycle`;
CREATE TABLE `OMS_BaseDateCycle` (
  `ItemCategory` VARCHAR(200) NULL,
  `BeginDate` DATETIME NULL,
  `EndDate` DATETIME NULL,
  `EndDate2` DATETIME NULL,
  `ItemIndex` INT NULL,
  `ItemName` VARCHAR(200) NULL,
  `ItemName2` VARCHAR(200) NULL,
  `ItemName3` VARCHAR(200) NULL,
  `ItemYear` INT NULL,
  `ItemMonth` INT NULL,
  `DayNum` INT NULL,
  `CreateDate` DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='只读视图/无主键对照表';

DROP TABLE IF EXISTS `V_MTR_MtrInfo`;
CREATE TABLE `V_MTR_MtrInfo` (
  `MtrCodeId` CHAR(36) NULL,
  `MtrId` CHAR(36) NULL,
  `MtrCode` VARCHAR(200) NULL,
  `MtrName` VARCHAR(200) NULL,
  `MtrOldCode` VARCHAR(200) NULL,
  `MtrStandard` VARCHAR(200) NULL,
  `MtrUnit` VARCHAR(200) NULL,
  `Ingredient` VARCHAR(200) NULL,
  `S_MtrType1Name` VARCHAR(200) NULL,
  `S_MtrType2Name` VARCHAR(200) NULL,
  `S_MtrType3Name` VARCHAR(200) NULL,
  `ItemCode` VARCHAR(200) NULL,
  `ColorId` CHAR(36) NULL,
  `ColorName` VARCHAR(200) NULL,
  `ColorFullName` VARCHAR(200) NULL,
  `ColorCode` VARCHAR(200) NULL,
  `ItemName` VARCHAR(200) NULL,
  `OldItemCode` VARCHAR(200) NULL,
  `Buyer` VARCHAR(200) NULL,
  `IsReserve` TINYINT(1) NULL,
  `MtrVdId` CHAR(36) NULL,
  `MtrVdCode` VARCHAR(200) NULL,
  `MtrVdShortName` VARCHAR(200) NULL,
  `VdMtrCode` VARCHAR(200) NULL,
  `VdColorCode` VARCHAR(200) NULL,
  `VdMtrStandard` VARCHAR(200) NULL,
  `ProduceCycle` INT NULL,
  `OrderCycle` INT NULL,
  `OrderMinQty` INT NULL,
  `DisperseQty` INT NULL,
  `DispersePrice` DOUBLE NULL,
  `ItemPrice` DOUBLE NULL,
  `TaxPoint` DOUBLE NULL,
  `StartDate` DATETIME NULL,
  `EndDate` DATETIME NULL,
  `PriceStatus` TINYINT(1) NULL,
  `CheckStatus` VARCHAR(200) NULL,
  `MtrCodeImagePath` VARCHAR(200) NULL,
  `MtrWidth` VARCHAR(200) NULL,
  `DefaultWastage` DOUBLE NULL,
  `ShrinkLatitude` DOUBLE NULL,
  `ShrinkLongitude` DOUBLE NULL,
  `GPerMeter` DOUBLE NULL,
  `VdMtrId` CHAR(36) NULL,
  `Salesman` VARCHAR(200) NULL,
  `Phone` VARCHAR(200) NULL,
  `MobilePhone` VARCHAR(200) NULL,
  `Addr` VARCHAR(200) NULL,
  `MeterPerKg` DOUBLE NULL,
  `McRemark` VARCHAR(200) NULL,
  `McCreateBy` VARCHAR(200) NULL,
  `McCreateDate` DATETIME NULL,
  `VpCreateDate` DATETIME NULL,
  `MtrIsEnabled` TINYINT(1) NULL,
  `MtrCodeIsEnabled` TINYINT(1) NULL,
  `VdMtrIsEnabled` TINYINT(1) NULL,
  `DefaultVdMtrId` CHAR(36) NULL,
  `IsDefaultVdMtrId` TINYINT(1) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='只读视图/无主键对照表';

-- ===== 报表模板中心 + 消息推送渠道（扩展需求 8/9，2026-12-12）=====
DROP TABLE IF EXISTS `Rpt_Template`;
CREATE TABLE `Rpt_Template` (
    `Id` CHAR(36) NOT NULL,
    `TemplateCode` VARCHAR(200) NULL,
    `TemplateName` VARCHAR(200) NULL,
    `ReportType` VARCHAR(200) NULL,
    `DataSource` VARCHAR(200) NULL,
    `FieldConfig` TEXT NULL,
    `Status` VARCHAR(200) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uk_rpt_template_name` (`TemplateName`),
    UNIQUE KEY `uk_rpt_template_code` (`TemplateCode`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `Rpt_Schedule`;
CREATE TABLE `Rpt_Schedule` (
    `Id` CHAR(36) NOT NULL,
    `ScheduleName` VARCHAR(200) NULL,
    `TemplateId` CHAR(36) NULL,
    `CycleType` VARCHAR(200) NULL,
    `CycleConfig` TEXT NULL,
    `Receiver` VARCHAR(500) NULL,
    `SendType` VARCHAR(200) NULL,
    `Status` VARCHAR(200) NULL,
    `LastRunDate` DATETIME NULL,
    `NextRunDate` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`),
    KEY `idx_rpt_schedule_template` (`TemplateId`),
    KEY `idx_rpt_schedule_next` (`Status`, `NextRunDate`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `Msg_ChannelConfig`;
CREATE TABLE `Msg_ChannelConfig` (
    `Id` CHAR(36) NOT NULL,
    `ChannelType` VARCHAR(200) NULL,
    `Account` VARCHAR(200) NULL,
    `SecretKey` VARCHAR(500) NULL,
    `Status` VARCHAR(200) NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uk_msg_channel_type_account` (`ChannelType`, `Account`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `Msg_SendLog`;
CREATE TABLE `Msg_SendLog` (
    `Id` CHAR(36) NOT NULL,
    `MessageId` VARCHAR(200) NULL,
    `ChannelId` CHAR(36) NULL,
    `ChannelType` VARCHAR(200) NULL,
    `TemplateId` VARCHAR(200) NULL,
    `Receiver` VARCHAR(200) NULL,
    `Content` TEXT NULL,
    `Status` VARCHAR(200) NULL,
    `FailReason` VARCHAR(500) NULL,
    `RetryCount` INT NULL,
    `SendTime` DATETIME NULL,
    `Remark` TEXT NULL,
    `CreateBy` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`Id`),
    KEY `idx_msg_log_channel` (`ChannelId`),
    KEY `idx_msg_log_status` (`Status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemProcTplLine`;
CREATE TABLE `EXT_ItemProcTplLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `ProcDataId` CHAR(36) NULL,
    `ProcName` TEXT NULL,
    `ProcDesc` TEXT NULL,
    `RankNo` INT NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`),
    KEY `idx_ext_proctplline_head` (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemTechTplHeader`;
CREATE TABLE `EXT_ItemTechTplHeader` (
    `HeadId` CHAR(36) NOT NULL,
    `StyleTypeDataId` CHAR(36) NULL,
    `TplName` VARCHAR(255) NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `EXT_ItemTechTplLine`;
CREATE TABLE `EXT_ItemTechTplLine` (
    `LineId` CHAR(36) NOT NULL,
    `HeadId` CHAR(36) NULL,
    `TechDataId` CHAR(36) NULL,
    `ProcName` TEXT NULL,
    `TechDesc` TEXT NULL,
    `RankNo` INT NULL,
    `Remark` TEXT NULL,
    `CreateDate` DATETIME NULL,
    `CreateBy` TEXT NULL,
    `ModifyDate` DATETIME NULL,
    `ModifyBy` TEXT NULL,
    `Att1` DOUBLE NULL,
    `Att2` DOUBLE NULL,
    `Att3` DOUBLE NULL,
    `Att4` TEXT NULL,
    `Att5` TEXT NULL,
    `Att6` TEXT NULL,
    PRIMARY KEY (`LineId`),
    KEY `idx_ext_techtplline_head` (`HeadId`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ==================== 迁移后核心外键索引 ====================
-- 历史数据 142 万行导入后，以下外键列参与高频关联查询，必须建索引
ALTER TABLE `DS_DevBomLine` ADD KEY `idx_devbomline_head` (`HeadId`);
ALTER TABLE `DS_DevBomHeader` ADD KEY `idx_devbomheader_dsid` (`DsId`);
ALTER TABLE `PO_ProductLine` ADD KEY `idx_prodline_head` (`HeadId`);
ALTER TABLE `PO_ProductHeader` ADD KEY `idx_prodheader_ordernum` (`OrderNum`);
ALTER TABLE `DS_Design` ADD KEY `idx_design_code` (`DesignCode`(100));
ALTER TABLE `DS_ItemSkc` ADD KEY `idx_itemskc_spu` (`ItemSpu`(100)), ADD KEY `idx_itemskc_skc` (`ItemSkc`(100));
