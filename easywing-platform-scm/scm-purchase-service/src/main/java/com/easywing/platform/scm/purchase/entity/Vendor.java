package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 供应商管理 实体
 * <p>
 * 对应表 <code>VD_Vendor</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("VD_Vendor")
public class Vendor extends ScmBaseEntity {

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * QcNo
     */
    @TableField("QcNo")
    private String qcNo;

    /**
     * QcCode
     */
    @TableField("QcCode")
    private String qcCode;

    /**
     * IngredientPhCheckBy
     */
    @TableField("IngredientPhCheckBy")
    private String ingredientPhCheckBy;

    /**
     * VdCodeOld
     */
    @TableField("VdCodeOld")
    private String vdCodeOld;

    /**
     * VdName
     */
    @TableField("VdName")
    private String vdName;

    /**
     * VdShortName
     */
    @TableField("VdShortName")
    private String vdShortName;

    /**
     * VdCnName
     */
    @TableField("VdCnName")
    private String vdCnName;

    /**
     * VdType
     */
    @TableField("VdType")
    private String vdType;

    /**
     * VdCategory
     */
    @TableField("VdCategory")
    private String vdCategory;

    /**
     * VdGrade
     */
    @TableField("VdGrade")
    private String vdGrade;

    /**
     * ProvinceId
     */
    @TableField("ProvinceId")
    private Integer provinceId;

    /**
     * CityId
     */
    @TableField("CityId")
    private Integer cityId;

    /**
     * Addr
     */
    @TableField("Addr")
    private String addr;

    /**
     * BsnRange
     */
    @TableField("BsnRange")
    private String bsnRange;

    /**
     * Salesman
     */
    @TableField("Salesman")
    private String salesman;

    /**
     * Position
     */
    @TableField("Position")
    private String position;

    /**
     * MobilePhone
     */
    @TableField("MobilePhone")
    private String mobilePhone;

    /**
     * Phone
     */
    @TableField("Phone")
    private String phone;

    /**
     * Buyer
     */
    @TableField("Buyer")
    private String buyer;

    /**
     * Merchandiser
     */
    @TableField("Merchandiser")
    private String merchandiser;

    /**
     * Developer
     */
    @TableField("Developer")
    private String developer;

    /**
     * QC
     */
    @TableField("QC")
    @JsonProperty("qC")
    private String qC;

    /**
     * EmployeeCount
     */
    @TableField("EmployeeCount")
    private Integer employeeCount;

    /**
     * ProductLineNum
     */
    @TableField("ProductLineNum")
    private Integer productLineNum;

    /**
     * MthCapacityAvg
     */
    @TableField("MthCapacityAvg")
    private Integer mthCapacityAvg;

    /**
     * DayCapacityAvg
     */
    @TableField("DayCapacityAvg")
    private Integer dayCapacityAvg;

    /**
     * DayCapacityAvgUpRatio
     */
    @TableField("DayCapacityAvgUpRatio")
    private Double dayCapacityAvgUpRatio;

    /**
     * MthCapacityAvgOfMtrPoAmt
     */
    @TableField("MthCapacityAvgOfMtrPoAmt")
    private Integer mthCapacityAvgOfMtrPoAmt;

    /**
     * MthCapacityAvgOfMtrPoAmtRemark
     */
    @TableField("MthCapacityAvgOfMtrPoAmtRemark")
    private String mthCapacityAvgOfMtrPoAmtRemark;

    /**
     * MthCapacityAvgOfMtrPoAmtUpRatio
     */
    @TableField("MthCapacityAvgOfMtrPoAmtUpRatio")
    private Double mthCapacityAvgOfMtrPoAmtUpRatio;

    /**
     * ResourceType
     */
    @TableField("ResourceType")
    private String resourceType;

    /**
     * AdvCategory
     */
    @TableField("AdvCategory")
    private String advCategory;

    /**
     * CoverCateGory
     */
    @TableField("CoverCateGory")
    private String coverCateGory;

    /**
     * MajorCustomer
     */
    @TableField("MajorCustomer")
    private String majorCustomer;

    /**
     * DevelopCapacity
     */
    @TableField("DevelopCapacity")
    private String developCapacity;

    /**
     * TechnicalSupport
     */
    @TableField("TechnicalSupport")
    private String technicalSupport;

    /**
     * BsnLicenseCode
     */
    @TableField("BsnLicenseCode")
    private String bsnLicenseCode;

    /**
     * Corporate
     */
    @TableField("Corporate")
    private String corporate;

    /**
     * RegisteredCapital
     */
    @TableField("RegisteredCapital")
    private Double registeredCapital;

    /**
     * MthSettleType
     */
    @TableField("MthSettleType")
    private String mthSettleType;

    /**
     * FncTaxPoint
     */
    @TableField("FncTaxPoint")
    private Double fncTaxPoint;

    /**
     * FncTaxPointDesc
     */
    @TableField("FncTaxPointDesc")
    private String fncTaxPointDesc;

    /**
     * FncCharge
     */
    @TableField("FncCharge")
    private String fncCharge;

    /**
     * FncPhone
     */
    @TableField("FncPhone")
    private String fncPhone;

    /**
     * FncFax
     */
    @TableField("FncFax")
    private String fncFax;

    /**
     * FncEmail
     */
    @TableField("FncEmail")
    private String fncEmail;

    /**
     * FncBankName1
     */
    @TableField("FncBankName1")
    private String fncBankName1;

    /**
     * FncBankAccountName1
     */
    @TableField("FncBankAccountName1")
    private String fncBankAccountName1;

    /**
     * FncBankAccount1
     */
    @TableField("FncBankAccount1")
    private String fncBankAccount1;

    /**
     * FncBankName2
     */
    @TableField("FncBankName2")
    private String fncBankName2;

    /**
     * FncBankAccountName2
     */
    @TableField("FncBankAccountName2")
    private String fncBankAccountName2;

    /**
     * FncBankAccount2
     */
    @TableField("FncBankAccount2")
    private String fncBankAccount2;

    /**
     * FncVdName
     */
    @TableField("FncVdName")
    private String fncVdName;

    /**
     * MainProduct
     */
    @TableField("MainProduct")
    private String mainProduct;

    /**
     * BeginYueJieDate
     */
    @TableField("BeginYueJieDate")
    private LocalDateTime beginYueJieDate;

    /**
     * BeginKaiPiaoDate
     */
    @TableField("BeginKaiPiaoDate")
    private LocalDateTime beginKaiPiaoDate;

    /**
     * MtrVdLevel
     */
    @TableField("MtrVdLevel")
    private String mtrVdLevel;

    /**
     * 资质到期日（营业执照有效期至，空=未登记不参与过期判定）
     */
    @TableField("LicenseExpireDate")
    private LocalDateTime licenseExpireDate;

}

