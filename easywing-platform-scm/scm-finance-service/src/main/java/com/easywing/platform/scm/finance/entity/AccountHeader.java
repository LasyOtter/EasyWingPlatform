package com.easywing.platform.scm.finance.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 应付账款 实体
 * <p>
 * 对应表 <code>FNC_AccountHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("FNC_AccountHeader")
public class AccountHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * OrgId
     */
    @TableField("OrgId")
    private Integer orgId;

    /**
     * OrganizationId
     */
    @TableField("OrganizationId")
    private Integer organizationId;

    /**
     * PeriodName
     */
    @TableField("PeriodName")
    private String periodName;

    /**
     * CheckNo
     */
    @TableField("CheckNo")
    private String checkNo;

    /**
     * VdCode
     */
    @TableField("VdCode")
    private String vdCode;

    /**
     * CheckAmt
     */
    @TableField("CheckAmt")
    private String checkAmt;

    /**
     * ClearDiffAmt
     */
    @TableField("ClearDiffAmt")
    private BigDecimal clearDiffAmt;

    /**
     * IsContainTax
     */
    @TableField("IsContainTax")
    private Boolean isContainTax;

    /**
     * ActualInvoiceTitle
     */
    @TableField("ActualInvoiceTitle")
    private String actualInvoiceTitle;

    /**
     * ActualInvoiceTitleDef
     */
    @TableField("ActualInvoiceTitleDef")
    private String actualInvoiceTitleDef;

}

