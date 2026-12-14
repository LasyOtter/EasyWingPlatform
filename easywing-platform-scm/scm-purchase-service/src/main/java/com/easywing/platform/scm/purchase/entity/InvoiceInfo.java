package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * InvoiceInfo 实体
 * <p>
 * 对应表 <code>VD_InvoiceInfo</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("VD_InvoiceInfo")
public class InvoiceInfo extends ScmBaseEntity {

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * InvoiceTitle
     */
    @TableField("InvoiceTitle")
    private String invoiceTitle;

}

