package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * V_MTR_MtrInfo 物料综合信息视图（无主键，只读，Task 全局商品综合查询）
 * <p>无主键/只读视图建模：禁止 ASSIGN_UUID 插入，仅供查询（BaseMapper.selectList/selectPage）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@TableName("V_MTR_MtrInfo")
public class MtrInfoView implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** MtrCodeId */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /** MtrId */
    @TableField("MtrId")
    private String mtrId;

    /** MtrCode */
    @TableField("MtrCode")
    private String mtrCode;

    /** MtrName */
    @TableField("MtrName")
    private String mtrName;

    /** MtrOldCode */
    @TableField("MtrOldCode")
    private String mtrOldCode;

    /** MtrStandard */
    @TableField("MtrStandard")
    private String mtrStandard;

    /** MtrUnit */
    @TableField("MtrUnit")
    private String mtrUnit;

    /** Ingredient */
    @TableField("Ingredient")
    private String ingredient;

    /** S_MtrType1Name */
    @TableField("S_MtrType1Name")
    private String s_mtrtype1name;

    /** S_MtrType2Name */
    @TableField("S_MtrType2Name")
    private String s_mtrtype2name;

    /** S_MtrType3Name */
    @TableField("S_MtrType3Name")
    private String s_mtrtype3name;

    /** ItemCode */
    @TableField("ItemCode")
    private String itemCode;

    /** ColorId */
    @TableField("ColorId")
    private String colorId;

    /** ColorName */
    @TableField("ColorName")
    private String colorName;

    /** ColorFullName */
    @TableField("ColorFullName")
    private String colorFullName;

    /** ColorCode */
    @TableField("ColorCode")
    private String colorCode;

    /** ItemName */
    @TableField("ItemName")
    private String itemName;

    /** OldItemCode */
    @TableField("OldItemCode")
    private String oldItemCode;

    /** Buyer */
    @TableField("Buyer")
    private String buyer;

    /** IsReserve */
    @TableField("IsReserve")
    private Boolean isReserve;

    /** MtrVdId */
    @TableField("MtrVdId")
    private String mtrVdId;

    /** MtrVdCode */
    @TableField("MtrVdCode")
    private String mtrVdCode;

    /** MtrVdShortName */
    @TableField("MtrVdShortName")
    private String mtrVdShortName;

    /** VdMtrCode */
    @TableField("VdMtrCode")
    private String vdMtrCode;

    /** VdColorCode */
    @TableField("VdColorCode")
    private String vdColorCode;

    /** VdMtrStandard */
    @TableField("VdMtrStandard")
    private String vdMtrStandard;

    /** ProduceCycle */
    @TableField("ProduceCycle")
    private Integer produceCycle;

    /** OrderCycle */
    @TableField("OrderCycle")
    private Integer orderCycle;

    /** OrderMinQty */
    @TableField("OrderMinQty")
    private Integer orderMinQty;

    /** DisperseQty */
    @TableField("DisperseQty")
    private Integer disperseQty;

    /** DispersePrice */
    @TableField("DispersePrice")
    private Double dispersePrice;

    /** ItemPrice */
    @TableField("ItemPrice")
    private Double itemPrice;

    /** TaxPoint */
    @TableField("TaxPoint")
    private Double taxPoint;

    /** StartDate */
    @TableField("StartDate")
    private LocalDateTime startDate;

    /** EndDate */
    @TableField("EndDate")
    private LocalDateTime endDate;

    /** PriceStatus */
    @TableField("PriceStatus")
    private Boolean priceStatus;

    /** CheckStatus */
    @TableField("CheckStatus")
    private String checkStatus;

    /** MtrCodeImagePath */
    @TableField("MtrCodeImagePath")
    private String mtrCodeImagePath;

    /** MtrWidth */
    @TableField("MtrWidth")
    private String mtrWidth;

    /** DefaultWastage */
    @TableField("DefaultWastage")
    private Double defaultWastage;

    /** ShrinkLatitude */
    @TableField("ShrinkLatitude")
    private Double shrinkLatitude;

    /** ShrinkLongitude */
    @TableField("ShrinkLongitude")
    private Double shrinkLongitude;

    /** GPerMeter */
    @TableField("GPerMeter")
    private Double gPerMeter;

    /** VdMtrId */
    @TableField("VdMtrId")
    private String vdMtrId;

    /** Salesman */
    @TableField("Salesman")
    private String salesman;

    /** Phone */
    @TableField("Phone")
    private String phone;

    /** MobilePhone */
    @TableField("MobilePhone")
    private String mobilePhone;

    /** Addr */
    @TableField("Addr")
    private String addr;

    /** MeterPerKg */
    @TableField("MeterPerKg")
    private Double meterPerKg;

    /** McRemark */
    @TableField("McRemark")
    private String mcRemark;

    /** McCreateBy */
    @TableField("McCreateBy")
    private String mcCreateBy;

    /** McCreateDate */
    @TableField("McCreateDate")
    private LocalDateTime mcCreateDate;

    /** VpCreateDate */
    @TableField("VpCreateDate")
    private LocalDateTime vpCreateDate;

    /** MtrIsEnabled */
    @TableField("MtrIsEnabled")
    private Boolean mtrIsEnabled;

    /** MtrCodeIsEnabled */
    @TableField("MtrCodeIsEnabled")
    private Boolean mtrCodeIsEnabled;

    /** VdMtrIsEnabled */
    @TableField("VdMtrIsEnabled")
    private Boolean vdMtrIsEnabled;

    /** DefaultVdMtrId */
    @TableField("DefaultVdMtrId")
    private String defaultVdMtrId;

    /** IsDefaultVdMtrId */
    @TableField("IsDefaultVdMtrId")
    private Boolean isDefaultVdMtrId;
}
