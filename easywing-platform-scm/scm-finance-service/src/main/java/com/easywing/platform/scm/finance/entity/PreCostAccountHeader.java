package com.easywing.platform.scm.finance.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * PreCostAccountHeader 实体
 * <p>
 * 对应表 <code>FNC_PreCostAccountHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("FNC_PreCostAccountHeader")
public class PreCostAccountHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * BillNo
     */
    @TableField("BillNo")
    private String billNo;

    /**
     * SkcCode
     */
    @TableField("SkcCode")
    private String skcCode;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

    /**
     * AuditFrom
     */
    @TableField("AuditFrom")
    private String auditFrom;

    /**
     * PoProductLineId
     */
    @TableField("PoProductLineId")
    private String poProductLineId;

    /**
     * BillQty
     */
    @TableField("BillQty")
    private Integer billQty;

    /**
     * BillQtySkc
     */
    @TableField("BillQtySkc")
    private Integer billQtySkc;

    /**
     * BillCostNet
     */
    @TableField("BillCostNet")
    private Double billCostNet;

    /**
     * BillCostOfODM
     */
    @TableField("BillCostOfODM")
    private Double billCostOfODM;

    /**
     * FirstCost
     */
    @TableField("FirstCost")
    private Double firstCost;

    /**
     * BillCost
     */
    @TableField("BillCost")
    private Double billCost;

    /**
     * IsContainTax
     */
    @TableField("IsContainTax")
    private Boolean isContainTax;

    /**
     * Tax
     */
    @TableField("Tax")
    private Double tax;

    /**
     * Profit
     */
    @TableField("Profit")
    private Double profit;

    /**
     * Profit1
     */
    @TableField("Profit1")
    private Double profit1;

    /**
     * Profit2
     */
    @TableField("Profit2")
    private Double profit2;

    /**
     * Profit3
     */
    @TableField("Profit3")
    private Double profit3;

    /**
     * Profit4
     */
    @TableField("Profit4")
    private Double profit4;

    /**
     * Profit5
     */
    @TableField("Profit5")
    private Double profit5;

}

