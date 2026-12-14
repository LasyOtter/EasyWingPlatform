package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * CutOrder 实体
 * <p>
 * 对应表 <code>PDC_CutOrder</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_CutOrder")
public class CutOrder extends ScmBaseEntity {

    /**
     * PoProductLineId
     */
    @TableField("PoProductLineId")
    private String poProductLineId;

    /**
     * PoItemSkcId
     */
    @TableField("PoItemSkcId")
    private String poItemSkcId;

    /**
     * Qty_S
     */
    @TableField("Qty_S")
    private Double qtyS;

    /**
     * Qty_M
     */
    @TableField("Qty_M")
    private Double qtyM;

    /**
     * Qty_L
     */
    @TableField("Qty_L")
    private Double qtyL;

    /**
     * Qty_XL
     */
    @TableField("Qty_XL")
    private Double qtyXL;

    /**
     * Qty_XXL
     */
    @TableField("Qty_XXL")
    private Double qtyXXL;

    /**
     * Qty_XXXL
     */
    @TableField("Qty_XXXL")
    private Double qtyXXXL;

    /**
     * Qty_XXXXL
     */
    @TableField("Qty_XXXXL")
    private Double qtyXXXXL;

    /**
     * Qty_XXXXXL
     */
    @TableField("Qty_XXXXXL")
    private Double qtyXXXXXL;

    /**
     * Qty_FreeSize
     */
    @TableField("Qty_FreeSize")
    private Double qtyFreeSize;

    /**
     * Qty_Total
     */
    @TableField("Qty_Total")
    private Double qtyTotal;

    /**
     * ActualCutDate
     */
    @TableField("ActualCutDate")
    private LocalDateTime actualCutDate;

    /**
     * 审核状态：0=未开始 1=审批中 2=退回 3=通过
     */
    @TableField("AuditStatus")
    private Integer auditStatus;

}

