package com.easywing.platform.scm.finance.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 付款管理 实体
 * <p>
 * 对应表 <code>FNC_Payment</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("FNC_Payment")
public class Payment extends ScmBaseEntity {

    /**
     * PaymentNo
     */
    @TableField("PaymentNo")
    private String paymentNo;

    /**
     * CheckNo
     */
    @TableField("CheckNo")
    private String checkNo;

    /**
     * PayAmt
     */
    @TableField("PayAmt")
    private Double payAmt;

}

