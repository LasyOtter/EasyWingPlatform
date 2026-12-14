package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * AccidentOrderHeader 实体
 * <p>
 * 对应表 <code>PDC_AccidentOrderHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_AccidentOrderHeader")
public class AccidentOrderHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * RelOrderNum
     */
    @TableField("RelOrderNum")
    private String relOrderNum;

    /**
     * DeductQty
     */
    @TableField("DeductQty")
    private Double deductQty;

    /**
     * DeductAmt
     */
    @TableField("DeductAmt")
    private Double deductAmt;

    /**
     * DeductReason
     */
    @TableField("DeductReason")
    private String deductReason;

}

