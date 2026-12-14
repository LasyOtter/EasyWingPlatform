package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemProcCostHeader 实体
 * <p>
 * 对应表 <code>EXT_ItemProcCostHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemProcCostHeader")
public class ItemProcCostHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * MtrCoefficient
     */
    @TableField("MtrCoefficient")
    private Double mtrCoefficient;

    /**
     * PriceCoefficient
     */
    @TableField("PriceCoefficient")
    private Double priceCoefficient;

    /**
     * MtrCoefficientName
     */
    @TableField("MtrCoefficientName")
    private String mtrCoefficientName;

    /**
     * MtrCoefficientValue
     */
    @TableField("MtrCoefficientValue")
    private Double mtrCoefficientValue;

    /**
     * ProcessCostMulit
     */
    @TableField("ProcessCostMulit")
    private Double processCostMulit;

    /**
     * TotalPrice
     */
    @TableField("TotalPrice")
    private Double totalPrice;

    /**
     * TotalCost
     */
    @TableField("TotalCost")
    private Double totalCost;

}

