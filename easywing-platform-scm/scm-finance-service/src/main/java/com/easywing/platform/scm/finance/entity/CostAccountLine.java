package com.easywing.platform.scm.finance.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * CostAccountLine 实体
 * <p>
 * 对应表 <code>FNC_CostAccountLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("FNC_CostAccountLine")
public class CostAccountLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * CostCategory
     */
    @TableField("CostCategory")
    private String costCategory;

    /**
     * MtrType
     */
    @TableField("MtrType")
    private String mtrType;

    /**
     * MtrType2
     */
    @TableField("MtrType2")
    private String mtrType2;

    /**
     * ProcessCategory
     */
    @TableField("ProcessCategory")
    private String processCategory;

    /**
     * IsCustmMtr
     */
    @TableField("IsCustmMtr")
    private Boolean isCustmMtr;

    /**
     * IsCountDis
     */
    @TableField("IsCountDis")
    private Boolean isCountDis;

    /**
     * ItemName
     */
    @TableField("ItemName")
    private String itemName;

    /**
     * ColorName
     */
    @TableField("ColorName")
    private String colorName;

    /**
     * MtrStandard
     */
    @TableField("MtrStandard")
    private String mtrStandard;

    /**
     * MtrUnit
     */
    @TableField("MtrUnit")
    private String mtrUnit;

    /**
     * MtrWidth
     */
    @TableField("MtrWidth")
    private Double mtrWidth;

    /**
     * Ingredient
     */
    @TableField("Ingredient")
    private String ingredient;

    /**
     * UsePart
     */
    @TableField("UsePart")
    private String usePart;

    /**
     * UnitQty
     */
    @TableField("UnitQty")
    private Double unitQty;

    /**
     * Wastage
     */
    @TableField("Wastage")
    private Double wastage;

    /**
     * Level1
     */
    @TableField("Level1")
    private Double level1;

    /**
     * Level2
     */
    @TableField("Level2")
    private Double level2;

    /**
     * Level3
     */
    @TableField("Level3")
    private Double level3;

    /**
     * Level4
     */
    @TableField("Level4")
    private Double level4;

    /**
     * Level5
     */
    @TableField("Level5")
    private Double level5;

    /**
     * UnitPrice
     */
    @TableField("UnitPrice")
    private Double unitPrice;

    /**
     * NewUnitPrice
     */
    @TableField("NewUnitPrice")
    private Double newUnitPrice;

    /**
     * NewUnitQty
     */
    @TableField("NewUnitQty")
    private Double newUnitQty;

    /**
     * DispersePrice
     */
    @TableField("DispersePrice")
    private Double dispersePrice;

    /**
     * DisperseAmt
     */
    @TableField("DisperseAmt")
    private Double disperseAmt;

    /**
     * VdName
     */
    @TableField("VdName")
    private String vdName;

    /**
     * VdMtrId
     */
    @TableField("VdMtrId")
    private String vdMtrId;

    /**
     * OldVdMtrId
     */
    @TableField("OldVdMtrId")
    private String oldVdMtrId;

    /**
     * OldVdName
     */
    @TableField("OldVdName")
    private String oldVdName;

    /**
     * OldItemCode
     */
    @TableField("OldItemCode")
    private String oldItemCode;

    /**
     * VdMtrCode
     */
    @TableField("VdMtrCode")
    private String vdMtrCode;

    /**
     * VdColorCode
     */
    @TableField("VdColorCode")
    private String vdColorCode;

    /**
     * CostAmt
     */
    @TableField("CostAmt")
    private Double costAmt;

    /**
     * DisperseQty
     */
    @TableField("DisperseQty")
    private Double disperseQty;

    /**
     * NewDisperseQty
     */
    @TableField("NewDisperseQty")
    private Double newDisperseQty;

    /**
     * NewDispersePrice
     */
    @TableField("NewDispersePrice")
    private Double newDispersePrice;

    /**
     * NewDisperseAmt
     */
    @TableField("NewDisperseAmt")
    private Double newDisperseAmt;

    /**
     * IsUseDispersePriceCpt
     */
    @TableField("IsUseDispersePriceCpt")
    private Boolean isUseDispersePriceCpt;

}

